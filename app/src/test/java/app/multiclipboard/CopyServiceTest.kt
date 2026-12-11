package app.multiclipboard

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import app.multiclipboard.copy.CopyController
import app.multiclipboard.copy.CopyService
import app.multiclipboard.copy.CopyState
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController

@RunWith(RobolectricTestRunner::class)
class CopyServiceTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val seen = ArrayList<String>()
    private lateinit var clipboard: ClipboardManager
    private var service: ServiceController<CopyService>? = null

    @Before
    fun setUp() {
        CopyController.publish(CopyState.Idle)
        clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.addPrimaryClipChangedListener {
            seen.add(clipboard.primaryClip!!.getItemAt(0).text.toString())
        }
    }

    @After
    fun tearDown() {
        service?.destroy()
        CopyController.publish(CopyState.Idle)
    }

    /** Robolectric records the start request; this hands it to a real service instance. */
    private fun runStartedService() {
        val intent = shadowOf(app).nextStartedService
        assertEquals(CopyService.ACTION_START, intent.action)
        service = Robolectric.buildService(CopyService::class.java, intent).create().startCommand(0, 1)
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun advance(milliseconds: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(milliseconds))
    }

    @Test
    fun copiesEveryEntryOneAfterAnotherWithoutFurtherInput() {
        assertTrue(CopyController.start(app, listOf("alpha", "beta", "gamma"), 500))
        runStartedService()
        assertEquals(listOf("alpha"), seen)
        assertEquals(CopyState.Running(1, 3), CopyController.state.value)

        advance(499)
        assertEquals(listOf("alpha"), seen)
        advance(1)
        assertEquals(listOf("alpha", "beta"), seen)
        advance(500)
        assertEquals(listOf("alpha", "beta", "gamma"), seen)
        assertEquals(CopyState.Finished(3, 3, 0), CopyController.state.value)
        assertEquals("gamma", clipboard.primaryClip!!.getItemAt(0).text.toString())
    }

    @Test
    fun aSingleEntryFinishesImmediately() {
        assertTrue(CopyController.start(app, listOf("only"), 2000))
        runStartedService()
        assertEquals(listOf("only"), seen)
        assertEquals(CopyState.Finished(1, 1, 0), CopyController.state.value)
    }

    @Test
    fun fortyEntriesAreAllCopied() {
        val entries = (1..40).map { "entry $it" }
        assertTrue(CopyController.start(app, entries, 100))
        runStartedService()
        advance(39 * 100L)
        assertEquals(entries, seen)
        assertEquals(CopyState.Finished(40, 40, 0), CopyController.state.value)
    }

    @Test
    fun cancelStopsTheRun() {
        assertTrue(CopyController.start(app, listOf("a", "b", "c", "d"), 1000))
        runStartedService()
        advance(1000)
        assertEquals(listOf("a", "b"), seen)
        CopyController.cancel()
        advance(5000)
        assertEquals(listOf("a", "b"), seen)
        assertEquals(CopyState.Cancelled(2, 4), CopyController.state.value)
    }

    @Test
    fun cancelBeforeTheServiceStartsWithdrawsTheRequest() {
        assertTrue(CopyController.start(app, listOf("a", "b"), 500))
        CopyController.cancel()
        assertEquals(CopyState.Cancelled(0, 2), CopyController.state.value)
        runStartedService()
        advance(2000)
        assertTrue(seen.isEmpty())
        assertEquals(CopyState.Cancelled(0, 2), CopyController.state.value)
    }

    @Test
    fun nothingStartsWithoutEntriesOrWhileRunning() {
        assertFalse(CopyController.start(app, emptyList(), 500))
        assertTrue(CopyController.start(app, listOf("a", "b"), 500))
        assertFalse(CopyController.start(app, listOf("c"), 500))
    }
}
