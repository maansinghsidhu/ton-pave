package com.northfield.tonpave.domain

object CsvSanitizer {
    const val MAX_IMPORT_BYTES = 1_048_576
    const val MAX_IMPORT_ITEMS = 500

    private val DANGEROUS_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String?): String {
        val value = raw.orEmpty()
        val firstChar = value.firstOrNull()
        val neutralized = if (firstChar != null && firstChar in DANGEROUS_PREFIXES) {
            "'$value"
        } else {
            value
        }
        val needsQuotes = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun formatRow(cells: List<Any?>): String =
        cells.joinToString(",") { escapeCell(it?.toString()) }

    fun validateImportPayload(bytes: ByteArray): Boolean =
        bytes.size <= MAX_IMPORT_BYTES
}
