package io.github.fastiuk.spusk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Does nothing itself. Android holds broadcasts to a background app for half a second, but not
 * when one of them is also meant for a receiver declared in the manifest. This is that receiver;
 * the messages are read by the one that Garmin's library registers.
 */
class PromptDelivery : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Unit
}
