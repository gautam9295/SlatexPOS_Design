package com.slatex.pos.domain.dto.customer_facing


data class SendOrderDetailsModel(
    val terminalId : Int,
    val data : OrderPresentationDisplayDetailsModel
)
