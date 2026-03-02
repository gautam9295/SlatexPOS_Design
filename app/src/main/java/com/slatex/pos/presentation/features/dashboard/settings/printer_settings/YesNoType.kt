package com.slatex.pos.presentation.features.dashboard.settings.printer_settings

enum class YesNoType(
    val backendValue: String,
    val displayText: String
) {
    YES("1", "Yes"),
    NO("0", "No");

    companion object {
        fun fromBackend(value: String?): YesNoType {
            return entries.firstOrNull { it.backendValue == value } ?: NO
        }

        fun options(): List<String> = entries.map { it.displayText }
    }
}
