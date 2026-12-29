package io.github.fastiuk.spusk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PressTest {
    @Test
    fun readsPress() {
        assertEquals(Press(7, 1000), Press.parse(listOf(mapOf("id" to 7, "t" to 1000))))
    }

    @Test
    fun ignoresAnythingElse() {
        val junk = listOf(
            null, emptyList(), listOf("x"), listOf(null), listOf(emptyMap<Any, Any>()),
            listOf(mapOf("id" to "7", "t" to 1000)), listOf(mapOf("id" to 7)),
            listOf(mapOf("id" to 7, "t" to 1000), "more"),
        )
        junk.forEach { assertNull(it.toString(), Press.parse(it)) }
    }

    @Test
    fun oldPressIsStale() {
        val press = Press(7, 1000)
        assertFalse(press.isStale(1003))
        assertTrue(press.isStale(1060))
    }
}
