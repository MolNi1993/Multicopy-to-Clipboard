package app.multiclipboard

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.multiclipboard.core.DebugLog
import app.multiclipboard.data.Draft
import app.multiclipboard.data.DraftField
import app.multiclipboard.data.FileStore
import app.multiclipboard.data.InputMode
import app.multiclipboard.data.JsonCodec
import app.multiclipboard.data.Prefs
import app.multiclipboard.data.Template
import app.multiclipboard.data.TemplateField
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StorageTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun templatesSurviveARoundTrip() {
        val templates = listOf(
            Template("id-1", "Form A", listOf(TemplateField("Label 1", "preset"), TemplateField("", ""))),
            Template("id-2", "Form \"B\"; with ünicode", listOf(TemplateField("x", "line\nbreak"))),
        )
        assertEquals(templates, JsonCodec.templatesFromJson(JsonCodec.templatesToJson(templates)))
    }

    @Test
    fun draftSurvivesARoundTrip() {
        val draft = Draft(
            mode = InputMode.SEMICOLON,
            fields = listOf(DraftField("a", "1"), DraftField("", "2")),
            spaceText = "one two",
            semicolonText = "x; y",
            templateId = "id-1",
        )
        assertEquals(draft, JsonCodec.draftFromJson(JsonCodec.draftToJson(draft)))
        val plain = Draft()
        assertEquals(plain, JsonCodec.draftFromJson(JsonCodec.draftToJson(plain)))
    }

    @Test
    fun draftIsLimitedToFortyFields() {
        val draft = Draft(fields = (1..60).map { DraftField("", "v$it") })
        assertEquals(40, JsonCodec.draftFromJson(JsonCodec.draftToJson(draft)).fields.size)
    }

    @Test
    fun fileStoreWritesAndReads() {
        val store = FileStore(File(context.filesDir, "store-test"))
        assertNull(store.read("missing.json"))
        assertTrue(store.write("a.json", "first"))
        assertTrue(store.write("a.json", "second"))
        assertEquals("second", store.read("a.json"))
    }

    @Test
    fun freshInstallationUsesTheEditionDefaults() {
        assertEquals(BuildConfig.DEFAULT_LANGUAGE, Prefs.language(context))
        assertFalse(Prefs.languageChosen(context))
        assertEquals(500, Prefs.intervalMs(context))
        assertFalse(Prefs.reverseOrder(context))
        assertEquals(1, Prefs.logMinutes(context))
        assertFalse(Prefs.logPermanent(context))
    }

    @Test
    fun debugLogWritesATextFileAndCanBeCleared() {
        // A fresh installation is inside the 24 hour window, so logging is active.
        assertTrue(DebugLog.isActive())
        DebugLog.d("Test", "hello log")
        DebugLog.e("Test", "with error", IllegalStateException("boom"))
        val (text, truncated) = DebugLog.readTail(100_000)
        assertFalse(truncated)
        assertTrue(text.contains("Session start:"))
        assertTrue(text.contains("Test: hello log"))
        assertTrue(text.contains("IllegalStateException: boom"))
        assertTrue(DebugLog.logFile()!!.name.endsWith(".txt"))
        DebugLog.clear()
        assertEquals("", DebugLog.readTail(100_000).first)
    }
}
