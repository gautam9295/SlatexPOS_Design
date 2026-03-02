package com.slatex.pos.presentation.features.order.dialogs.payment_options_dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@Stable
class InvoicePrintOptionsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(InvoicePrintUiState())
    val uiState: StateFlow<InvoicePrintUiState> = _uiState

    private val _events = MutableSharedFlow<InvoicePrintEvent>()
    val events = _events.asSharedFlow()

    fun setSeats(list: List<Int>) {
        _uiState.update {
            it.copy(seats = list)
        }
    }

    fun onSeatClick(seat: Int) {
        _uiState.update {
            val updated = it.selectedSeats.toMutableList()
            if (updated.contains(seat)) updated.remove(seat) else updated.add(seat)
            it.copy(selectedSeats = updated)
        }
    }

    fun onPrintBySeat() = sendEvent(InvoicePrintEvent.PrintBySeat)

    fun onCombine() = sendEvent(InvoicePrintEvent.Combine)

    fun onPrintSelectedSeats() {
        sendEvent(
            InvoicePrintEvent.PrintSelectedSeats(_uiState.value.selectedSeats)
        )
        clearSelection()
    }

    private fun sendEvent(event: InvoicePrintEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun clearSelection() {
        _uiState.update {
            it.copy(selectedSeats = emptyList())
        }
    }
}
