package app.multiclipboard.copy

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import app.multiclipboard.core.DebugLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Progress of the automatic copy run, shown in the app and in the notification. */
sealed interface CopyState {
    data object Idle : CopyState
    data class Running(val done: Int, val total: Int) : CopyState
    data class Finished(val copied: Int, val total: Int, val failed: Int) : CopyState
    data class Cancelled(val copied: Int, val total: Int) : CopyState
}

class CopyRequest(val entries: List<String>, val intervalMs: Long)

/** Connects the screen with [CopyService]; both live in the same process. */
object CopyController {
    private const val TAG = "CopyController"

    private val mutableState = MutableStateFlow<CopyState>(CopyState.Idle)
    val state: StateFlow<CopyState> = mutableState.asStateFlow()

    private var pending: CopyRequest? = null

    /** Set by the running service so a run can be stopped from anywhere; returns true if a run was active. */
    @Volatile
    var canceller: (() -> Boolean)? = null

    /** True while the app's screen is visible; a finished run then needs no extra notification. */
    @Volatile
    var appVisible: Boolean = false

    val isRunning: Boolean get() = mutableState.value is CopyState.Running

    /** Starts copying [entries] one after another with [intervalMs] between two copies. */
    fun start(context: Context, entries: List<String>, intervalMs: Long): Boolean {
        if (entries.isEmpty() || isRunning) return false
        synchronized(this) { pending = CopyRequest(entries.toList(), intervalMs) }
        mutableState.value = CopyState.Running(0, entries.size)
        return try {
            val intent = Intent(context, CopyService::class.java).setAction(CopyService.ACTION_START)
            ContextCompat.startForegroundService(context, intent)
            true
        } catch (e: Exception) {
            DebugLog.e(TAG, "could not start the copy service", e)
            synchronized(this) { pending = null }
            mutableState.value = CopyState.Finished(0, entries.size, entries.size)
            false
        }
    }

    @Synchronized
    fun takeRequest(): CopyRequest? = pending.also { pending = null }

    fun publish(state: CopyState) {
        mutableState.value = state
    }

    fun cancel() {
        val stopped = canceller?.invoke() ?: false
        if (!stopped) {
            // The service has not picked the request up (yet): withdraw it and correct the display.
            synchronized(this) { pending = null }
            val current = mutableState.value
            if (current is CopyState.Running) {
                mutableState.value = CopyState.Cancelled(current.done, current.total)
            }
        }
    }

    /** Removes the result of the last run from the screen. */
    fun clearResult() {
        if (!isRunning) mutableState.value = CopyState.Idle
    }
}
