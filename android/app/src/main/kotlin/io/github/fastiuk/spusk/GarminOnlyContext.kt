package io.github.fastiuk.spusk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter

/**
 * Garmin's library listens to messages from the watch with a receiver open to every app on the
 * phone, so any of them could fake a press. Registered through this context, the receiver takes
 * broadcasts only from holders of a permission that Android grants to Garmin Connect alone: it is
 * declared there and tied to Garmin's signature.
 */
class GarminOnlyContext(base: Context) : ContextWrapper(base) {

    override fun registerReceiver(receiver: BroadcastReceiver?, filter: IntentFilter?): Intent? =
        registerReceiver(receiver, filter, RECEIVER_EXPORTED)

    override fun registerReceiver(receiver: BroadcastReceiver?, filter: IntentFilter?, flags: Int): Intent? =
        super.registerReceiver(receiver, filter, SENDER_PERMISSION, null, flags)

    private companion object {
        const val SENDER_PERMISSION =
            "com.garmin.android.apps.connectmobile.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    }
}
