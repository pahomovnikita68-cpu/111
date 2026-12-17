package ru.bmz.zayavki.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    @Test
    fun forwardTransitionsAllowed() {
        assertTrue(Rules.canChange(Rules.NEW, Rules.IN_WORK, false))
        assertTrue(Rules.canChange(Rules.IN_WORK, Rules.DONE, false))
    }

    @Test
    fun backwardTransitionsForbidden() {
        assertFalse(Rules.canChange(Rules.DONE, Rules.NEW, true))
        assertFalse(Rules.canChange(Rules.IN_WORK, Rules.NEW, true))
    }

    @Test
    fun newToDoneNeedsComment() {
        assertFalse(Rules.canChange(Rules.NEW, Rules.DONE, false))
        assertTrue(Rules.canChange(Rules.NEW, Rules.DONE, true))
    }

    @Test
    fun titleValidation() {
        assertEquals("Введите тему", Rules.validateTitle("   "))
        assertNotNull(Rules.validateTitle("a".repeat(101)))
        assertNull(Rules.validateTitle("Не работает принтер"))
    }
}
