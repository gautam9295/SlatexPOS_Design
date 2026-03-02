package com.slatex.pos.presentation.features.dashboard.settings.ordermodesettings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.OrderSettingsRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderModeViewModel @Inject constructor(
    private val orderSettingsRepo: OrderSettingsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderModeUiState())
    val uiState: StateFlow<OrderModeUiState> = _uiState

    private val _events = MutableSharedFlow<OrderModeSettingEvent>()
    val events = _events.asSharedFlow()

    init {
        loadOrderModeList()
    }

    fun loadOrderModeList() {
        viewModelScope.launch {
            orderSettingsRepo.getAllOrderModeFlowList().collectLatest { list ->
                val selected = list.lastOrNull()

                _uiState.update {
                    it.copy(
                        orderModes = list.reversed(),
                        selectedOrderMode = selected,
                        name = selected?.orderModeTitle.orEmpty(),
                        description = selected?.description.orEmpty(),
                        isActive = selected?.isActive == "1",
                        isAddNewClicked = false
                    )
                }
            }
        }
    }

    fun onOrderModeSelected(orderMode: OrderMode) {
        _uiState.update {
            it.copy(
                selectedOrderMode = orderMode,
                name = orderMode.orderModeTitle.orEmpty(),
                description = orderMode.description.orEmpty(),
                isActive = orderMode.isActive == "1",
                isAddNewClicked = false
            )
        }
    }

    // ---------------- UI EVENTS ----------------

    fun onClearClicked() {
        _uiState.update {
            it.copy(
                selectedOrderMode = null,
                name = "",
                description = "",
                isActive = true,
                isAddNewClicked = false
            )
        }
    }

    fun onAddNewClicked() {
        _uiState.update {
            it.copy(
                selectedOrderMode = null,
                name = "",
                description = "",
                isActive = true,
                isAddNewClicked = true
            )
        }
    }

    fun onSaveClicked(context: Context) {
        val state = _uiState.value
        // will enable it further when required
//        if(!isOnline(context)) {
//            sendError("No Internet Connection")
//            return
//        }
        if (state.name.isBlank()) {
            sendEvent(
                OrderModeSettingEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = "Please Enter Name"
                    )
                )
            )
            return
        }
        if (state.description.isBlank()) {
            sendEvent(
                OrderModeSettingEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = "Please Enter Description"
                    )
                )
            )
            return
        }
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val modeId = if (state.isAddNewClicked) 0 else state.selectedOrderMode?.mOrderModeId ?: 0
            when (val response = orderSettingsRepo.updateOrderMode(RequestParameters.updateOrderModeRequest(modeId, state.name, state.description, if (state.isActive) "1" else "0").toMap())) {
                is NetworkResponse.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    if (state.isAddNewClicked) {
                        val orderMode = OrderMode(
                            mOrderModeId = response.data.result?.mOrderModeId?.toInt() ?: 0,
                            restaurantId = orderSettingsRepo.getRestaurantId(),
                            isActive = if (state.isActive) "1" else "0",
                            orderModeTitle = state.name,
                            description = state.description
                        )
                        orderSettingsRepo.insertOrderMode(orderMode)
                    } else {
                        orderSettingsRepo.updateOrderModeLocal(
                            state.name,
                            state.description,
                            modeId,
                            if (state.isActive) "1" else "0"
                        )
                    }
                    sendSuccess(response.data.message)
                }

                is NetworkResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendError(response.error.message.orEmpty())
                }

            }
        }

        _uiState.update {
            it.copy(isAddNewClicked = false)
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onStatusChanged(isActive: Boolean) {
        _uiState.update { it.copy(isActive = isActive) }
    }

    private fun sendEvent(event: OrderModeSettingEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun sendError(msg: String) {
        sendEvent(
            OrderModeSettingEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    fun sendSuccess(msg: String) {
        sendEvent(
            OrderModeSettingEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg, type = SnackbarType.SUCCESS)
            )
        )
    }
}
