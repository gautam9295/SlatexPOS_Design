package com.slatex.pos.presentation.features.order.dialogs.payment_options_dialog

import androidx.compose.runtime.Stable

@Stable
data class InvoicePrintUiState(
    val seats: List<Int> = emptyList(),
    val selectedSeats: List<Int> = emptyList()
)

sealed class InvoicePrintEvent {
    object PrintBySeat : InvoicePrintEvent()
    object Combine : InvoicePrintEvent()
    data class PrintSelectedSeats(val seats: List<Int>) : InvoicePrintEvent()
}
