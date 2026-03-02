package com.slatex.pos.presentation.features.auth.pin

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.getCurrentTimeZONEDateTime
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestampDB
import com.slatex.pos.core.utils.Util
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.data.services.common.ServiceManager
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.customer_facing.ChangeCFScreenModel
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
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
class PinViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val tcpManager: TcpManager,
    private val authRepo: AuthRepo
) : ViewModel() {

    // original UI state (pin + loading)
    private val _uiState = MutableStateFlow(PinUiState())
    val uiState = _uiState.asStateFlow()

    // one-time events (snackbar/navigation)
    private val _events = MutableSharedFlow<PinEvent>()
    val events = _events.asSharedFlow()

    fun updateIsForTimeCard(value: Boolean) {
        _uiState.update {
            it.copy(
                isForTimeCard = value,
                timeCardState = TimeCardState.Init
            )
        }
    }

    fun updateTimeCardState() {
        _uiState.update {
            it.copy(
                timeCardState = TimeCardState.Init
            )
        }
    }

    // ------------------------ PIN INPUT LOGIC (unchanged, just preserved) ------------------------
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

        if (pin.length < 4) {
            sendEvent(
                PinEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = "Enter valid 4-digit PIN"
                    )
                )
            )
            return
        }
        viewModelScope.launch {

            val result = authRepo.getEmpListRoomData()

            val employee = result.find { it.empPin == Util.md5(pin) }

            if (employee == null || employee.empName == null) {
                sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee not found")))
                _uiState.update { it.copy(pin = "") }
                return@launch
            }
            myPrefs[MyPrefs.C_EMPLOYEE_NAME] = employee.empName
            myPrefs[MyPrefs.C_EMPLOYEE_ID] = employee.employeeId
            myPrefs[MyPrefs.C_EMPLOYEE_CODE] = employee.employeeCode


            if (_uiState.value.isForTimeCard) {
                updateTimeCardStateBasedOnDb(employee)
            } else {
                sendEvent(PinEvent.NavigateHome)
            }
        }
    }

    private fun sendEvent(event: PinEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    // ------------------------ TIME CARD STATE MACHINE ------------------------


    fun checkIn() {
        viewModelScope.launch {
            _uiState.value.empDetails?.empList?.let { emp ->

                val (clockIn, breakIn) = authRepo.getEmployeeClockBreakStatus(emp.employeeId)
                if (clockIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee already checked in")))
                    return@launch
                }

                val checkInCheckOut = CheckInCheckOut(
                    employeeId = emp.employeeId,
                    clockInOutSessionId = getCurrentTimestampDB(),
                    isEmployeeClockin = 1,
                    clockInTime = getCurrentTimeZONEDateTime(),
                    clockOutTime = "0",
                    clockInTerminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                    clockOutTerminalId = 0,
                    clockInOutDuration = 0,
                    clockInApprovedByEmployeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                    clockOutApprovedByEmployeeId = 0,
                )
                authRepo.insertCheckIn(checkInCheckOut)
                authRepo.offlineStore(checkInCheckOut, emptyList())

                _uiState.update {
                    it.copy(
                        pin = "",
                        empDetails = EmployeeDetailsToDisplay(
                            emp,
                            DateUtil.formatToTimeOnly(checkInCheckOut.clockInTime ?: "")
                        ),
                        timeCardState = TimeCardState.CheckInSuccess
                    )
                }
            }
        }
    }

    fun checkOut() {
        viewModelScope.launch {
            _uiState.value.empDetails?.empList?.let { emp ->
                val (clockIn, breakIn) = authRepo.getEmployeeClockBreakStatus(emp.employeeId)
                if (!clockIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be clocked In")))
                    return@launch
                }
                authRepo.getClockedInByEmpId(emp.employeeId)?.let { oldRecord ->

                    val updatedRecord = oldRecord.copy(
                        clockOutTime = getCurrentTimeZONEDateTime(),
                        clockOutTerminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                        clockOutApprovedByEmployeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                        isEmployeeClockin = 0,
                        employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
                    )
                    authRepo.checkOutEmployee(updatedRecord)
                    val empBreakInOutList = authRepo.getBreakInOutByEmpId(
                        emp.employeeId,
                        updatedRecord.clockInOutSessionId
                    )

                    authRepo.offlineStore(updatedRecord, empBreakInOutList)
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(
                                emp,
                                DateUtil.formatToTimeOnly(updatedRecord.clockOutTime ?: "")
                            ),
                            timeCardState = TimeCardState.CheckOutSuccess
                        )
                    }
                }

            }
        }
    }


    fun startBreak() {
        viewModelScope.launch {
            _uiState.value?.empDetails?.empList?.let { emp ->

                val (clockIn, breakIn) = authRepo.getEmployeeClockBreakStatus(emp.employeeId)
                if (!clockIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be checked in")))
                    return@launch
                }

                if (breakIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee already on break")))
                    return@launch
                }

                authRepo.getClockedInByEmpId(emp.employeeId)?.let { checkInCheckOut ->
                    val empBreakInOutList = authRepo.getBreakInOutByEmpId(
                        emp.employeeId,
                        checkInCheckOut.clockInOutSessionId
                    )

                    val breakInOut = BreakInBreakOut(
                        employeeId = emp.employeeId,
                        clockInOutSessionId = checkInCheckOut.clockInOutSessionId,
                        breakInOutSessionId = getCurrentTimestampDB(),
                        isEmployeeBreakIn = 1,
                        breakStartTime = getCurrentTimeZONEDateTime(),
                        breakEndTime = "0",
                        breakStartTerminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                        breakEndTerminalId = 0,
                        breakDuration = 0,
                        breakStartApprovedByEmployeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                        breakEndApprovedByEmployeeId = 0
                    )
                    authRepo.insertBreakIn(breakInOut)
                    val listToPass = empBreakInOutList + breakInOut
                    authRepo.offlineStore(checkInCheckOut, listToPass)

                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(
                                emp,
                                DateUtil.formatToTimeOnly(breakInOut.breakStartTime ?: "")
                            ),
                            timeCardState = TimeCardState.BreakStartSuccess
                        )
                    }
                }
            }
        }
    }

    fun stopBreak() {

        viewModelScope.launch {
            _uiState.value?.empDetails?.empList?.let { emp ->

                val (clockIn, breakIn) = authRepo.getEmployeeClockBreakStatus(emp.employeeId)
                if (!clockIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be checked in")))
                    return@launch
                }

                if (!breakIn) {
                    sendEvent(PinEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be break in")))
                    return@launch
                }

                authRepo.getClockedInByEmpId(emp.employeeId)?.let { oldRecord ->

                    authRepo.getBreakInEmp(oldRecord.employeeId, oldRecord.clockInOutSessionId)
                        ?.let { breakInOldRecord ->
                            val updatedBreakInOutRecord = breakInOldRecord.copy(
                                breakEndTime = getCurrentTimeZONEDateTime(),
                                breakEndTerminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                                breakEndApprovedByEmployeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                                isEmployeeBreakIn = 0,
                                employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
                            )
                            authRepo.breakOutEmployee(updatedBreakInOutRecord)
                            val empBreakInOutList = authRepo.getBreakInOutByEmpId(
                                emp.employeeId,
                                oldRecord.clockInOutSessionId
                            )
                            authRepo.offlineStore(oldRecord, empBreakInOutList)
                            _uiState.update {
                                it.copy(
                                    pin = "",
                                    empDetails = EmployeeDetailsToDisplay(
                                        emp,
                                        DateUtil.formatToTimeOnly(
                                            updatedBreakInOutRecord.breakEndTime ?: ""
                                        )
                                    ),
                                    timeCardState = TimeCardState.BreakEndSuccess
                                )
                            }
                        }
                }
            }
        }

    }


    fun updateTimeCardStateBasedOnDb(employee: EmpList) {
        viewModelScope.launch {
            val (isClockIn, isBreakIn) = authRepo.getEmployeeClockBreakStatus(employee.employeeId)
            if (isClockIn) {
                if (isBreakIn) {
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.BreakEndOptions
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.BreakOptions
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        pin = "",
                        empDetails = EmployeeDetailsToDisplay(employee, ""),
                        timeCardState = TimeCardState.CheckInOptions
                    )
                }
            }
            sendEvent(PinEvent.OpenBottomSheet(true))
        }
    }


    fun checkAnyEventIsPendingToProcess(context: Context) {
        viewModelScope.launch {
            val isAllOrderSynced = authRepo.checkAnyEventIsPendingToProcess()
            if (isAllOrderSynced) {
                if (isOnline(context)) {
                    _uiState.update { it.copy(isLoading = true) }
                    when (val result = authRepo.logout(RequestParameters.commonRequest())) {
                        is NetworkResponse.Success -> {
                            val modelToPass =
                                ChangeCFScreenModel(myPrefs[MyPrefs.TERMINAL_ID, 0], 3)
                            val eventString = Gson().toJson(modelToPass)
                            tcpManager.sendEvent(
                                eventString,
                                MessageType.CHANGE_CUSTOMER_FACING_SCREEN
                            )
                            authRepo.logoutClearPrefs()
                            authRepo.clearRoomDb()
                            ServiceManager.stopAll(context)
                            _uiState.update { it.copy(isLoading = false) }
                            sendEvent(PinEvent.Logout)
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
            } else {
                sendError("Some events are pending to process.\nPlease try after some time.")
            }
        }
    }

    fun sendError(msg: String) {
        sendEvent(
            PinEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
    }

}



