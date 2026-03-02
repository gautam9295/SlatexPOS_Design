package com.slatex.pos.domain.dto.response.summary


data class SummaryGroup(
    val title: String,
    val items: List<SummaryItem.KeyValue>
)