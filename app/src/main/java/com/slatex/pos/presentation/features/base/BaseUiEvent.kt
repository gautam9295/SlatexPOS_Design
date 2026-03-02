package com.slatex.pos.presentation.features.base

import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

sealed class BaseUiEvent {
    data class ShowSnackBar(
        val snackBarData: SnackbarVisualsCustom
    ) : BaseUiEvent()
}
