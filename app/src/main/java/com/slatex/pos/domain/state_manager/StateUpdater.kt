package com.slatex.pos.domain.state_manager

interface StateUpdater<T> {
    operator fun invoke(newState: UiState<T>)
}
