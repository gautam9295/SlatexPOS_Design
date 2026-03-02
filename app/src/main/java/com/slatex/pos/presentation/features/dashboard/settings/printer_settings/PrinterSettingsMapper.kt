package com.slatex.pos.presentation.features.dashboard.settings.printer_settings


object PrinterSettingsMapper {

    fun invoiceTypeBackend(index: Int): String {
        return InvoicePrintType.entries
            .getOrNull(index)
            ?.backendValue
            ?: InvoicePrintType.NO.backendValue
    }

    fun kitchenTypeBackend(index: Int): String {
        return KitchenPrinterType.entries
            .getOrNull(index)
            ?.backendValue
            ?: KitchenPrinterType.NO.backendValue
    }

    fun cashVaultBackend(index: Int): String {
        return YesNoType.entries
            .getOrNull(index)
            ?.backendValue
            ?: YesNoType.NO.backendValue
    }

    fun allowedOrderTypeBackend(indexes: Set<Int>): String {
        val selectedEnums = indexes.mapNotNull {
            AllowedOrderType.entries.getOrNull(it)
        }.toSet()

        return AllowedOrderType.toBackend(selectedEnums)
    }
}
