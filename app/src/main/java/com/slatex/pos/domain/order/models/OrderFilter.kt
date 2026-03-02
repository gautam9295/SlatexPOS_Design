package com.slatex.pos.domain.order.models

data class OrderFilter(
    val searchText: String = "",
    val paymentStatus: Int? = null,
    val orderType: String = "-1",
)

data class OrderTypeCount(
    val orderType: String,
    val count: Int,
)


