package com.slatex.pos.presentation.features.auth.pin

import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom


data class PinUiState(
    val pin: String = "",
    val isLoading: Boolean = false,
    val empDetails: EmployeeDetailsToDisplay? = null,
    val timeCardState : TimeCardState = TimeCardState.Init,
    val isForTimeCard : Boolean = false
)

data class EmployeeDetailsToDisplay(
    val empList: EmpList,
    val time : String
)

sealed class PinEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : PinEvent()
    data object NavigateHome : PinEvent()
    data object Logout : PinEvent()
    data class OpenBottomSheet(val wantToOpen : Boolean) : PinEvent()

}