package com.slatex.pos.presentation.features.dashboard.home.order_history

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.slatex.pos.core.utils.DateUtil.getShortCurrentDate
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.PaidFilterColor
import com.slatex.pos.theme.RefundedFilterColor
import com.slatex.pos.theme.VoidFilterColor

data class OrderHistoryUiState(
    val isInitialLoading: Boolean = false,
    val isPageLoading: Boolean = false,

    val pageNo: Int = 0,
    val orders: List<AllOrderData> = emptyList(),

    val hasReachedEnd: Boolean = false,
    val canPaginate: Boolean = true,
    val isEmpty: Boolean = false,

    /** SEARCH */
    val searchQuery: String = "",

    /** FILTERS */
    val selectedOrderType: OrderTypeFilter = OrderTypeFilter.ORDER_TYPE,
    val selectedOrderStatus: OrderStatusFilter = OrderStatusFilter.ORDER_STATUS,

    /** DROPDOWNS */
    val showTypeMenu: Boolean = false,
    val showStatusMenu: Boolean = false,
    val selectedDate: String? = getShortCurrentDate(),
)

/* ---------------- ORDER TYPE ---------------- */

enum class OrderTypeFilter(
    val apiValue: String,
    val label: String,
    val color: Color
) {
    ORDER_TYPE("", "Order Type", Color.Black),
    DINE_IN("0", "Dine-In", AppDarkBlue),
    TAKE_AWAY("1", "TakeAway", VoidFilterColor),
    DELIVERY("2", "Delivery", PaidFilterColor)
}

/* ---------------- ORDER STATUS ---------------- */

enum class OrderStatusFilter(
    val apiValue: Int,
    val label: String,
    val color: Color
) {
    ORDER_STATUS(0, "Order Status", Color.Black),
    PAID(3, "Paid", PaidFilterColor),
    VOID(4, "Void", VoidFilterColor),
    REFUNDED(5, "Refunded", RefundedFilterColor),
    COMPLIMENTARY(6, "Complimentary", VoidFilterColor)
}

@Immutable
data class OrderHistoryAction(
    val onItemPrint: (data: AllOrderData) -> Unit,
    val onItemInfo: (data: AllOrderData) -> Unit,
)

