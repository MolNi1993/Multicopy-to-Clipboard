package app.multiclipboard

import app.multiclipboard.core.LogPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogPolicyTest {
    private val minute = 60_000L
    private val hour = 60 * minute
    private val install = 1_000_000_000_000L

    private fun active(
        now: Long,
        sessionStart: Long,
        minutes: Int = 1,
        permanent: Boolean = false,
        manual: Boolean = false,
    ) = LogPolicy.isActive(now, install, sessionStart, minutes, permanent, manual)

    @Test
    fun activeDuringTheFirstTwentyFourHoursAfterInstallation() {
        // Session started long ago, but the installation is younger than 24 hours.
        assertTrue(active(now = install + 23 * hour + 59 * minute, sessionStart = install))
    }

    @Test
    fun afterTwentyFourHoursOnlyTheFirstMinuteAfterAStart() {
        val start = install + 30 * hour
        assertTrue(active(now = start + 59_000, sessionStart = start))
        assertFalse(active(now = start + 60_000, sessionStart = start))
        assertFalse(active(now = start + 10 * minute, sessionStart = start))
    }

    @Test
    fun durationAfterStartIsAdjustable() {
        val start = install + 30 * hour
        assertTrue(active(now = start + 14 * minute, sessionStart = start, minutes = 15))
        assertFalse(active(now = start + 15 * minute, sessionStart = start, minutes = 15))
    }

    @Test
    fun permanentAndManualAlwaysRecord() {
        val start = install + 300 * hour
        assertTrue(active(now = start + 5 * hour, sessionStart = start, permanent = true))
        assertTrue(active(now = start + 5 * hour, sessionStart = start, manual = true))
    }

    @Test
    fun secondStartWithinTheFirstDayIsStillCoveredByTheInstallWindow() {
        val secondStart = install + 5 * hour
        assertTrue(active(now = secondStart + 30 * minute, sessionStart = secondStart))
    }
}
