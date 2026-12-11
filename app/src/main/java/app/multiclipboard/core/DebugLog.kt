package app.multiclipboard.core

import android.content.Context
import android.os.Build
import app.multiclipboard.BuildConfig
import app.multiclipboard.data.Prefs
import java.io.File
import java.io.PrintWriter
import java.io.RandomAccessFile
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Debug log written to a plain .txt file inside the app's private storage.
 *
 * The log never contains the text the user enters - only counts and lengths.
 * Whether a line is recorded is decided by [LogPolicy].
 */
object DebugLog {
    private const val DIR = "logs"
    private const val FILE_NAME = "debug-log.txt"
    private const val MAX_BYTES = 1_000_000L
    private const val KEEP_BYTES = 500_000

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "debug-log").apply { isDaemon = true }
    }

    // Only touched on the executor thread.
    private val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    @Volatile private var file: File? = null
    @Volatile private var firstInstall = 0L
    @Volatile private var sessionStart = 0L

    @Volatile var minutesAfterStart = LogPolicy.DEFAULT_MINUTES
    @Volatile var permanent = false
    @Volatile var manual = false

    fun init(context: Context) {
        val app = context.applicationContext
        val dir = File(app.filesDir, DIR)
        dir.mkdirs()
        file = File(dir, FILE_NAME)
        sessionStart = System.currentTimeMillis()
        firstInstall = try {
            app.packageManager.getPackageInfo(app.packageName, 0).firstInstallTime
        } catch (e: Exception) {
            sessionStart
        }
        minutesAfterStart = Prefs.logMinutes(app)
        permanent = Prefs.logPermanent(app)
        manual = false
        writeHeader(app)
    }

    fun isActive(now: Long = System.currentTimeMillis()): Boolean =
        file != null && LogPolicy.isActive(now, firstInstall, sessionStart, minutesAfterStart, permanent, manual)

    fun d(tag: String, message: String) = write("D", tag, message, null)

    fun w(tag: String, message: String) = write("W", tag, message, null)

    fun e(tag: String, message: String, error: Throwable? = null) = write("E", tag, message, error)

    /** Called from the uncaught exception handler; writes synchronously because the process is dying. */
    fun crash(thread: Thread, error: Throwable) {
        val target = file ?: return
        val now = System.currentTimeMillis()
        if (!isActive(now)) return
        val line = format(now, "E", "Crash", "uncaught exception in thread ${thread.name}", error, thread.name)
        try {
            executor.submit { append(target, line) }.get(2, TimeUnit.SECONDS)
        } catch (ignored: Exception) {
        }
    }

    /** Waits until everything queued so far is on disk. */
    fun flush() {
        try {
            executor.submit { }.get(2, TimeUnit.SECONDS)
        } catch (ignored: Exception) {
        }
    }

    fun logFile(): File? = file

    /** Returns the end of the log and whether older lines were left out. */
    fun readTail(maxBytes: Int): Pair<String, Boolean> {
        flush()
        val target = file ?: return "" to false
        if (!target.isFile) return "" to false
        return try {
            RandomAccessFile(target, "r").use { raf ->
                val length = raf.length()
                val start = (length - maxBytes).coerceAtLeast(0)
                raf.seek(start)
                val bytes = ByteArray((length - start).toInt())
                raf.readFully(bytes)
                var text = String(bytes, Charsets.UTF_8)
                if (start > 0) text = text.substringAfter('\n', text)
                text to (start > 0)
            }
        } catch (e: Exception) {
            "" to false
        }
    }

    fun clear() {
        val target = file ?: return
        try {
            executor.submit { target.delete() }.get(2, TimeUnit.SECONDS)
        } catch (ignored: Exception) {
        }
    }

    private fun write(level: String, tag: String, message: String, error: Throwable?) {
        val target = file ?: return
        val now = System.currentTimeMillis()
        if (!isActive(now)) return
        val threadName = Thread.currentThread().name
        executor.execute { append(target, format(now, level, tag, message, error, threadName)) }
    }

    private fun format(
        time: Long,
        level: String,
        tag: String,
        message: String,
        error: Throwable?,
        threadName: String,
    ): String {
        val builder = StringBuilder()
        synchronized(stamp) { builder.append(stamp.format(Date(time))) }
        builder.append(' ').append(level).append(" [").append(threadName).append("] ")
            .append(tag).append(": ").append(message).append('\n')
        if (error != null) {
            val writer = StringWriter()
            error.printStackTrace(PrintWriter(writer))
            builder.append(writer.toString().trimEnd()).append('\n')
        }
        return builder.toString()
    }

    private fun append(target: File, text: String) {
        try {
            target.parentFile?.mkdirs()
            if (target.length() > MAX_BYTES) trim(target)
            target.appendText(text, Charsets.UTF_8)
        } catch (ignored: Exception) {
        }
    }

    /** Keeps the newest part of the file once it grows beyond [MAX_BYTES]. */
    private fun trim(target: File) {
        val bytes = target.readBytes()
        val tail = String(bytes, bytes.size - KEEP_BYTES, KEEP_BYTES, Charsets.UTF_8)
        target.writeText("[older entries removed]\n" + tail.substringAfter('\n', tail), Charsets.UTF_8)
    }

    private fun writeHeader(app: Context) {
        val zoned = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US)
        val label = try {
            app.applicationInfo.loadLabel(app.packageManager).toString()
        } catch (e: Exception) {
            "?"
        }
        val line = "=".repeat(64)
        val header = buildString {
            append(line).append('\n')
            append("Session start: ").append(zoned.format(Date(sessionStart))).append('\n')
            append("App: ").append(label).append(", version ").append(BuildConfig.VERSION_NAME)
                .append(" (").append(BuildConfig.VERSION_CODE).append("), edition ")
                .append(BuildConfig.FLAVOR).append(", build ").append(BuildConfig.BUILD_TYPE).append('\n')
            append("Package: ").append(app.packageName).append('\n')
            append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(", Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            append("UI language: ").append(Prefs.language(app)).append('\n')
            append("First installation: ").append(zoned.format(Date(firstInstall))).append('\n')
            append("Logging: 24 h after first installation, then ").append(minutesAfterStart)
                .append(" min after each start, permanent=").append(permanent).append('\n')
            append("Copy settings: pause ").append(Prefs.intervalMs(app)).append(" ms, reverse order=")
                .append(Prefs.reverseOrder(app)).append('\n')
            append(line).append('\n')
        }
        val target = file ?: return
        if (isActive(sessionStart)) executor.execute { append(target, header) }
    }
}
