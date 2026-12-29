package io.github.fastiuk.spusk

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Path
import android.graphics.Rect
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.garmin.android.connectiq.ConnectIQ
import com.garmin.android.connectiq.IQApp
import com.garmin.android.connectiq.IQDevice

/**
 * Waits for a press on the watch and clicks the shutter button of the camera app on the screen, or
 * opens the camera if it is not there.
 */
class ShutterService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val watchApp = IQApp(WATCH_APP_ID)
    private val garminContext by lazy { GarminOnlyContext(this) }
    private val consent by lazy { Consent(this) }
    private val lastPress = LastPress()
    private val camerasInUse = mutableSetOf<String>()
    private val cameraWatcher = object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
            camerasInUse -= cameraId
        }

        override fun onCameraUnavailable(cameraId: String) {
            camerasInUse += cameraId
        }
    }
    private val appsWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = followCameras()
    }
    private var connectIQ: ConnectIQ? = null

    override fun onCreate() {
        super.onCreate()
        getSystemService(CameraManager::class.java).registerAvailabilityCallback(cameraWatcher, handler)
        val appChanges = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(appsWatcher, appChanges, RECEIVER_NOT_EXPORTED)
    }

    override fun onServiceConnected() {
        // The button is looked up rarely, and always as it is on the screen now.
        setCacheEnabled(false)
        followCameras()
        connect()
    }

    override fun onDestroy() {
        getSystemService(CameraManager::class.java).unregisterAvailabilityCallback(cameraWatcher)
        unregisterReceiver(appsWatcher)
        handler.removeCallbacksAndMessages(null)
        disconnect()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    private fun connect() {
        disconnect()
        // Without Garmin Connect every attempt would leak a receiver inside the library.
        if (!isGarminConnectInstalled()) {
            reconnectLater()
            return
        }
        val iq = ConnectIQ.getInstance(garminContext, ConnectIQ.IQConnectType.WIRELESS)
        connectIQ = iq
        try {
            iq.initialize(garminContext, false, object : ConnectIQ.ConnectIQListener {
                override fun onSdkReady() = listen(iq)

                override fun onInitializeError(status: ConnectIQ.IQSdkErrorStatus) {
                    Log.w(TAG, "Garmin Connect is not available: $status")
                    reconnectLater()
                }

                override fun onSdkShutDown() {
                    if (connectIQ === iq) reconnectLater()
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Garmin Connect is not available", e)
            reconnectLater()
        }
    }

    private fun isGarminConnectInstalled(): Boolean = try {
        packageManager.getPackageInfo(GARMIN_CONNECT, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    private fun disconnect() {
        val iq = connectIQ ?: return
        connectIQ = null
        try {
            iq.unregisterAllForEvents()
            iq.shutdown(garminContext)
        } catch (e: Exception) {
            Log.d(TAG, "Garmin Connect was already closed", e)
        }
    }

    private fun reconnectLater(delay: Long = RECONNECT_MS) {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed(::connect, delay)
    }

    private fun listen(iq: ConnectIQ) {
        try {
            val watches = iq.knownDevices.orEmpty()
            // Right after the phone starts, Garmin Connect needs some seconds to learn its watches.
            if (watches.isEmpty()) {
                Log.i(TAG, "Garmin Connect knows no watches yet")
                reconnectLater(NO_WATCHES_MS)
                return
            }
            // The library also offers registerAppToUseBinderService(), but Garmin Connect 5.31
            // silently refuses it to every app outside its own short built-in list.
            for (device in watches) {
                iq.registerForAppEvents(device, watchApp) { from, _, message, status ->
                    if (status == ConnectIQ.IQMessageStatus.SUCCESS) {
                        handler.post { onMessage(iq, from, message) }
                    }
                }
                iq.getApplicationInfo(WATCH_APP_ID, device, WatchAppLog)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Cannot listen to the watch", e)
            reconnectLater()
        }
    }

    private fun onMessage(iq: ConnectIQ, device: IQDevice, message: List<*>?) {
        if (!consent.given) {
            // The service was turned on in the settings before anyone read what it does.
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        }
        val press = Press.parse(message) ?: return
        if (!lastPress.isNew(press)) {
            // Without an answer yet, the first copy of this press is still being handled.
            lastPress.answer?.let { reply(iq, device, press, it) }
            return
        }
        val done = { code: Int ->
            lastPress.answered(press, code)
            reply(iq, device, press, code)
        }
        if (press.isStale(System.currentTimeMillis() / 1000)) done(STALE) else shoot(done)
    }

    private fun reply(iq: ConnectIQ, device: IQDevice, press: Press, code: Int) {
        try {
            iq.sendMessage(device, watchApp, mapOf("id" to press.id, "r" to code)) { _, _, status ->
                Log.i(TAG, "Answer $code: $status")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Cannot answer the watch", e)
        }
    }

    private fun shoot(done: (Int) -> Unit) {
        val root = rootInActiveWindow
        if (root == null || root.packageName?.toString() !in cameraApps()) {
            openCamera(done)
            return
        }
        val shutter = findShutter(root)
        when {
            shutter == null -> done(NO_BUTTON)
            clickable(shutter)?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true -> done(PRESSED)
            else -> tap(shutter, done)
        }
    }

    /** Only opens it: the next press takes the photo, so there is time to aim. */
    private fun openCamera(done: (Int) -> Unit) {
        val locked = getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val open = Intent(
            if (locked) MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE
            else MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val camera = defaultCamera(open)
        if (camera == null) {
            done(NO_CAMERA)
            return
        }
        try {
            startActivity(open.setComponent(camera))
            waitForCamera(camera.packageName, OPEN_CHECKS, done)
        } catch (e: RuntimeException) {
            Log.w(TAG, "Cannot open the camera", e)
            done(NO_CAMERA)
        }
    }

    /** The app the user chose for this, else the one that came with the phone. */
    private fun defaultCamera(open: Intent): ComponentName? {
        val cameras = packageManager.queryIntentActivities(open, 0).map { it.activityInfo }
        // If nothing is chosen, this is Android's own "Open with" window and not a camera.
        val chosen = packageManager.resolveActivity(open, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
        val camera = cameras.find { it.packageName == chosen }
            ?: cameras.find { it.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 }
            ?: cameras.firstOrNull()
        return camera?.let { ComponentName(it.packageName, it.name) }
    }

    private fun waitForCamera(app: String, checksLeft: Int, done: (Int) -> Unit) {
        when {
            rootInActiveWindow?.packageName?.toString() == app -> done(OPENED)
            checksLeft == 0 -> done(NO_CAMERA)
            else -> handler.postDelayed({ waitForCamera(app, checksLeft - 1, done) }, OPEN_CHECK_MS)
        }
    }

    /**
     * Android notices that a window came to the front only if a service wants events of its app.
     * Without this, rootInActiveWindow would stay with the app that was open before. Spusk itself
     * is named too, because an empty list would mean all apps.
     */
    private fun followCameras() {
        val info = serviceInfo ?: return
        info.packageNames = (cameraApps() + packageName).toTypedArray()
        serviceInfo = info
    }

    /** Camera apps tell Android that they are cameras, so there is no list of them here. */
    private fun cameraApps(): Set<String> =
        packageManager.queryIntentActivities(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA), 0)
            .mapTo(mutableSetOf()) { it.activityInfo.packageName }

    private fun findShutter(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val nodes = visibleNodes(root)
        val views = nodes.map {
            ScreenView(it.viewIdResourceName?.substringAfterLast('/').orEmpty(), box(it), it.isClickable)
        }
        val window = box(root)
        ShutterFinder.byName(window, views)?.let { return nodes[it] }
        // Settings and other pages of a camera app have buttons too, so the place of a button
        // means something only while the camera is working.
        if (camerasInUse.isEmpty()) return null
        return ShutterFinder.byPlace(window, views)?.let(nodes::get)
    }

    private fun visibleNodes(root: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val nodes = mutableListOf(root)
        var next = 0
        while (next < nodes.size && nodes.size < MAX_NODES) {
            val node = nodes[next++]
            for (i in 0 until node.childCount) {
                node.getChild(i)?.takeIf { it.isVisibleToUser }?.let(nodes::add)
            }
        }
        return nodes.filter { it.isEnabled }
    }

    private fun box(node: AccessibilityNodeInfo): Box =
        Rect().also(node::getBoundsInScreen).let { Box(it.left, it.top, it.right, it.bottom) }

    /** The view that was found may be only a frame, with the real button inside it. */
    private fun clickable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isClickable && node.isEnabled) return node
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let(::clickable)?.let { return it }
        }
        return null
    }

    /** For the case when the button refuses a click but still reacts to a finger. */
    private fun tap(button: AccessibilityNodeInfo, done: (Int) -> Unit) {
        val box = Rect().also(button::getBoundsInScreen)
        val path = Path().apply { moveTo(box.exactCenterX(), box.exactCenterY()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, TAP_MS))
            .build()
        val sent = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gesture: GestureDescription?) = done(PRESSED)
            override fun onCancelled(gesture: GestureDescription?) = done(NO_BUTTON)
        }, handler)
        if (!sent) done(NO_BUTTON)
    }

    /** Helps to find out why nothing comes from the watch. */
    private object WatchAppLog : ConnectIQ.IQApplicationInfoListener {
        override fun onApplicationInfoReceived(app: IQApp) {
            Log.i(TAG, "Watch app: ${app.status}, version ${app.version()}")
        }

        override fun onApplicationNotInstalled(applicationId: String) {
            Log.w(TAG, "Watch app is not installed")
        }
    }

    private companion object {
        const val TAG = "Spusk"
        const val GARMIN_CONNECT = "com.garmin.android.apps.connectmobile"

        const val WATCH_APP_ID = BuildConfig.WATCH_APP_ID

        const val RECONNECT_MS = 30_000L
        const val NO_WATCHES_MS = 5_000L
        const val TAP_MS = 50L
        const val MAX_NODES = 1000

        // Four seconds in all; the watch waits for an answer for eight.
        const val OPEN_CHECKS = 16
        const val OPEN_CHECK_MS = 250L

        // Answer codes, same order as in watch/source/Shutter.mc.
        const val PRESSED = 0
        const val NO_CAMERA = 1
        const val NO_BUTTON = 2
        const val STALE = 3
        const val OPENED = 4
    }
}
