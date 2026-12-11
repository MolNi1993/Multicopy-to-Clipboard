package app.multiclipboard.core

/**
 * Decides when the debug log records:
 *  - during the first 24 hours after the first installation,
 *  - afterwards only for [DEFAULT_MINUTES] (adjustable) after every app start,
 *  - always while "permanent" or the manual switch is on.
 */
object LogPolicy {
    const val FIRST_INSTALL_WINDOW_MS = 24L * 60L * 60L * 1000L
    const val DEFAULT_MINUTES = 1
    const val MIN_MINUTES = 1
    const val MAX_MINUTES = 100_000

    fun isActive(
        now: Long,
        firstInstall: Long,
        sessionStart: Long,
        minutesAfterStart: Int,
        permanent: Boolean,
        manual: Boolean,
    ): Boolean {
        if (manual || permanent) return true
        val sinceInstall = now - firstInstall
        if (sinceInstall in 0 until FIRST_INSTALL_WINDOW_MS) return true
        val window = minutesAfterStart.coerceIn(MIN_MINUTES, MAX_MINUTES) * 60_000L
        val sinceStart = now - sessionStart
        return sinceStart in 0 until window
    }
}
