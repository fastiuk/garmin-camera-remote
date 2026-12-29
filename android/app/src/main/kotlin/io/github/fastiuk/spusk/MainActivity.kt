package io.github.fastiuk.spusk

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.CheckBox
import android.widget.TextView

/**
 * Says what the app does with its accessibility access and asks for consent, then helps to turn
 * the service on. Can hide the icon; without it, this screen opens from the page of the app in the
 * accessibility settings.
 */
class MainActivity : Activity() {

    // An alias of this activity, so that the activity itself keeps working without the icon.
    private val icon by lazy { ComponentName(this, "$packageName.Icon") }

    private val consent by lazy { Consent(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        findViewById<View>(R.id.agree).setOnClickListener {
            consent.given = true
            showState()
            findViewById<View>(R.id.scroll).scrollTo(0, 0)
        }
        findViewById<View>(R.id.not_now).setOnClickListener { finish() }
        findViewById<View>(R.id.open_accessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<View>(R.id.open_app_info).setOnClickListener {
            val app = Uri.fromParts("package", packageName, null)
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
        }
        findViewById<View>(R.id.open_source).setOnClickListener { openPage(R.string.source_url) }
        findViewById<View>(R.id.open_privacy).setOnClickListener { openPage(R.string.privacy_url) }
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        findViewById<TextView>(R.id.about).text =
            getString(R.string.about, getString(R.string.source_url), version)
        findViewById<CheckBox>(R.id.show_icon).apply {
            isChecked = isIconShown()
            setOnCheckedChangeListener { _, checked -> showIcon(checked) }
        }
    }

    override fun onResume() {
        super.onResume()
        showState()
    }

    private fun showState() {
        val agreed = consent.given
        for (part in listOf(R.id.setup, R.id.icon_setting)) {
            findViewById<View>(part).visibility = if (agreed) View.VISIBLE else View.GONE
        }
        findViewById<View>(R.id.consent).visibility = if (agreed) View.GONE else View.VISIBLE
        val on = isServiceOn()
        findViewById<TextView>(R.id.status).setText(if (on) R.string.status_on else R.string.status_off)
        findViewById<View>(R.id.restricted).visibility = if (on) View.GONE else View.VISIBLE
    }

    private fun openPage(url: Int) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(url))))
        } catch (_: ActivityNotFoundException) {
            // No browser on the phone; the address of the code is written under the buttons.
        }
    }

    private fun isServiceOn(): Boolean =
        getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }

    private fun isIconShown(): Boolean =
        packageManager.getComponentEnabledSetting(icon) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    private fun showIcon(show: Boolean) {
        val state =
            if (show) PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        packageManager.setComponentEnabledSetting(icon, state, PackageManager.DONT_KILL_APP)
    }
}
