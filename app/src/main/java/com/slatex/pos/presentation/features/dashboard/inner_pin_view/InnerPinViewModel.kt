package com.slatex.pos.presentation.features.dashboard.inner_pin_view

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Util
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.auth.pin.PinEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class InnerPinViewModel @Inject constructor(
    private val authRepo: AuthRepo,
    private val myPrefs: MyPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(InnerPinUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<InnerPinEvent>()
    val events = _events.asSharedFlow()

    // ---------------- PIN INPUT ----------------

    fun onNumberClick(num: String) {
        if (_uiState.value.pin.length < 4) {
            _uiState.update { it.copy(pin = it.pin + num) }
        }
    }

    fun onDeleteClick() {
        val current = _uiState.value.pin
        if (current.isNotEmpty()) {
            _uiState.update { it.copy(pin = current.dropLast(1)) }
        }
    }

    fun onSubmit() {
        val pin = _uiState.value.pin
        if (pin.length < 4) return

        viewModelScope.launch {
            val employees = authRepo.getEmpListRoomData()
            val employee = employees.find { it.empPin == Util.md5(pin) }

            if (employee == null) {
                sendError("Invalid PIN")
                _uiState.update { it.copy(pin = "") }
                return@launch
            }

            _uiState.update {
                it.copy(
                    pin = "",
              )
            }
            sendEvent(InnerPinEvent.PinSuccess(employee))

        }
    }

    private fun sendEvent(event: InnerPinEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    private fun sendError(msg: String) {
        viewModelScope.launch {
            _events.emit(
                InnerPinEvent.ShowSnackbar(
                    SnackbarVisualsCustom(msg)
                )
            )
        }
    }
}
