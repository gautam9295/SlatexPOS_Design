package com.slatex.pos.presentation.features.order.payment.seat.dialog

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.auth.login.LoginEvent

@Stable
data class SplitBySeatUiState(
    val allOrderData: AllOrderData? = null,
    val initialItems : List<SplitOptionPayments> = emptyList(),
    val originalItems: List<OrderItemsItem> = emptyList(),
    val seatItems: Map<Int, List<SeatItemUi>> = emptyMap(),
    val selectedSeat: Int? = null,
    val selectedItemIds: Set<String> = emptySet(),
)
sealed class SplitBySeatDialogEvent {
    data class Submit(val paymentOptionList: List<SplitOptionPayments>,val updatedItems : List<OrderItemsItem>) : SplitBySeatDialogEvent()
}

data class SeatItemUi(
    val id: String,
    val item: OrderItemsItem,
)
