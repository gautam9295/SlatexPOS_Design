package com.slatex.pos.presentation.features.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


abstract class BaseViewModel : ViewModel() {

    private val _events = MutableSharedFlow<BaseUiEvent>()
    val events = _events.asSharedFlow()

    protected fun sendEvent(event: BaseUiEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun showSnackBar(
        msg: String,
        snackBarType: SnackbarType = SnackbarType.ERROR
    ) {
        sendEvent(
            BaseUiEvent.ShowSnackBar(
                SnackbarVisualsCustom(
                    message = msg,
                    type = snackBarType
                )
            )
        )
    }
}

interface UiState
interface UiEvent

abstract class BaseViewModelNew<S : UiState, E : UiEvent> : ViewModel() {

    protected abstract val initialState: S

    private val _state = MutableStateFlow(initialState)
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<E>()
    val events = _events.asSharedFlow()

    protected fun setState(reducer: S.() -> S) {
        _state.update { it.reducer() }
    }

    protected fun sendEvent(event: E) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }
}

