package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.dto.customer_facing.PaxPaymentResponseModel
import com.slatex.pos.domain.event_bus.BaseEvent

data class PaxPaymentResponseEvent(
    val data : PaxPaymentResponseModel
) : BaseEvent()