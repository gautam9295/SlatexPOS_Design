package com.slatex.pos.presentation.features.dashboard.settings.printer_settings


enum class AllowedOrderType(
    val backendValue: String,
    val displayText: String
) {
    DINE_IN("0", "Dine In"),
    TAKE_AWAY("1", "Take Away"),
    DELIVERY("2", "Delivery");

    companion object {

        fun options(): List<String> =
            entries.map { it.displayText }

        fun fromBackend(value: String?): Set<AllowedOrderType> {
            if (value.isNullOrBlank()) return emptySet()

            val values = value.split(",").map { it.trim() }
            return entries.filter { it.backendValue in values }.toSet()
        }

        fun toBackend(selected: Set<AllowedOrderType>): String {
            return selected.joinToString(",") { it.backendValue }
        }
    }
}
