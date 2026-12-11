package app.multiclipboard

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.multiclipboard.copy.CopyController
import app.multiclipboard.copy.CopyState
import app.multiclipboard.data.InputMode
import app.multiclipboard.data.Prefs
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Starts the real activity, checks the behaviour of the screens and stores pictures of them
 * in app/build/outputs/roborazzi for a visual check.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h892dp-420dpi")
class ScreenTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        CopyController.publish(CopyState.Idle)
    }

    @After
    fun tearDown() {
        finish()
        CopyController.publish(CopyState.Idle)
    }

    private fun finish() {
        scenario?.let { started ->
            started.close()
        }
        scenario = null
    }

    private fun launch(language: String? = null): ActivityScenario<MainActivity> {
        if (language != null) {
            Prefs.setLanguage(context, language)
            Prefs.setLanguageChosen(context)
        }
        return ActivityScenario.launch(MainActivity::class.java).also { scenario = it }
    }

    private fun ActivityScenario<MainActivity>.viewModel(block: (MainViewModel) -> Unit) {
        onActivity { block(ViewModelProvider(it)[MainViewModel::class.java]) }
        compose.waitForIdle()
    }

    /**
     * Lets pending layout work finish after a change of screen. Under Robolectric the new screen
     * is only laid out once its element tree has been requested, hence the extra query.
     */
    private fun settle() {
        compose.waitForIdle()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.onAllNodes(isRoot()).fetchSemanticsNodes()
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        captureScreenRoboImage("build/outputs/roborazzi/${BuildConfig.FLAVOR}-$name.png")
    }

    private fun fillSampleForm(model: MainViewModel) {
        repeat(3) { model.addField() }
        model.fields.forEachIndexed { index, entry -> model.updateField(entry.id, "Sample ${index + 1}") }
        model.saveFieldsAsTemplate("Form A", includeTexts = false)
        model.saveFieldsAsTemplate("Form B", includeTexts = true)
        model.focusFieldId = null
    }

    @Test
    fun firstStartFollowsTheEdition() {
        launch()
        if (BuildConfig.FIRST_RUN_LANGUAGE_PICKER) {
            // English first, with the language screen in front.
            compose.onNodeWithText("Choose language").assertIsDisplayed()
            compose.onNodeWithText("Deutsch").assertIsDisplayed()
            shot("01-first-start")
            compose.onNodeWithText("Continue").performClick()
            compose.onNodeWithText("Fields").assertIsDisplayed()
            assertTrue(Prefs.languageChosen(context))
        } else {
            assertEquals("de", Prefs.language(context))
            compose.onNodeWithText("Felder").assertIsDisplayed()
            compose.onNodeWithText("Zurücksetzen").assertIsDisplayed()
            compose.onNodeWithText("Beenden").assertIsDisplayed()
            shot("01-first-start")
        }
    }

    @Test
    fun languagePickerSwitchesTheLanguageAtOnce() {
        assumeTrue(BuildConfig.FIRST_RUN_LANGUAGE_PICKER)
        val started = launch()
        compose.onNodeWithText("Français").performClick()
        compose.waitForIdle()
        assertEquals("fr", Prefs.language(context))
        assertFalse(Prefs.languageChosen(context))
        compose.onNodeWithText("Choisir la langue").assertIsDisplayed()
        shot("02-language-picker-fr")
        compose.onNodeWithText("Continuer").performClick()
        compose.onNodeWithText("Champs").assertIsDisplayed()
        started.recreate()
        compose.onNodeWithText("Champs").assertIsDisplayed()
    }

    @Test
    fun fieldsCanBeAddedUpToFortyAndReset() {
        val started = launch("de")
        compose.onNodeWithText("Kopieren (0)").assertIsNotEnabled()
        compose.onNodeWithText("Feld 1").performTextInput("first")
        compose.onNodeWithText("Kopieren (1)").assertIsDisplayed()
        started.viewModel { model ->
            repeat(60) { model.addField() }
            assertEquals(40, model.fields.size)
            model.focusFieldId = null
        }
        compose.onNodeWithText("40 / 40").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Feld hinzufügen").assertIsNotEnabled()

        compose.onNodeWithText("Zurücksetzen").performClick()
        compose.onNodeWithText("Eingaben zurücksetzen?").assertIsDisplayed()
        shot("03-reset-dialog")
        compose.onAllNodesWithText("Zurücksetzen")[1].performClick()
        started.viewModel { model ->
            assertEquals(1, model.fields.size)
            assertEquals("", model.fields[0].text)
        }
        compose.onNodeWithText("Kopieren (0)").assertIsNotEnabled()
    }

    @Test
    fun mainScreenWithTemplatesAndFields() {
        val started = launch("de")
        started.viewModel(::fillSampleForm)
        compose.onNodeWithText("Form A").assertIsDisplayed()
        compose.onNodeWithText("Kopieren (4)").assertIsDisplayed()
        shot("04-main-fields")

        CopyController.publish(CopyState.Running(2, 4))
        compose.onNodeWithText("Kopiere 2 von 4 …").assertIsDisplayed()
        compose.onNodeWithText("Abbrechen").assertIsDisplayed()
        shot("05-main-copying")

        CopyController.publish(CopyState.Finished(4, 4, 0))
        compose.onNodeWithText("Fertig – kopierte Einträge: 4").assertIsDisplayed()
        shot("06-main-done")
    }

    @Test
    fun spaceAndSemicolonModesSplitTheSingleField() {
        val started = launch("de")
        compose.onNodeWithText("Leerzeichen").performClick()
        started.viewModel { it.updateSpaceText("alpha beta  gamma\ndelta") }
        compose.onNodeWithText("Erkannte Einträge: 4").assertIsDisplayed()
        compose.onNodeWithText("Kopieren (4)").assertIsDisplayed()
        shot("07-space-mode")

        compose.onNodeWithText("Semikolon").performClick()
        started.viewModel { model ->
            assertEquals(InputMode.SEMICOLON, model.mode)
            model.updateSemicolonText("first entry; second entry;third")
        }
        compose.onNodeWithText("Erkannte Einträge: 3").assertIsDisplayed()
        compose.onNodeWithText("first entry").assertIsDisplayed()
        shot("08-semicolon-mode")

        started.viewModel { model -> model.updateSemicolonText((1..45).joinToString(";") { "e$it" }) }
        compose.onNodeWithText("Es werden nur die ersten 40 Einträge kopiert.").assertIsDisplayed()
        compose.onNodeWithText("Kopieren (40)").assertIsDisplayed()
    }

    @Test
    fun templatesCanBeCreatedChangedAndDeleted() {
        val started = launch("de")
        compose.onNodeWithContentDescription("Vorlagen").performClick()
        settle()
        compose.onNodeWithText("Noch keine Vorlagen vorhanden.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Neue Vorlage").performClick()
        settle()
        compose.onNodeWithText("Name der Vorlage").performTextInput("Form A")
        compose.onNodeWithText("Bezeichnung").performTextInput("Caption 1")
        compose.onNodeWithText("Feld hinzufügen").performScrollTo().performClick()
        shot("09-template-editor")
        compose.onNodeWithText("Speichern").performClick()
        settle()
        started.viewModel { model ->
            assertEquals(1, model.templates.size)
            assertEquals("Form A", model.templates[0].name)
            assertEquals(2, model.templates[0].fields.size)
            assertEquals("Caption 1", model.templates[0].fields[0].label)
        }
        compose.onNodeWithText("Felder: 2").assertIsDisplayed()
        shot("10-templates")

        // change
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        settle()
        compose.onNodeWithText("Form A").performTextInput(" changed")
        compose.onNodeWithText("Speichern").performClick()
        settle()
        started.viewModel { model -> assertTrue(model.templates[0].name.contains("changed")) }

        // use
        compose.onNodeWithText("Verwenden").performClick()
        settle()
        started.viewModel { model ->
            assertEquals(Screen.MAIN, model.screen)
            assertEquals(2, model.fields.size)
            assertEquals("Caption 1", model.fields[0].label)
        }
        compose.onNodeWithText("Caption 1").assertIsDisplayed()

        // delete
        compose.onNodeWithContentDescription("Vorlagen").performClick()
        settle()
        compose.onNodeWithContentDescription("Löschen").performClick()
        settle()
        compose.onNodeWithText("Vorlage löschen?").assertIsDisplayed()
        compose.onNodeWithText("Löschen").performClick()
        started.viewModel { model -> assertTrue(model.templates.isEmpty()) }
    }

    @Test
    fun settingsKeepTheLanguageListFoldedAndSwitchLanguage() {
        launch("de")
        compose.onNodeWithContentDescription("Menü").performClick()
        compose.onNodeWithText("Einstellungen").performClick()
        compose.onNodeWithText("Sprache").assertIsDisplayed()
        compose.onNodeWithText("English").assertDoesNotExist()
        shot("11-settings")
        compose.onNodeWithText("Sprache").performClick()
        compose.onNodeWithText("English").assertIsDisplayed()
        compose.onNodeWithText("Русский").assertIsDisplayed()
        shot("12-settings-languages")
        compose.onNodeWithText("English").performClick()
        compose.waitForIdle()
        assertEquals("en", Prefs.language(context))
        compose.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun debugLogScreenShowsTheLog() {
        launch("de")
        compose.onNodeWithContentDescription("Menü").performClick()
        compose.onNodeWithText("Debug-Protokoll").performClick()
        compose.onNodeWithText("Die Protokollierung ist aktiv.").assertIsDisplayed()
        compose.onNodeWithText("Als Datei speichern").assertIsDisplayed()
        shot("13-debug-log")
    }

    @Test
    fun otherLanguagesAndRightToLeftLayout() {
        for (language in listOf("en", "fr", "es", "pt", "ru", "zh", "hi", "bn", "ar", "ur")) {
            val started = launch(language)
            started.viewModel(::fillSampleForm)
            shot("20-main-$language")
            started.viewModel { it.open(Screen.SETTINGS) }
            shot("21-settings-$language")
            finish()
        }
    }

    @Test
    @Config(qualifiers = "+night")
    fun darkTheme() {
        val started = launch("de")
        started.viewModel(::fillSampleForm)
        shot("30-main-dark")
    }

    @Test
    fun privateEditionStartsInGermanWithoutLanguageScreen() {
        assumeFalse(BuildConfig.FIRST_RUN_LANGUAGE_PICKER)
        launch()
        compose.onNodeWithText("Sprache wählen").assertDoesNotExist()
        compose.onNodeWithText("Leerzeichen").assertIsDisplayed()
    }
}
