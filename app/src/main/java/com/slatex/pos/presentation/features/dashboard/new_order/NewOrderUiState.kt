package com.slatex.pos.presentation.features.dashboard.new_order

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.auth.login.LoginEvent
import com.slatex.pos.presentation.features.order.payment.ui.PaymentDialog

// LoginUiState.kt
@Stable
data class NewOrderUiState(
    val currentOrderType: Int = 0,
    val allowedOrderType: List<OrderTypeList> = emptyList(),
    val selectedOrderMode : Int = 1,
    val orderModeList: List<OrderMode> = emptyList(),
    val contactNumber : String = "",
    val name : String = "",
    val email : String = "",
    val noOfPax : String = "",
    val address : String = "",
    val landmark : String = "",
    val city : String = "",
    val zipCode : String = "",
    val notes : String = "",
    val newOrderDialog: NewOrderDialog = NewOrderDialog.None,
)

sealed class NewOrderEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : NewOrderEvent()
    data class NavigateMenu(val allOrderData: AllOrderData) : NewOrderEvent()
}

sealed interface NewOrderDialog {

    object None : NewOrderDialog

    object ContactNumber : NewOrderDialog

    object NoOfPax: NewOrderDialog

}

enum class NewOrderOpenedFrom {
    START_NEW_ORDER,
    HOME_TABLE_UNSELECTED,
    HOME_TABLE_SELECTED,
    UPDATE_ORDER,

}
