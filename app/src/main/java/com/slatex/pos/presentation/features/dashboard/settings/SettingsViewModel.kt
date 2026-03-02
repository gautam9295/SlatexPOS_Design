package com.slatex.pos.presentation.features.dashboard.settings

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.data.tcp_udp.UdpManager
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val tcpManager: TcpManager,
//    private val udpManager: UdpManager,
) : ViewModel() {


    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState = _uiState.asStateFlow()

//    init {
//        viewModelScope.launch {
//            udpManager.stateFlow.collectLatest { udpState ->
//                _uiState.value = _uiState.value.copy(role = udpState.role.name)
//            }
//        }
//    }

    fun onTestClick() {
        val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
        tcpManager.sendMessage("This Test Message from ${terminalId}.")
    }
}

@Stable
data class SettingUiState(
    val role: String = "Host"
)
