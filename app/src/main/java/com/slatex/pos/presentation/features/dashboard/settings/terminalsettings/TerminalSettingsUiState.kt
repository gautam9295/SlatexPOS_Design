package com.slatex.pos.presentation.features.dashboard.settings.terminalsettings

import com.slatex.pos.domain.order.enums.OrderType


data class TerminalSettingsUiState(
    val orderTypes: List<OrderType> = emptyList(),
    val selectedOrderTypeIndex: Int = 0,
    val isLoading: Boolean = false,
    val isAutoLockEnabled: Boolean = false
)
