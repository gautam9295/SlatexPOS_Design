package com.slatex.pos.presentation.features.dashboard.home.failed_print.dto

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slatex.pos.domain.order.models.AllOrderData

@Stable
data class FailedPrintUiState(
    val itemList: List<PrintListItemDto> = emptyList(),
    val showItemInfoDialog: Boolean = false,
    val allOrderDataForInfoDialog: AllOrderData? = null
)

@Immutable
data class FailedPrintAction(
    val onItemPrint: (id: Long) -> Unit,
    val onItemClear: (id: Long) -> Unit,
    val onItemInfo: (id: Long) -> Unit,
)
