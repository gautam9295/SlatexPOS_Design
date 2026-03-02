package com.slatex.pos.presentation.component.drawer.dto

import androidx.compose.runtime.Immutable
import com.slatex.pos.navigation.DashBoardScreenRoutes
@Immutable
data class DrawerItem(
    val key: DashBoardScreenRoutes,
    val icon: Int,
    val title: String
)
@Immutable
data class DrawerUser(
    val name: String,
    val role: String,
    val icon: Int,
    val logoutIcon: Int
)
