package app.multiclipboard.data

/** The three ways of entering text. */
enum class InputMode { FIELDS, SPACE, SEMICOLON }

/** One field of a template: an optional caption and an optional preset text. */
data class TemplateField(val label: String = "", val defaultText: String = "")

/** A saved set of fields. */
data class Template(val id: String, val name: String, val fields: List<TemplateField>)

/** Everything the user has typed, kept so nothing is lost when Android stops the app. */
data class Draft(
    val mode: InputMode = InputMode.FIELDS,
    val fields: List<DraftField> = listOf(DraftField()),
    val spaceText: String = "",
    val semicolonText: String = "",
    val templateId: String? = null,
)

data class DraftField(val label: String = "", val text: String = "")
