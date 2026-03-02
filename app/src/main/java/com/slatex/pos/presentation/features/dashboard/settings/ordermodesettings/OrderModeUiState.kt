package com.slatex.pos.presentation.features.dashboard.settings.ordermodesettings

import com.slatex.pos.domain.dto.response.sync.OrderMode

data class OrderModeUiState(
    val orderModes: List<OrderMode> = emptyList(),
    val selectedOrderMode: OrderMode? = null,

    // UI fields
    val name: String = "",
    val description: String = "",
    val isActive: Boolean = true,

    // New flags
    val isAddNewClicked: Boolean = false,
    val isLoading: Boolean = false
)
