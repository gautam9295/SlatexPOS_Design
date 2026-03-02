package com.slatex.pos.presentation.features.order.dialogs.weight_dialog


import androidx.compose.runtime.Stable

@Stable
data class WeightDialogUiState(
    val weightValue: String = "0.00",
    val showPopup: Boolean = false,
    val itemPrice: Double = 0.0,
    val totalPrice: Double = 0.0,
    val unit: String = ""   // KG / LB
) {
    val isSubmitEnabled: Boolean
        get() = weightValue.isNotEmpty() && weightValue.toDoubleOrNull()?.let { it > 0 } == true
}