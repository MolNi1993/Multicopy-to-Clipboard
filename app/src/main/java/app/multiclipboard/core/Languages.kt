package app.multiclipboard.core

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** One selectable interface language. [code] is also the resource qualifier. */
data class AppLanguage(val code: String, val nativeName: String)

object Languages {
    val all: List<AppLanguage> = listOf(
        AppLanguage("de", "Deutsch"),
        AppLanguage("en", "English"),
        AppLanguage("zh", "中文（普通话）"),
        AppLanguage("hi", "हिन्दी"),
        AppLanguage("es", "Español"),
        AppLanguage("fr", "Français"),
        AppLanguage("ar", "العربية"),
        AppLanguage("bn", "বাংলা"),
        AppLanguage("pt", "Português"),
        AppLanguage("ru", "Русский"),
        AppLanguage("ur", "اردو"),
    )

    fun isSupported(code: String?): Boolean = all.any { it.code == code }

    fun byCode(code: String): AppLanguage = all.firstOrNull { it.code == code } ?: all[1]

    fun localeFor(code: String): Locale = when (code) {
        "zh" -> Locale.SIMPLIFIED_CHINESE
        else -> Locale.forLanguageTag(code)
    }

    /** Returns a context whose resources resolve in the given app language. */
    fun wrap(base: Context, code: String): Context {
        val config = Configuration(base.resources.configuration)
        config.setLocale(localeFor(code))
        return base.createConfigurationContext(config)
    }
}
