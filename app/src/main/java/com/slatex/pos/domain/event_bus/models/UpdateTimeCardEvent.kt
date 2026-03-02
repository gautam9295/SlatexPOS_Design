package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent


data class UpdateTimeCardEvent(
    val isCheckInOut: Boolean,
    val sessionId : String,
    val empId : Int
) : BaseEvent()
