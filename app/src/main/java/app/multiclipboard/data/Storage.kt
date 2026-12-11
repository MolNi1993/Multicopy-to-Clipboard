package app.multiclipboard.data

import app.multiclipboard.core.Splitter
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/** JSON encoding of templates and of the current draft. */
object JsonCodec {

    fun templatesToJson(templates: List<Template>): String {
        val array = JSONArray()
        for (template in templates) {
            val fields = JSONArray()
            for (field in template.fields) {
                fields.put(JSONObject().put("label", field.label).put("text", field.defaultText))
            }
            array.put(
                JSONObject().put("id", template.id).put("name", template.name).put("fields", fields)
            )
        }
        return JSONObject().put("version", 1).put("templates", array).toString()
    }

    fun templatesFromJson(json: String): List<Template> {
        val array = JSONObject(json).optJSONArray("templates") ?: return emptyList()
        val result = ArrayList<Template>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val id = item.optString("id")
            val name = item.optString("name")
            if (id.isEmpty() || name.isEmpty()) continue
            val fieldsJson = item.optJSONArray("fields") ?: JSONArray()
            val fields = ArrayList<TemplateField>()
            for (j in 0 until minOf(fieldsJson.length(), Splitter.MAX_ENTRIES)) {
                val field = fieldsJson.optJSONObject(j) ?: continue
                fields.add(TemplateField(field.optString("label"), field.optString("text")))
            }
            if (fields.isEmpty()) fields.add(TemplateField())
            result.add(Template(id, name, fields))
        }
        return result
    }

    fun draftToJson(draft: Draft): String {
        val fields = JSONArray()
        for (field in draft.fields) {
            fields.put(JSONObject().put("label", field.label).put("text", field.text))
        }
        val root = JSONObject()
            .put("version", 1)
            .put("mode", draft.mode.name)
            .put("fields", fields)
            .put("spaceText", draft.spaceText)
            .put("semicolonText", draft.semicolonText)
        if (draft.templateId != null) root.put("templateId", draft.templateId)
        return root.toString()
    }

    fun draftFromJson(json: String): Draft {
        val root = JSONObject(json)
        val mode = try {
            InputMode.valueOf(root.optString("mode", InputMode.FIELDS.name))
        } catch (e: IllegalArgumentException) {
            InputMode.FIELDS
        }
        val fieldsJson = root.optJSONArray("fields") ?: JSONArray()
        val fields = ArrayList<DraftField>()
        for (i in 0 until minOf(fieldsJson.length(), Splitter.MAX_ENTRIES)) {
            val field = fieldsJson.optJSONObject(i) ?: continue
            fields.add(DraftField(field.optString("label"), field.optString("text")))
        }
        if (fields.isEmpty()) fields.add(DraftField())
        val templateId = if (root.has("templateId")) root.optString("templateId") else null
        return Draft(
            mode = mode,
            fields = fields,
            spaceText = root.optString("spaceText"),
            semicolonText = root.optString("semicolonText"),
            templateId = templateId?.takeIf { it.isNotEmpty() },
        )
    }
}

/** Reads and writes small text files; writes replace the old file only after the new one is complete. */
class FileStore(private val dir: File) {

    fun read(name: String): String? {
        val file = File(dir, name)
        return try {
            if (file.isFile) file.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            null
        }
    }

    @Synchronized
    fun write(name: String, content: String): Boolean {
        return try {
            dir.mkdirs()
            val temp = File(dir, "$name.tmp")
            temp.writeText(content, Charsets.UTF_8)
            val target = File(dir, name)
            if (!temp.renameTo(target)) {
                target.delete()
                if (!temp.renameTo(target)) return false
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        const val TEMPLATES = "templates.json"
        const val DRAFT = "draft.json"
    }
}
