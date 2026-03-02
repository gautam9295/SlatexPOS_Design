package com.slatex.pos.presentation.features.dashboard.settings.printer_settings



enum class KitchenPrinterType(
    val backendValue: String,
    val displayText: String
) {
    AUTO("3", "Auto"),
    DEFAULT("2", "Default"),
    NO("1", "No");

    companion object {
        fun fromBackend(value: String?): KitchenPrinterType {
            return entries.firstOrNull { it.backendValue == value } ?: NO
        }

        fun options(): List<String> = entries.map { it.displayText }
    }
}