package com.slatex.pos.presentation.features.dashboard.summary

import com.slatex.pos.core.utils.DateUtil.getShortCurrentDate
import com.slatex.pos.domain.dto.response.summary.SummaryGroup
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import java.time.LocalDate

data class CommonSummaryUiState(
    val isLoading: Boolean = false,

    val selectedDate: String = getShortCurrentDate(),
    val selectedTabIndex: Int = 0,

    // Existing tabs data (unchanged)
    val groups: List<SummaryGroup> = emptyList(),


    // for Order Type Summary
    val orderTypeSummaryEntries: List<List<SummaryItem.KeyValue>> = emptyList(),

    // for CashVault Summary
    val cashVaultEntries: List<List<SummaryItem.KeyValue>> = emptyList(),
    // 👇 NEW
    val showPrintDialog: Boolean = false,
    val selectedPrintTabs: Set<String> = emptySet()
)
