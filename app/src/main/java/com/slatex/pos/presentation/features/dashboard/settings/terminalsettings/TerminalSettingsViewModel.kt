package com.slatex.pos.presentation.features.dashboard.settings.terminalsettings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.TerminalSettingsRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TerminalSettingsViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val terminalSettingsRepo: TerminalSettingsRepo,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TerminalSettingsUiState())
    val uiState: StateFlow<TerminalSettingsUiState> = _uiState

    private val _events = MutableSharedFlow<TerminalSettingEvent>()
    val events = _events.asSharedFlow()

    init {
        loadOrderTypes()
    }

    private fun loadOrderTypes() {
        val orderTypes = terminalSettingsRepo.getAllowedOrderTypes()
        _uiState.update {
            it.copy(
                orderTypes = orderTypes,
                isAutoLockEnabled = terminalSettingsRepo.isAutoLockEnabled(),
                selectedOrderTypeIndex = orderTypes.indexOf(terminalSettingsRepo.getDefaultOrderType())
                    .takeIf { it >= 0 } ?: 0
            )
        }
    }

    fun onOrderTypeSelected(
        index: Int,
        context: Context,
        typeOfNumber: Int,
        primaryId: Int,
        value: OrderType
    ) {
        _uiState.update { it.copy(selectedOrderTypeIndex = index) }
        // set default order value independent of api
        terminalSettingsRepo.setDefaultValueBasedOnSelection(value)
        updateTerminalSetting(context, typeOfNumber, myPrefs[MyPrefs.TERMINAL_ID, 0], value.type.toText())
    }

    fun onAutoLockChanged(enabled: Boolean) {
        _uiState.update { it.copy(isAutoLockEnabled = enabled) }
        terminalSettingsRepo.setAutoLockEnabled(enabled)

        EventBusCustom.post(
            tag = EventType.START_AUTO_LOCK_CHECK,
            event = CommonBoolEventModel(enabled)
        )
    }

    fun updateTerminalSetting(context: Context, typeOfNumber: Int, primaryId: Int, value: String) {
        viewModelScope.launch {
            if (isOnline(context)) {
                _uiState.update { it.copy(isLoading = true) }
                when (val result = terminalSettingsRepo.updateTerminalSetting(
                    RequestParameters.updateTerminalSettingsRequest(
                        typeOfNumber = typeOfNumber,
                        primaryId = primaryId,
                        value = value,
                    )
                )) {
                    is NetworkResponse.Success -> {
                        _uiState.update { it.copy(isLoading = false) }
                    }

                    is NetworkResponse.Error -> {
                        _uiState.update { it.copy(isLoading = false) }
                        sendError(result.error.message.toString())
                    }

                    else -> {}
                }
            } else {
                sendError("No Internet Connection")
            }

        }
    }


    private fun sendEvent(event: TerminalSettingEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun sendError(msg: String) {
        sendEvent(
            TerminalSettingEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

}


