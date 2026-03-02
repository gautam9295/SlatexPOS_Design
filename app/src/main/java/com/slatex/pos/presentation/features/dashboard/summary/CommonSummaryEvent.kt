package com.slatex.pos.presentation.features.dashboard.summary

import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

sealed class CommonSummaryEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : CommonSummaryEvent()
}