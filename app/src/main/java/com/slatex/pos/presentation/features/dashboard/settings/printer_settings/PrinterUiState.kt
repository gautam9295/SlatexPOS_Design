package com.slatex.pos.presentation.features.dashboard.settings.printer_settings

import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

data class PrinterUiState(
    val printerList: List<PrinterDetail> = emptyList(),
    val selectedPrinter: PrinterDetail? = null,
    val invoiceTypes: List<String> = InvoicePrintType.options(),
    val selectedInvoiceTypeIndex: Int = 0,
    val kitchenPrinterTypes: List<String> = KitchenPrinterType.options(),
    val selectedKitchenPrinterTypeIndex: Int = 0,
    val cashVaultOptions: List<String> = YesNoType.options(),
    val selectedCashVaultIndex: Int = 0,
    val orderTypeOptions: List<String> = AllowedOrderType.options(),
    val selectedOrderTypeIndexes: Set<Int> = emptySet(),
    val isLoading: Boolean = false
)

sealed class PrinterSettingsEvent {
    data class ShowSnackbar(
        val snackbarData: SnackbarVisualsCustom
    ) : PrinterSettingsEvent()
}
