package io.github.fastiuk.spusk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LastPressTest {
    private val last = LastPress()

    @Test
    fun repeatedPressKeepsItsAnswer() {
        assertTrue(last.isNew(Press(7, 1000)))
        assertNull(last.answer)
        last.answered(Press(7, 1000), 0)
        assertFalse(last.isNew(Press(7, 1000)))
        assertEquals(0, last.answer)
    }

    @Test
    fun nextPressStartsClean() {
        last.isNew(Press(7, 1000))
        last.answered(Press(7, 1000), 0)
        assertTrue(last.isNew(Press(8, 1002)))
        last.answered(Press(7, 1000), 1)
        assertNull(last.answer)
    }

    @Test
    fun sameNumberAtAnotherTimeIsNew() {
        last.isNew(Press(7, 1000))
        assertTrue(last.isNew(Press(7, 2000)))
    }
}
