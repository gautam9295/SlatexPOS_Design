package com.slatex.pos.domain.dto.customer_facing

import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory

data class ChangeCFScreenModel(
    val terminalId : Int,
    val screenType : Int,//0 = Welcome, 1 = Order, 2 = Payment, 3 = Logout
    val requestData : OrderTransactionHistory? = null
)
