package com.slatex.pos.presentation.component.tablayout.dto

import androidx.compose.ui.graphics.Color

data class TabItem(
    val key: Int,
    val label: String,
    val count: Int,
    val isSelected: Boolean,
    val badgeColor: Color,
    val bgColor: Color,
)