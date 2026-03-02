package com.slatex.pos.presentation.features.auth.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.usb.USBHelper
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.data.services.common.ServiceManager
import com.slatex.pos.data.tcp_udp.TcpManagerImpl
import com.slatex.pos.data.tcp_udp.UdpManagerImpl
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val authRepo: AuthRepo,
    private val orderCommonRepo: OrderCommonRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events = _events.asSharedFlow()


    fun loadSavedCredentials() {
        val savedEmail = myPrefs[MyPrefs.T_USER_NAME, ""]
        val savedPassword = myPrefs[MyPrefs.T_USER_PASSWORD, ""]
        val rememberMe = myPrefs[MyPrefs.T_USER_REMEMBER_ME, false]
        if (rememberMe) {
            _uiState.update {
                it.copy(
                    username = savedEmail,
                    password = savedPassword,
                    rememberMe = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    username = "",
                    password = "",
                    rememberMe = false
                )
            }
        }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onRememberMeChange(value: Boolean) {
        _uiState.update { it.copy(rememberMe = value) }
    }

    fun sendError(msg: String) {
        sendEvent(
            LoginEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    fun login(context: Context) {
        val state = uiState.value

        // Validation
        when {
            !isOnline(context) -> {
                sendError("No Internet Connection")
                return
            }

            state.username.isBlank() -> {
                sendError("Please enter username")
                return
            }

            state.password.isBlank() -> {
                sendError("Please enter password")
                return
            }
        }


        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            when (val response = authRepo.login(
                RequestParameters.loginRequest(state.username, state.password).toMap()
            )) {
                is NetworkResponse.Success -> {
                    handleSuccess(
                        context,
                        response,
                        state.rememberMe,
                        state.username,
                        state.password
                    )
                }

                is NetworkResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendError(response.error.message.orEmpty())
                }

            }
        }
    }

    private fun sendEvent(event: LoginEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    private fun handleSuccess(
        context: Context,
        response: NetworkResponse.Success<AppResponse<LoginResponse>>,
        rememberMe: Boolean,
        email: String,
        password: String
    ) {
        if (response.data.status == 1 && response.data.result != null) {
            response.data.result.let {
                saveCredentials(rememberMe, email, password)
                saveLoginDetails(it)
                syncTerminal(context)

            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
            sendEvent(
                LoginEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = response.data.message,
                        type = SnackbarType.ERROR
                    )
                )
            )
        }
    }

    private fun saveCredentials(rememberMe: Boolean, email: String, password: String) {
        if (rememberMe) {
            myPrefs[MyPrefs.T_USER_REMEMBER_ME] = true
            myPrefs[MyPrefs.T_USER_NAME] = email
            myPrefs[MyPrefs.T_USER_PASSWORD] = password
        } else {
            myPrefs[MyPrefs.T_USER_REMEMBER_ME] = false
            myPrefs[MyPrefs.T_USER_NAME] = ""
            myPrefs[MyPrefs.T_USER_PASSWORD] = ""
        }

    }

    private fun saveLoginDetails(loginResponse: LoginResponse) {
        myPrefs[MyPrefs.TERMINAL_ID] = loginResponse.terminalId
        myPrefs[MyPrefs.BRANCH_TERMINAL_ID] = loginResponse.branchTerminalId
        myPrefs[MyPrefs.BRANCH_ID] = loginResponse.branchId
        myPrefs[MyPrefs.USER_TOKEN] = loginResponse.authAccessToken

    }

    fun syncTerminal(context: Context) {
        // Helper function to show error snackbar and exit
        if (!isOnline(context)) {


            sendError("No Internet Connection")
            return
        }

        viewModelScope.launch {
            val request = RequestParameters.commonRequest()
            when (val response = authRepo.syncTerminal(request.toMap())) {
                is NetworkResponse.Success -> {

                    if (response.data.status == 1 && response.data.result != null) {
                        response.data.result.let {
                            authRepo.handleSyncApiSuccess(it)
                            fetchOrdersPaging(context)
                            // ✅ After fetching all pages
                            cashDrawerApi(context)
                            orderCommonRepo.setOldOrderCanvasBook()
                            USBHelper.initAllUsbDevices()
                            val branchId = it.branchDetail?.branchId ?: 0
                            val terminalId = it.terminalDetails?.terminalId ?: 0
                            val joinedId = Util.generateTerminalNumber(branchId, terminalId)
                            val envCode = FlavorManager.getValueToAddForPort()
                            TcpManagerImpl.PORT = 50000 + joinedId + envCode
                            UdpManagerImpl.PORT = 40000 + joinedId + envCode
                            ServiceManager.startAll(context)
                            _uiState.update { it.copy(isLoading = false) }
                            sendEvent(LoginEvent.NavigatePin)
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                        sendError(response.data.message.orEmpty())
                    }

                }

                is NetworkResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendError(response.error.message.orEmpty())
                }

            }
        }

    }

    private suspend fun fetchOrdersPaging(context: Context) {
        if (!isOnline(context)) {
            sendError("No Internet Connection")
            return
        }

        try {
            var page = 0
            var hasMore = true

            while (hasMore) {
                // 🚀 Call API for current page
                val request = RequestParameters.getOrderListRequest(page)
                when (val result = orderCommonRepo.getOrderList(request)) {
                    is NetworkResponse.Success -> {
                        if (result.data.status == 1) {
                            val orders = result.data.result

                            if (!orders.isNullOrEmpty()) {
                                // ✅ Save to Room immediately
                                orderCommonRepo.saveAllOrderDataList(orders)

                                // Prepare for next page
                                page++
                            } else {
                                hasMore = false // No more data
                            }
                        } else {
                            hasMore = false
//                                sendError(result.data.message)
                        }
                    }

                    is NetworkResponse.Error -> {
                        hasMore = false
                    }
                }
            }

        } catch (e: Exception) {
            Logger.e("getOrderList :: Error: ${e.message}")
        }

    }

    suspend fun cashDrawerApi(context: Context) {
        if (!isOnline(context)) {
            sendError("No Internet Connection")
            return
        }

        val request = RequestParameters.getCashDrawerDetails(
            branchCashDrawerId = myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID, 0].toText(),
            cashDrawerSessionId = myPrefs[MyPrefs.SESSION_ID, ""]
        )
        when (val response = authRepo.getCashDrawerDetails(request.toMap())) {
            is NetworkResponse.Success -> {

                if (response.data.status == 1 && response.data.result != null) {
                    response.data.result.let {
                        if (it.cashdrawerStatus != "0") {
                            authRepo.saveCashDrawerData(it)
                        }
                    }
                } else {
                    Logger.e("cashDrawerApi :: Success: ${response.data.message}")
                }

            }

            is NetworkResponse.Error -> {
                _uiState.update { it.copy(isLoading = false) }
                sendError(response.error.message.orEmpty())
                Logger.e("cashDrawerApi :: Error: ${response.error.message}")
            }

        }
    }
}


