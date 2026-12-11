package app.multiclipboard

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.multiclipboard.copy.CopyController
import app.multiclipboard.core.DebugLog
import app.multiclipboard.core.LogPolicy
import app.multiclipboard.core.Splitter
import app.multiclipboard.data.Draft
import app.multiclipboard.data.DraftField
import app.multiclipboard.data.FileStore
import app.multiclipboard.data.InputMode
import app.multiclipboard.data.JsonCodec
import app.multiclipboard.data.Prefs
import app.multiclipboard.data.Template
import app.multiclipboard.data.TemplateField
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { MAIN, TEMPLATES, TEMPLATE_EDITOR, SETTINGS, DEBUG_LOG }

/** One input field on the main screen. */
data class FieldEntry(val id: Long, val label: String, val text: String)

/** One field inside the template editor. */
data class EditorField(val id: Long, val label: String, val defaultText: String)

/** Working copy of a template while it is created or changed. */
class EditorState(val templateId: String?, name: String, fields: List<EditorField>) {
    var name by mutableStateOf(name)
    val fields = mutableStateListOf<EditorField>().apply { addAll(fields) }
    private val initialName = name
    private val initialFields = fields.map { it.label to it.defaultText }

    val isDirty: Boolean
        get() = name != initialName || fields.map { it.label to it.defaultText } != initialFields
}

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val store = FileStore(app.filesDir)
    private var nextId = 1L
    private var saveJob: Job? = null

    // ---- navigation -------------------------------------------------------
    private val backStack = mutableStateListOf(Screen.MAIN)
    val screen: Screen get() = backStack.last()

    // ---- inputs -----------------------------------------------------------
    var mode by mutableStateOf(InputMode.FIELDS)
        private set
    val fields = mutableStateListOf<FieldEntry>()
    var spaceText by mutableStateOf("")
        private set
    var semicolonText by mutableStateOf("")
        private set
    var activeTemplateId by mutableStateOf<String?>(null)
        private set

    /** Field that should receive the keyboard focus next (set after "add field"). */
    var focusFieldId by mutableStateOf<Long?>(null)

    // ---- templates --------------------------------------------------------
    var templates by mutableStateOf<List<Template>>(emptyList())
        private set
    var editor by mutableStateOf<EditorState?>(null)
        private set

    // ---- settings ---------------------------------------------------------
    var intervalMs by mutableIntStateOf(Prefs.intervalMs(app))
        private set
    var reverseOrder by mutableStateOf(Prefs.reverseOrder(app))
        private set
    var logMinutes by mutableIntStateOf(Prefs.logMinutes(app))
        private set
    var logPermanent by mutableStateOf(Prefs.logPermanent(app))
        private set
    var logManual by mutableStateOf(DebugLog.manual)
        private set
    var languageChosen by mutableStateOf(Prefs.languageChosen(app))
        private set

    init {
        loadTemplates()
        loadDraft()
        DebugLog.d(TAG, "state loaded: mode=$mode, fields=${fields.size}, templates=${templates.size}")
    }

    // ---- navigation -------------------------------------------------------

    fun open(target: Screen) {
        if (screen == target) return
        backStack.add(target)
        DebugLog.d(TAG, "screen -> $target")
    }

    /** Returns false when there is nothing to go back to. */
    fun back(): Boolean {
        if (backStack.size <= 1) return false
        val left = backStack.removeAt(backStack.lastIndex)
        if (left == Screen.TEMPLATE_EDITOR) editor = null
        DebugLog.d(TAG, "screen <- $left, now $screen")
        return true
    }

    // ---- inputs -----------------------------------------------------------

    fun selectMode(value: InputMode) {
        if (mode == value) return
        mode = value
        DebugLog.d(TAG, "mode -> $value")
        inputChanged()
    }

    fun updateField(id: Long, text: String) {
        val index = fields.indexOfFirst { it.id == id }
        if (index < 0) return
        fields[index] = fields[index].copy(text = text)
        inputChanged()
    }

    fun addField() {
        if (fields.size >= Splitter.MAX_ENTRIES) return
        val entry = FieldEntry(nextId++, "", "")
        fields.add(entry)
        focusFieldId = entry.id
        DebugLog.d(TAG, "field added, now ${fields.size}")
        inputChanged()
    }

    fun removeField(id: Long) {
        if (fields.size <= 1) return
        fields.removeAll { it.id == id }
        DebugLog.d(TAG, "field removed, now ${fields.size}")
        inputChanged()
    }

    fun updateSpaceText(text: String) {
        spaceText = text
        inputChanged()
    }

    fun updateSemicolonText(text: String) {
        semicolonText = text
        inputChanged()
    }

    /** All entries of the current mode, before the limit and the order are applied. */
    fun currentEntries(): List<String> = when (mode) {
        InputMode.FIELDS -> Splitter.fromFields(fields.map { it.text })
        InputMode.SPACE -> Splitter.bySpaces(spaceText)
        InputMode.SEMICOLON -> Splitter.bySemicolons(semicolonText)
    }

    fun hasFieldInput(): Boolean = fields.any { it.text.isNotEmpty() }

    /** Starts the automatic copy run. Returns false when there is nothing to copy. */
    fun startCopy(): Boolean {
        val entries = Splitter.prepare(currentEntries(), reverseOrder)
        DebugLog.d(
            TAG,
            "copy requested: mode=$mode, entries=${entries.size}, pause=$intervalMs ms, reverse=$reverseOrder",
        )
        return CopyController.start(getApplication(), entries, intervalMs.toLong())
    }

    fun cancelCopy() {
        DebugLog.d(TAG, "copy cancelled by the user")
        CopyController.cancel()
    }

    /** Back to the state right after installation; templates and settings stay. */
    fun resetInputs() {
        CopyController.cancel()
        CopyController.clearResult()
        fields.clear()
        fields.add(FieldEntry(nextId++, "", ""))
        spaceText = ""
        semicolonText = ""
        activeTemplateId = null
        focusFieldId = null
        DebugLog.d(TAG, "inputs reset")
        saveDraftNow()
    }

    private fun inputChanged() {
        CopyController.clearResult()
        scheduleDraftSave()
    }

    // ---- templates --------------------------------------------------------

    fun applyTemplate(template: Template) {
        fields.clear()
        template.fields.take(Splitter.MAX_ENTRIES).forEach {
            fields.add(FieldEntry(nextId++, it.label, it.defaultText))
        }
        if (fields.isEmpty()) fields.add(FieldEntry(nextId++, "", ""))
        activeTemplateId = template.id
        mode = InputMode.FIELDS
        focusFieldId = null
        DebugLog.d(TAG, "template applied: fields=${fields.size}")
        inputChanged()
    }

    fun templateNameExists(name: String): Boolean =
        templates.any { it.name.equals(name.trim(), ignoreCase = true) }

    /** Saves the fields of the main screen as a template; an existing template of that name is replaced. */
    fun saveFieldsAsTemplate(name: String, includeTexts: Boolean) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val templateFields = fields.map {
            TemplateField(it.label, if (includeTexts) it.text else "")
        }
        val existing = templates.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
        val template = Template(existing?.id ?: UUID.randomUUID().toString(), cleanName, templateFields)
        templates = if (existing != null) {
            templates.map { if (it.id == existing.id) template else it }
        } else {
            templates + template
        }
        activeTemplateId = template.id
        DebugLog.d(TAG, "fields saved as template: fields=${templateFields.size}, replaced=${existing != null}")
        saveTemplates()
        scheduleDraftSave()
    }

    fun newTemplate() {
        editor = EditorState(null, "", listOf(EditorField(nextId++, "", "")))
        open(Screen.TEMPLATE_EDITOR)
    }

    fun editTemplate(template: Template) {
        editor = EditorState(
            template.id,
            template.name,
            template.fields.map { EditorField(nextId++, it.label, it.defaultText) },
        )
        open(Screen.TEMPLATE_EDITOR)
    }

    fun editorAddField() {
        val state = editor ?: return
        if (state.fields.size >= Splitter.MAX_ENTRIES) return
        state.fields.add(EditorField(nextId++, "", ""))
    }

    fun editorRemoveField(id: Long) {
        val state = editor ?: return
        if (state.fields.size <= 1) return
        state.fields.removeAll { it.id == id }
    }

    fun editorUpdateField(id: Long, label: String? = null, defaultText: String? = null) {
        val state = editor ?: return
        val index = state.fields.indexOfFirst { it.id == id }
        if (index < 0) return
        val old = state.fields[index]
        state.fields[index] = old.copy(
            label = label ?: old.label,
            defaultText = defaultText ?: old.defaultText,
        )
    }

    fun editorMoveField(id: Long, offset: Int) {
        val state = editor ?: return
        val index = state.fields.indexOfFirst { it.id == id }
        val target = index + offset
        if (index < 0 || target < 0 || target > state.fields.lastIndex) return
        val item = state.fields.removeAt(index)
        state.fields.add(target, item)
    }

    /** Stores the template from the editor. Returns false when the name is missing. */
    fun editorSave(): Boolean {
        val state = editor ?: return false
        val cleanName = state.name.trim()
        if (cleanName.isEmpty()) return false
        val template = Template(
            state.templateId ?: UUID.randomUUID().toString(),
            cleanName,
            state.fields.map { TemplateField(it.label.trim(), it.defaultText) },
        )
        templates = if (state.templateId != null && templates.any { it.id == state.templateId }) {
            templates.map { if (it.id == template.id) template else it }
        } else {
            templates + template
        }
        DebugLog.d(TAG, "template saved: fields=${template.fields.size}, new=${state.templateId == null}")
        saveTemplates()
        back()
        return true
    }

    fun deleteTemplate(id: String) {
        templates = templates.filterNot { it.id == id }
        if (activeTemplateId == id) activeTemplateId = null
        DebugLog.d(TAG, "template deleted, now ${templates.size}")
        saveTemplates()
        scheduleDraftSave()
    }

    // ---- settings ---------------------------------------------------------

    fun changeInterval(value: Int) {
        if (value == intervalMs) return
        intervalMs = value
        Prefs.setIntervalMs(getApplication(), value)
        DebugLog.d(TAG, "setting: pause=$value ms")
    }

    fun changeReverseOrder(value: Boolean) {
        reverseOrder = value
        Prefs.setReverseOrder(getApplication(), value)
        DebugLog.d(TAG, "setting: reverse order=$value")
    }

    fun changeLogMinutes(value: Int) {
        val clean = value.coerceIn(LogPolicy.MIN_MINUTES, LogPolicy.MAX_MINUTES)
        logMinutes = clean
        Prefs.setLogMinutes(getApplication(), clean)
        DebugLog.minutesAfterStart = clean
        DebugLog.d(TAG, "setting: log minutes after start=$clean")
    }

    fun changeLogPermanent(value: Boolean) {
        if (!value) DebugLog.d(TAG, "setting: permanent logging=false")
        logPermanent = value
        Prefs.setLogPermanent(getApplication(), value)
        DebugLog.permanent = value
        if (value) DebugLog.d(TAG, "setting: permanent logging=true")
    }

    /** Manual switch: records from now on until the app is closed. */
    fun changeLogManual(value: Boolean) {
        if (!value) DebugLog.d(TAG, "manual logging switched off")
        logManual = value
        DebugLog.manual = value
        if (value) DebugLog.d(TAG, "manual logging switched on")
    }

    fun confirmLanguageChoice() {
        Prefs.setLanguageChosen(getApplication())
        languageChosen = true
        DebugLog.d(TAG, "language confirmed: ${Prefs.language(getApplication())}")
    }

    // ---- persistence ------------------------------------------------------

    private fun loadTemplates() {
        val json = store.read(FileStore.TEMPLATES) ?: return
        templates = try {
            JsonCodec.templatesFromJson(json)
        } catch (e: Exception) {
            DebugLog.e(TAG, "templates could not be read", e)
            emptyList()
        }
    }

    private fun saveTemplates() {
        val json = JsonCodec.templatesToJson(templates)
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { store.write(FileStore.TEMPLATES, json) }
            if (!ok) DebugLog.e(TAG, "templates could not be written")
        }
    }

    private fun loadDraft() {
        val draft = try {
            store.read(FileStore.DRAFT)?.let { JsonCodec.draftFromJson(it) }
        } catch (e: Exception) {
            DebugLog.e(TAG, "draft could not be read", e)
            null
        } ?: Draft()
        mode = draft.mode
        fields.clear()
        draft.fields.forEach { fields.add(FieldEntry(nextId++, it.label, it.text)) }
        spaceText = draft.spaceText
        semicolonText = draft.semicolonText
        activeTemplateId = draft.templateId?.takeIf { id -> templates.any { it.id == id } }
    }

    private fun draftJson(): String = JsonCodec.draftToJson(
        Draft(
            mode = mode,
            fields = fields.map { DraftField(it.label, it.text) },
            spaceText = spaceText,
            semicolonText = semicolonText,
            templateId = activeTemplateId,
        )
    )

    private fun scheduleDraftSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(DRAFT_SAVE_DELAY_MS)
            val json = draftJson()
            withContext(Dispatchers.IO) { store.write(FileStore.DRAFT, json) }
        }
    }

    /** Writes the draft immediately (used when the app goes to the background or is closed). */
    fun saveDraftNow() {
        saveJob?.cancel()
        store.write(FileStore.DRAFT, draftJson())
    }

    companion object {
        private const val TAG = "ViewModel"
        private const val DRAFT_SAVE_DELAY_MS = 400L
    }
}
