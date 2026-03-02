package com.slatex.pos.presentation.features.dashboard

import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
import com.slatex.pos.presentation.component.drawer.dto.DrawerItem
import com.slatex.pos.presentation.features.auth.pin.EmployeeDetailsToDisplay
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrderOpenedFrom

data class DashboardUiState(
    val pin: String = "",
    val isLoading: Boolean = false,
    val empDetails: EmployeeDetailsToDisplay? = null,
    val timeCardState: TimeCardState = TimeCardState.Init,
    val allOrderData: AllOrderData? = null,
    val newOrderOpenedFrom: NewOrderOpenedFrom = NewOrderOpenedFrom.START_NEW_ORDER,
    val showNewOrderDialog: Boolean = false,
    val showHomeDineInDialog: Boolean = false,
    val showTimeCardDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val userInfoTemp: UserInfoTemp = UserInfoTemp(),
    val sidebarTop: List<DrawerItem> = emptyList(),
    val sidebarBottom: List<DrawerItem> = emptyList(),
    val showCashVaultAlertDialog: Boolean = false,
    val showCheckInOutAlertDialog: Boolean = false,
    val showBreakInOutAlertDialog: Boolean = false,
)


sealed class OrderValidationAction {

    data object NewOrder : OrderValidationAction()

    data class ExistingOrder(
        val allOrderData: AllOrderData
    ) : OrderValidationAction()

    data class BookedTable(
        val canvasItem: CanvasItem,
        val allOrderData: AllOrderData
    ) : OrderValidationAction()

    data class UnbookedTable(
        val canvasItem: CanvasItem
    ) : OrderValidationAction()
}
