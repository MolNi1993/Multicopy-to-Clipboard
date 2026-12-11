package app.multiclipboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.multiclipboard.BuildConfig
import app.multiclipboard.MainViewModel
import app.multiclipboard.Screen
import app.multiclipboard.data.Prefs

@Composable
fun AppRoot(
    viewModel: MainViewModel,
    onCopy: () -> Unit,
    onQuit: () -> Unit,
    onLanguageSelected: (String) -> Unit,
) {
    val context = LocalContext.current
    // The activity is recreated whenever the language changes, so reading it once is enough.
    val language = remember { Prefs.language(context) }

    if (BuildConfig.FIRST_RUN_LANGUAGE_PICKER && !viewModel.languageChosen) {
        LanguagePickerScreen(
            current = language,
            onSelect = onLanguageSelected,
            onContinue = viewModel::confirmLanguageChoice,
        )
        return
    }

    val screen = viewModel.screen
    // The template editor handles "back" itself because it may have unsaved changes.
    BackHandler(enabled = screen != Screen.MAIN && screen != Screen.TEMPLATE_EDITOR) {
        viewModel.back()
    }

    when (screen) {
        Screen.MAIN -> MainScreen(viewModel, onCopy, onQuit)
        Screen.TEMPLATES -> TemplatesScreen(viewModel)
        Screen.TEMPLATE_EDITOR -> TemplateEditorScreen(viewModel)
        Screen.SETTINGS -> SettingsScreen(viewModel, language, onLanguageSelected)
        Screen.DEBUG_LOG -> DebugLogScreen(viewModel)
    }
}
