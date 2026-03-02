package com.slatex.pos.presentation.features.dashboard.home

import androidx.compose.ui.graphics.Color
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.tablayout.dto.TabItem
import com.slatex.pos.theme.AllFilterColor
import com.slatex.pos.theme.OpenFilterColor
import com.slatex.pos.theme.PaidFilterColor
import com.slatex.pos.theme.RefundedFilterColor
import com.slatex.pos.theme.VoidFilterColor

data class HomeUiState(

    /* ---------- Tabs ---------- */

    val tabs: List<TabItem> = emptyList(),
    val selectedTab: Int = -1,

    /* ---------- Search & Filters ---------- */

    val searchQuery: String = "",
    val showFilterMenu: Boolean = false,
    val selectedStatus: String = "Open",

    val statusColorMap: Map<String, Color> = mapOf(
        "All" to AllFilterColor,
        "Open" to OpenFilterColor,
        "Paid" to PaidFilterColor,
        "Void" to VoidFilterColor,
        "Refunded" to RefundedFilterColor,
        "Complimentary" to VoidFilterColor,
    ),

    /* ---------- Dialog State ---------- */

    val allOrderData: AllOrderData? = null,
    val showAcceptOrderAlertDialog: Boolean = false,
    val showRejectOrderAlertDialog: Boolean = false,
)

/* ---------- Events ---------- */

sealed class HomeEvent {
    data class TableClick(
        val canvasItem: CanvasItem,
        val allOrderData: AllOrderData?
    ) : HomeEvent()
}

/* ---------- Order Grid UI Model ---------- */

data class OrderUiModel(
    val sessionId: String,
    val ticketNo: String,
    val invoiceNo: String,
    val headerIcon: Int,
    val headerTitle: String,
    val headerBgColor: Color,
    val headerContentColor: Color,

    val formattedDate: String,
    val millCollectionDateTime: String,

    val totalAmount: String,

    val tableName: String?,
    val orderModeName: String,

    val paymentStatusName: String,
    val paymentStatusColor: Color,

    val userName: String?,
    val phoneNumber: String?,
    val addressText: String?,

    val showAcceptRejectButtons: Boolean,

    val raw: AllOrderData
)

/* ---------- Accept / Reject ---------- */

sealed interface OrderAcceptRejectEvent {
    data class Accept(val allOrderData: AllOrderData) : OrderAcceptRejectEvent
    data class Reject(val allOrderData: AllOrderData) : OrderAcceptRejectEvent
}
