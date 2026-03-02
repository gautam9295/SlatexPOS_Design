package com.slatex.pos.presentation.features.dashboard.cash_vault.dto

import androidx.compose.runtime.Immutable

@Immutable
enum class CashOptions(val id: Int, val displayName: String) {
    START_SESSION(0, "Start Session"),
    CASH_IN(1, "Cash In"),
    CASH_OUT(2, "Cash Out"),
    CASH_DROP(3, "Cash Drop"),
    END_SESSION(4, "End Session")
}