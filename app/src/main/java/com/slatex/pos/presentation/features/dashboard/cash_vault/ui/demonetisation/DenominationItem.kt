package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.demonetisation

data class DenominationItem(
    val value: Double,
    val quantity: Int = 0,
    val isSelected: Boolean = false
)
