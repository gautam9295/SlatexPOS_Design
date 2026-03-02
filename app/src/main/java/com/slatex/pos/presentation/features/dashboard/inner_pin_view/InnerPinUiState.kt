package com.slatex.pos.presentation.features.dashboard.inner_pin_view

import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom


data class InnerPinUiState(
    val pin: String = "",
    val isLoading: Boolean = false,
    val empDetails: EmpList? = null,
)
sealed class InnerPinEvent {
    data class ShowSnackbar(val snackbar: SnackbarVisualsCustom) : InnerPinEvent()
    data class  PinSuccess(val empDetails: EmpList) : InnerPinEvent()
}