package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent


data class TableCanvasUpdateEvent(
    val sessionId : String,
    val tableId : Int
) : BaseEvent()
