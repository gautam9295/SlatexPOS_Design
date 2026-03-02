package com.slatex.pos.presentation.features.dashboard.home.failed_print.dto

data class PrintListItemDto(
    val id : Long,
    val printerName : String,
    val type : String,
    val ticket : String,
    val invoice : String,
    val date : String
)
