package com.slatex.pos.presentation.features.dashboard.settings.ordermodesettings


import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

sealed class OrderModeSettingEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : OrderModeSettingEvent()

}