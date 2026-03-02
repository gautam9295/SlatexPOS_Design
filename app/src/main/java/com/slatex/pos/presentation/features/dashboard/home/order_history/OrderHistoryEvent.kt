package com.slatex.pos.presentation.features.dashboard.home.order_history

import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

sealed class OrderHistoryEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : OrderHistoryEvent()
}
