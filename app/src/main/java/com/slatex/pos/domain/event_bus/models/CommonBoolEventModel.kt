package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent

data class CommonBoolEventModel(val isTrue: Boolean) : BaseEvent()