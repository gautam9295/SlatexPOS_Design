package com.slatex.pos.domain.dto.response.summary

import androidx.compose.runtime.Stable

@Stable
sealed class SummaryItem {
    data class Header(val title: String) : SummaryItem()
    data class Item(val item: SummaryListItem) : SummaryItem()

    data class TableHeader(val columns: List<String>) : SummaryItem()
//    data class TableRow(val rowData: SummaryListItem) : SummaryItem()
    data class TableRow(val rowData: Map<String, Any>) : SummaryItem()

    // New data class for dynamic key-value display
    data class KeyValue(val key: String, val value: String) : SummaryItem()
    object Divider : SummaryItem()
}
