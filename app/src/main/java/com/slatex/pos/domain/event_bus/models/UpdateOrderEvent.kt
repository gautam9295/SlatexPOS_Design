package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent
import com.slatex.pos.domain.order.models.AllOrderData


data class UpdateOrderEvent(
    val sessionId : String,
    val terminalId : String,
    val allOrderData: AllOrderData
) : BaseEvent()
