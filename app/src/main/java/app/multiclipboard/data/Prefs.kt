package app.multiclipboard.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import app.multiclipboard.BuildConfig
import app.multiclipboard.core.Languages
import app.multiclipboard.core.LogPolicy

/** Small settings store. Everything stays in the app's private storage. */
object Prefs {
    private const val FILE = "settings"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_LANGUAGE_CHOSEN = "language_chosen"
    private const val KEY_INTERVAL = "interval_ms"
    private const val KEY_REVERSE = "reverse_order"
    private const val KEY_LOG_MINUTES = "log_minutes"
    private const val KEY_LOG_PERMANENT = "log_permanent"
    private const val KEY_NOTIFICATION_ASKED = "notification_asked"

    const val DEFAULT_INTERVAL_MS = 500

    /** Selectable pauses between two copies, in milliseconds. */
    val INTERVAL_STEPS: List<Int> = listOf(
        100, 200, 300, 400, 500, 750, 1000, 1500, 2000, 3000, 4000, 5000, 7500,
        10_000, 15_000, 20_000, 30_000,
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun language(context: Context): String {
        val stored = prefs(context).getString(KEY_LANGUAGE, null)
        if (Languages.isSupported(stored)) return stored!!
        val fallback = BuildConfig.DEFAULT_LANGUAGE
        return if (Languages.isSupported(fallback)) fallback else "en"
    }

    fun setLanguage(context: Context, code: String) {
        prefs(context).edit { putString(KEY_LANGUAGE, code) }
    }

    /** False until the first-start language screen has been confirmed (only used by editions that show it). */
    fun languageChosen(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LANGUAGE_CHOSEN, false)

    fun setLanguageChosen(context: Context) {
        prefs(context).edit { putBoolean(KEY_LANGUAGE_CHOSEN, true) }
    }

    fun intervalMs(context: Context): Int {
        val stored = prefs(context).getInt(KEY_INTERVAL, DEFAULT_INTERVAL_MS)
        return if (stored in INTERVAL_STEPS) stored else DEFAULT_INTERVAL_MS
    }

    fun setIntervalMs(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_INTERVAL, value) }
    }

    fun reverseOrder(context: Context): Boolean = prefs(context).getBoolean(KEY_REVERSE, false)

    fun setReverseOrder(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_REVERSE, value) }
    }

    fun logMinutes(context: Context): Int =
        prefs(context).getInt(KEY_LOG_MINUTES, LogPolicy.DEFAULT_MINUTES)
            .coerceIn(LogPolicy.MIN_MINUTES, LogPolicy.MAX_MINUTES)

    fun setLogMinutes(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_LOG_MINUTES, value) }
    }

    fun logPermanent(context: Context): Boolean = prefs(context).getBoolean(KEY_LOG_PERMANENT, false)

    fun setLogPermanent(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_LOG_PERMANENT, value) }
    }

    fun notificationAsked(context: Context): Boolean =
        prefs(context).getBoolean(KEY_NOTIFICATION_ASKED, false)

    fun setNotificationAsked(context: Context) {
        prefs(context).edit { putBoolean(KEY_NOTIFICATION_ASKED, true) }
    }
}
