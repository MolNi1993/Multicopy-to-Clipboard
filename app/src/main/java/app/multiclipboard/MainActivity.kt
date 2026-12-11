package app.multiclipboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.multiclipboard.copy.CopyController
import app.multiclipboard.copy.CopyService
import app.multiclipboard.core.DebugLog
import app.multiclipboard.core.Languages
import app.multiclipboard.data.Prefs
import app.multiclipboard.ui.AppRoot
import app.multiclipboard.ui.ClipboardTheme
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory { initializer { MainViewModel(application) } }
    }

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            DebugLog.d(TAG, "notification permission granted=$granted")
            // Copying works either way; without the permission only the progress notification is hidden.
            viewModel.startCopy()
        }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(Languages.wrap(newBase, Prefs.language(newBase)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        DebugLog.d(TAG, "onCreate, language=${Prefs.language(this)}, restored=${savedInstanceState != null}")
        setContent {
            ClipboardTheme {
                AppRoot(
                    viewModel = viewModel,
                    onCopy = ::requestCopy,
                    onQuit = ::quit,
                    onLanguageSelected = ::changeLanguage,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        CopyController.appVisible = true
    }

    override fun onStop() {
        CopyController.appVisible = false
        viewModel.saveDraftNow()
        DebugLog.d(TAG, "onStop")
        super.onStop()
    }

    private fun requestCopy() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission && !Prefs.notificationAsked(this)) {
            Prefs.setNotificationAsked(this)
            DebugLog.d(TAG, "asking for the notification permission")
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.startCopy()
        }
    }

    private fun changeLanguage(code: String) {
        if (code == Prefs.language(this)) return
        Prefs.setLanguage(this, code)
        DebugLog.d(TAG, "language -> $code")
        recreate()
    }

    /** Ends a running copy, closes the screen and stops the app's process. */
    private fun quit() {
        DebugLog.d(TAG, "quit requested")
        viewModel.saveDraftNow()
        CopyController.cancel()
        stopService(Intent(this, CopyService::class.java))
        DebugLog.flush()
        finishAndRemoveTask()
        Handler(Looper.getMainLooper()).postDelayed({ exitProcess(0) }, QUIT_DELAY_MS)
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val QUIT_DELAY_MS = 350L
    }
}
