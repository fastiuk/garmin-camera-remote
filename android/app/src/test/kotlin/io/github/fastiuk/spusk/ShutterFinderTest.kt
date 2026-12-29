package io.github.fastiuk.spusk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShutterFinderTest {
    private val portrait = Box(0, 0, 1080, 2400)
    private val landscape = Box(0, 0, 2400, 1080)

    private fun view(name: String, x: Int, y: Int, w: Int, h: Int = w, clickable: Boolean = true) =
        ScreenView(name, Box(x - w / 2, y - h / 2, x + w / 2, y + h / 2), clickable)

    @Test
    fun findsNamedButton() {
        for (name in listOf("shutter_button", "ShutterButton", "btn_capture", "capture_image_button", "take_photo")) {
            val views = listOf(view("gallery", 200, 2000, 150), view(name, 540, 2000, 220, clickable = false))
            assertEquals(name, 1, ShutterFinder.byName(portrait, views))
        }
    }

    @Test
    fun takesTheButtonAndNotItsRelatives() {
        val views = listOf(
            view("capture_layout", 540, 1200, 1080, 2400),
            view("shutter_speed_slider", 540, 1700, 900, 120),
            view("capture_mode", 900, 200, 90),
            view("shutter_button", 540, 2000, 220),
        )
        assertEquals(3, ShutterFinder.byName(portrait, views))
        assertNull(ShutterFinder.byName(portrait, views.dropLast(1)))
    }

    @Test
    fun shutterSpeedIsNotTheShutter() {
        for (name in listOf("btnShutterManual", "btnShutterAuto", "pillShutter", "captureModeCapsule")) {
            assertNull(name, ShutterFinder.byName(portrait, listOf(view(name, 540, 2000, 220))))
        }
    }

    /** Sizes and names as in RawCam 1.4.8. */
    @Test
    fun findsRecordButtonAmongShutterSpeedControls() {
        val views = listOf(
            view("btnGalleryThumbnail", 322, 1871, 126),
            view("btnCameraTogglePermanent", 758, 1871, 126),
            view("pillShutterPortrait", 367, 2102, 233, 116),
            view("pillFocusPortrait", 609, 2102, 233, 116),
            view("captureModeCapsulePortrait", 920, 2097, 262, 126, clickable = false),
            view("btnPhotoModePortrait", 975, 2096, 111),
            view("btnRecord", 540, 1871, 156),
        )
        assertNull(ShutterFinder.byName(portrait, views))
        assertEquals(6, ShutterFinder.byPlace(portrait, views))
    }

    @Test
    fun findsNamelessButtonByPlace() {
        val row = listOf(view("", 200, 2000, 150), view("", 540, 2000, 220), view("", 880, 2000, 150))
        assertNull(ShutterFinder.byName(portrait, row))
        assertEquals(1, ShutterFinder.byPlace(portrait, row))
    }

    @Test
    fun findsItWhenThePhoneIsOnItsSide() {
        assertEquals(0, ShutterFinder.byPlace(landscape, listOf(view("", 2100, 540, 220))))
        assertEquals(0, ShutterFinder.byPlace(landscape, listOf(view("", 300, 540, 220))))
        assertNull(ShutterFinder.byPlace(landscape, listOf(view("", 1200, 540, 220))))
    }

    @Test
    fun countsFromTheWindowAndNotFromTheScreen() {
        val lowerHalf = Box(0, 1200, 1080, 2400)
        assertEquals(0, ShutterFinder.byPlace(Box(0, 1100, 1080, 2400), listOf(view("", 540, 2200, 220))))
        assertNull(ShutterFinder.byPlace(lowerHalf, listOf(view("", 540, 1300, 220))))
    }

    @Test
    fun aButtonInsideItsFrameIsNotARival() {
        val views = listOf(view("", 540, 2000, 240), view("", 540, 2000, 220))
        assertEquals(0, ShutterFinder.byPlace(portrait, views))
    }

    @Test
    fun doesNotGuessWhenUnsure() {
        val doubtful = mapOf(
            "two alike" to listOf(view("", 540, 1600, 220), view("", 540, 2100, 210)),
            "wide OK button" to listOf(view("", 540, 2100, 800, 150)),
            "whole preview" to listOf(view("", 540, 1900, 1000)),
            "small icon" to listOf(view("", 540, 2100, 90)),
            "corner" to listOf(view("", 900, 2100, 220)),
            "top" to listOf(view("", 540, 300, 220)),
            "not clickable" to listOf(view("", 540, 2000, 220, clickable = false)),
            "nothing" to emptyList(),
        )
        doubtful.forEach { (what, views) -> assertNull(what, ShutterFinder.byPlace(portrait, views)) }
        assertNull(ShutterFinder.byPlace(Box(0, 0, 0, 0), listOf(view("", 0, 0, 0))))
    }
}
