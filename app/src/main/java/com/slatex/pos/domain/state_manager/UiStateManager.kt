package com.slatex.pos.domain.state_manager

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

class UiStateManager<T>(initialState: UiState<T> = UiState.Idle) : StateUpdater<T> {
    // Backing state – a Compose observable mutable state
    private val _state: MutableState<UiState<T>> = mutableStateOf(initialState)
    val state: State<UiState<T>> get() = _state

    // Operator function: allows you to update state like a function call.
    override operator fun invoke(newState: UiState<T>) {
        _state.value = newState
    }
}