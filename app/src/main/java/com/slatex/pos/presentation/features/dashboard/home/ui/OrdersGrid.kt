package com.slatex.pos.presentation.features.dashboard.home.ui

import androidx.compose.runtime.Composable
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.layout.EqualHeightLazyGrid
import com.slatex.pos.presentation.features.dashboard.home.OrderAcceptRejectEvent
import com.slatex.pos.presentation.features.dashboard.home.OrderUiModel
import com.slatex.pos.theme.AppDimens

@Composable
fun OrdersGrid(
    orders: List<OrderUiModel>, onItemClick: (AllOrderData) -> Unit,
    onOrderAcceptRejectEvent: (OrderAcceptRejectEvent) -> Unit
) {
    EqualHeightLazyGrid(
        items = orders,
        columns = 4,
        horizontalSpacing = AppDimens.padding10,
        verticalSpacing = AppDimens.padding10,
        key = { it.sessionId }
    ) { order, modifier ->
        OrderCard(
            ui = order,
            modifier = modifier,
            onItemClick = onItemClick,
            onOrderAcceptRejectEvent = onOrderAcceptRejectEvent
        )
    }
}