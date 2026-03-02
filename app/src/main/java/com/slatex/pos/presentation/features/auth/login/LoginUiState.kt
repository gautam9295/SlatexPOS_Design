package com.slatex.pos.presentation.features.auth.login

import androidx.compose.runtime.Stable
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

// LoginUiState.kt
@Stable
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false
)

sealed class LoginEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : LoginEvent()
    data object NavigatePin : LoginEvent()
}
