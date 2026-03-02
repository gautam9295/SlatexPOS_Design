package com.slatex.pos.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface DashBoardScreenRoutes : NavKey {

    @Serializable
    data object Home : DashBoardScreenRoutes


    @Serializable
    data object OrderHistory : DashBoardScreenRoutes

    @Serializable
    data object FailedPrint : DashBoardScreenRoutes

    @Serializable
    data object TimeCard : DashBoardScreenRoutes

    @Serializable
    data object CashVault : DashBoardScreenRoutes


    @Serializable
    data object NoSale : DashBoardScreenRoutes


    @Serializable
    data object Summary : DashBoardScreenRoutes

    @Serializable
    data class CommonSummary(val isFromBranch:Boolean) : DashBoardScreenRoutes


    @Serializable
    data object Settings : DashBoardScreenRoutes

    @Serializable
    data object TerminalSetting : DashBoardScreenRoutes

    @Serializable
    data object OrderModeSetting : DashBoardScreenRoutes


    @Serializable
    data object FloorManagementSetting : DashBoardScreenRoutes


    @Serializable
    data object PrinterSetting : DashBoardScreenRoutes


    @Serializable
    data object GiftCard : DashBoardScreenRoutes



    // NEW ROUTES
    @Serializable
    data object OnlineOrderSync : DashBoardScreenRoutes

    @Serializable
    data object Sync : DashBoardScreenRoutes
}

fun DashBoardScreenRoutes.isSelectable(): Boolean =
    when (this) {
        DashBoardScreenRoutes.NoSale,
        DashBoardScreenRoutes.OnlineOrderSync,
        DashBoardScreenRoutes.Sync -> false
        else -> true
    }
