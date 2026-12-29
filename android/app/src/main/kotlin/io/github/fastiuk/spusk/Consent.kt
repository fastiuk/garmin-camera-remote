package io.github.fastiuk.spusk

import android.content.Context

/** Whether the user has agreed to what the app does with its accessibility access. */
class Consent(context: Context) {
    private val preferences = context.getSharedPreferences("consent", Context.MODE_PRIVATE)

    var given: Boolean
        get() = preferences.getBoolean(KEY, false)
        set(value) = preferences.edit().putBoolean(KEY, value).apply()

    private companion object {
        const val KEY = "given"
    }
}
