package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent

data class HandleKotInvoicePrintEvent(
    val isKotPrint: Boolean,
) : BaseEvent()
