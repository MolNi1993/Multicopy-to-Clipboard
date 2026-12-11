package app.multiclipboard.core

/** Turns the three input formats into the list of entries that get copied. */
object Splitter {
    /** Upper limit of fields and of entries copied in one run. */
    const val MAX_ENTRIES = 40

    /** ASCII semicolon plus the full-width and the Arabic form produced by some keyboards. */
    private val SEMICOLONS = charArrayOf(';', '；', '؛')

    /** Space mode: every run of white space ends an entry. */
    fun bySpaces(text: String): List<String> {
        val result = ArrayList<String>()
        val current = StringBuilder()
        for (ch in text) {
            if (ch.isWhitespace()) {
                if (current.isNotEmpty()) {
                    result.add(current.toString())
                    current.setLength(0)
                }
            } else {
                current.append(ch)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }

    /** Semicolon mode: every semicolon ends an entry; surrounding white space is dropped. */
    fun bySemicolons(text: String): List<String> =
        text.split(*SEMICOLONS).map { it.trim() }.filter { it.isNotEmpty() }

    /** Field mode: every field that is not blank is one entry, copied exactly as typed. */
    fun fromFields(texts: List<String>): List<String> = texts.filter { it.isNotBlank() }

    /** Applies the entry limit and the copy order. */
    fun prepare(entries: List<String>, reverse: Boolean): List<String> {
        val limited = entries.take(MAX_ENTRIES)
        return if (reverse) limited.reversed() else limited
    }
}
