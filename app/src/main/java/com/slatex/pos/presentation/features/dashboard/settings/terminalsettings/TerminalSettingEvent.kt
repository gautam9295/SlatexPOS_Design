package com.slatex.pos.presentation.features.dashboard.settings.terminalsettings

import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
sealed class TerminalSettingEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : TerminalSettingEvent()

}