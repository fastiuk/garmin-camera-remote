package io.github.fastiuk.spusk

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left
    val height get() = bottom - top
    val centerX get() = (left + right) / 2f
    val centerY get() = (top + bottom) / 2f
}

/** A view on the screen, as far as the search for the shutter button needs to know it. */
data class ScreenView(val name: String, val box: Box, val clickable: Boolean)

/** Finds the shutter button of a camera app that nobody described in advance. */
object ShutterFinder {
    private val NAMES = setOf("shutter", "capture", "take")
    private val FILLERS = Regex("button|btn|camera|photo|picture|image|icon|view")

    /**
     * The button is named by its developers; the largest one with a fitting name and shape.
     * "Shutter" is also the shutter speed, so a name with any other word in it does not count.
     */
    fun byName(window: Box, views: List<ScreenView>): Int? = views.indices
        .filter { i ->
            val name = views[i].name.lowercase().filter(Char::isLetterOrDigit).replace(FILLERS, "")
            name in NAMES && looksLikeButton(window, views[i].box, 0.6f, 0.1f..0.6f)
        }
        .maxByOrNull { views[it].box.width }

    /**
     * A nameless button is recognised by its place: large, about as wide as high, on the middle
     * line of the screen near its end. If two of them fit, there is no telling, so none is taken.
     */
    fun byPlace(window: Box, views: List<ScreenView>): Int? {
        val fitting = views.indices
            .filter { i ->
                views[i].clickable && looksLikeButton(window, views[i].box, 0.8f, 0.12f..0.4f) &&
                    isAtTheEndOfTheMiddleLine(window, views[i].box)
            }
            .sortedByDescending { views[it].box.width }
        val largest = fitting.firstOrNull() ?: return null
        val rival = fitting.drop(1).any {
            !overlap(views[it].box, views[largest].box) &&
                views[it].box.width > views[largest].box.width * 0.8f
        }
        return largest.takeUnless { rival }
    }

    private fun looksLikeButton(
        window: Box, box: Box, minRoundness: Float, size: ClosedFloatingPointRange<Float>,
    ): Boolean {
        val shortSide = min(window.width, window.height)
        if (shortSide <= 0 || box.width <= 0 || box.height <= 0) return false
        val longest = max(box.width, box.height).toFloat()
        return min(box.width, box.height) / longest >= minRoundness && longest / shortSide in size
    }

    private fun isAtTheEndOfTheMiddleLine(window: Box, box: Box): Boolean {
        val x = (box.centerX - window.left) / window.width
        val y = (box.centerY - window.top) / window.height
        return if (window.height >= window.width) {
            abs(x - 0.5f) <= 0.06f && y >= 0.6f
        } else {
            // On its side, the phone has the button on the right or on the left.
            abs(y - 0.5f) <= 0.06f && (x >= 0.6f || x <= 0.4f)
        }
    }

    private fun overlap(a: Box, b: Box) =
        a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom
}
