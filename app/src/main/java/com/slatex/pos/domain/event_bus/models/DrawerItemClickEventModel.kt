package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.event_bus.BaseEvent
import com.slatex.pos.navigation.DashBoardScreenRoutes

data class DrawerItemClickEventModel(
    val route : DashBoardScreenRoutes
) : BaseEvent()