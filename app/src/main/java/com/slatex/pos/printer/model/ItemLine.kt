package com.slatex.pos.printer.model

data class ItemLine(
    val name: String,
    val qty: String,
    val price: String = "",
    val amount: String = "",
)

