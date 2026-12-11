package app.multiclipboard

import app.multiclipboard.core.Splitter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitterTest {

    @Test
    fun spaceModeSplitsAtEverySpace() {
        assertEquals(listOf("alpha", "beta", "gamma"), Splitter.bySpaces("alpha beta gamma"))
    }

    @Test
    fun spaceModeIgnoresRepeatedAndSurroundingWhiteSpace() {
        assertEquals(listOf("one", "two", "three"), Splitter.bySpaces("  one   two\tthree\n"))
        assertEquals(listOf("a", "b"), Splitter.bySpaces("a b"))
        assertTrue(Splitter.bySpaces("   ").isEmpty())
        assertTrue(Splitter.bySpaces("").isEmpty())
    }

    @Test
    fun spaceModeKeepsSemicolonsInsideWords() {
        assertEquals(listOf("a;b", "c"), Splitter.bySpaces("a;b c"))
    }

    @Test
    fun semicolonModeSplitsAtEverySemicolon() {
        assertEquals(listOf("first entry", "second", "third one"), Splitter.bySemicolons("first entry;second ; third one"))
    }

    @Test
    fun semicolonModeDropsEmptyPartsAndKeepsInnerSpaces() {
        assertEquals(listOf("a b", "c"), Splitter.bySemicolons(";; a b ;;c;"))
        assertTrue(Splitter.bySemicolons(" ; ; ").isEmpty())
    }

    @Test
    fun semicolonModeKeepsLineBreaksInsideAnEntry() {
        assertEquals(listOf("line 1\nline 2", "x"), Splitter.bySemicolons("line 1\nline 2;x"))
    }

    @Test
    fun semicolonModeAcceptsFullWidthAndArabicSemicolons() {
        assertEquals(listOf("a", "b", "c"), Splitter.bySemicolons("a；b؛c"))
    }

    @Test
    fun fieldModeSkipsBlankFieldsAndKeepsTextUnchanged() {
        assertEquals(listOf(" padded ", "x"), Splitter.fromFields(listOf("", " padded ", "   ", "x")))
    }

    @Test
    fun prepareLimitsToFortyEntries() {
        val many = (1..55).map { "e$it" }
        val prepared = Splitter.prepare(many, reverse = false)
        assertEquals(40, prepared.size)
        assertEquals("e1", prepared.first())
        assertEquals("e40", prepared.last())
    }

    @Test
    fun prepareReversesAfterLimiting() {
        val many = (1..45).map { "e$it" }
        val prepared = Splitter.prepare(many, reverse = true)
        assertEquals(40, prepared.size)
        assertEquals("e40", prepared.first())
        assertEquals("e1", prepared.last())
    }
}
