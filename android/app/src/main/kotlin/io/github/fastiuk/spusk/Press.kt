package io.github.fastiuk.spusk

import kotlin.math.abs

/** One press of START on the watch. */
data class Press(val id: Int, val time: Long) {

    /** Garmin Connect may deliver a message long after it was sent; such a photo is not wanted. */
    fun isStale(now: Long): Boolean = abs(now - time) > MAX_AGE_SECONDS

    companion object {
        private const val MAX_AGE_SECONDS = 15L

        /** Messages come from outside this app, so anything unexpected gives null. */
        fun parse(message: List<*>?): Press? {
            val data = message?.singleOrNull() as? Map<*, *> ?: return null
            val id = data["id"] as? Int ?: return null
            val time = data["t"] as? Number ?: return null
            return Press(id, time.toLong())
        }
    }
}
