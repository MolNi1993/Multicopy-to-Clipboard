package app.multiclipboard

import android.app.Application
import app.multiclipboard.core.DebugLog

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        DebugLog.init(this)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            DebugLog.crash(thread, error)
            previous?.uncaughtException(thread, error)
        }
    }
}
