package com.slatex.pos.presentation.features.dashboard.home.failed_print.dialog

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.order.models.cart.SectionRow

@Stable
data class FailedPrintDialogState(
    val items : List<SectionRow> = emptyList()
)
