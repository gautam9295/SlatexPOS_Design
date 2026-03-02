package com.slatex.pos.presentation.features.dashboard

import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrderOpenedFrom


sealed class DashboardEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : DashboardEvent()
    data class StartOrder(val openedFrom: NewOrderOpenedFrom, val allOrderData: AllOrderData? = null) : DashboardEvent()
    data object Logout : DashboardEvent()
    data class NavigateMenu(val allOrderData: AllOrderData) : DashboardEvent()
    data class OpenBottomSheet(val wantToOpen: Boolean) : DashboardEvent()
}