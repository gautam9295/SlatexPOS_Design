package com.slatex.pos.presentation.features.dashboard.time_card

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil.getCurrentTimeZONEDateTime
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestampDB
import com.slatex.pos.core.utils.DateUtil.getElapsedTime
import com.slatex.pos.core.utils.DateUtil.toFormattedDate
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.data.repositories.TimeCardRepo
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase.BreakInUseCase
import com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase.BreakOutUseCase
import com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase.ClockInUseCase
import com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase.ClockOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class TimeCardViewModel @Inject constructor(
    private val authRepo: AuthRepo,
    private val timeCardRepo: TimeCardRepo,
    private val myPrefs: MyPrefs,
    private val breakInUseCase: BreakInUseCase,
    private val breakOutUseCase: BreakOutUseCase,
    private val clockInUseCase: ClockInUseCase,
    private val clockOutUseCase: ClockOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimeCardUiState())
    val uiState = _uiState.asStateFlow()

    private val invoicePrinters =
        MutableStateFlow<List<PrinterDetail>>(emptyList())

    private val branchDetail =
        MutableStateFlow<BranchDetail?>(null)

    private var currentEmployeeId: Int = 0
    private var checkInFlowJob: Job? = null
    private var breakInFlowJob: Job? = null

    init {
        viewModelScope.launch {
            timeCardRepo.invoicePrinters.collectLatest {
                invoicePrinters.value = it
            }
        }

        viewModelScope.launch {
            timeCardRepo.branchDetail.collectLatest {
                branchDetail.value = it
            }
        }
        
        _uiState.update {
            it.copy(
                terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0].toString(),
            )
        }
        
        // Initialize with current employee ID from preferences
        val initialEmployeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        if (initialEmployeeId > 0) {
            startCheckInFlow(initialEmployeeId)
        }
    }
    
    private fun startCheckInFlow(employeeId: Int) {
        // Cancel existing flows
        checkInFlowJob?.cancel()
        breakInFlowJob?.cancel()
        
        currentEmployeeId = employeeId
        
        // Start collecting checkIn flow
        checkInFlowJob = viewModelScope.launch {
            timeCardRepo.getCheckInCheckOutFlow(employeeId).collectLatest { checkInCheckOut ->
                val totalHrs = if (!checkInCheckOut?.clockInTime.isNullOrEmpty()) {
                    getElapsedTime(checkInCheckOut.clockInTime ?: "")
                } else {
                    "00:00:00"
                }
                
                _uiState.update {
                    it.copy(
                        isClockIn = checkInCheckOut != null,
                        totalHrs = totalHrs,
                        checkInCheckOut = checkInCheckOut
                    )
                }
                
                // Start collecting breakIn flow when checkIn is available
                if (checkInCheckOut != null && !checkInCheckOut.clockInOutSessionId.isNullOrEmpty()) {
                    startBreakInFlow(employeeId, checkInCheckOut.clockInOutSessionId)
                } else {
                    // Clear breakIn list when no check-in
                    breakInFlowJob?.cancel()
                    _uiState.update {
                        it.copy(
                            breakInBreakOutList = emptyList(),
                            isBreakIn = false
                        )
                    }
                }
            }
        }
    }
    
    private fun startBreakInFlow(employeeId: Int, sessionId: String) {
        breakInFlowJob?.cancel()
        
        breakInFlowJob = viewModelScope.launch {
            timeCardRepo.getBreakInBreakOutFlow(employeeId, sessionId).collectLatest { list ->
                _uiState.update {
                    it.copy(
                        breakInBreakOutList = list,
                        isBreakIn = if (list.isEmpty()) false else list.last().isEmployeeBreakIn == 1
                    )
                }
            }
        }
    }

    fun onPinSuccess(emp: EmpList) {
        _uiState.update {
            it.copy(
                isPinViewVisible = false,
                empDetails = emp
            )
        }
        // Switch to new employee's flow
        startCheckInFlow(emp.employeeId)
    }


    fun clockIn() = viewModelScope.launch {
        val emp = _uiState.value.empDetails ?: return@launch
        val (checkIn, isBreakIn) = clockInUseCase(emp)

        _uiState.update {
            it.copy(
                isClockIn = true,
                checkInCheckOut = checkIn,
                isBreakIn = isBreakIn
            )
        }
    }

    fun clockOut() = viewModelScope.launch {
        val state = _uiState.value
        val emp = state.empDetails ?: return@launch
        val checkIn = state.checkInCheckOut ?: return@launch

        clockOutUseCase(
            emp = emp,
            old = checkIn
        )

        _uiState.update {
            it.copy(
                isClockIn = false,
                isBreakIn = false,
                totalHrs = "00:00:00",
                checkInCheckOut = null,
                breakInBreakOutList = emptyList()
            )
        }
    }

    fun breakIn() = viewModelScope.launch {
        val state = _uiState.value
        val emp = state.empDetails ?: return@launch
        val checkIn = state.checkInCheckOut ?: return@launch

        val updatedBreaks = breakInUseCase(
            emp = emp,
            checkIn = checkIn
        )

        _uiState.update {
            it.copy(
                breakInBreakOutList = updatedBreaks,
                isBreakIn = true
            )
        }
    }

    fun breakOut() = viewModelScope.launch {
        val state = _uiState.value
        val emp = state.empDetails ?: return@launch
        val checkIn = state.checkInCheckOut ?: return@launch

        val activeBreak = state.breakInBreakOutList
            .firstOrNull { it.isEmployeeBreakIn == 1 }
            ?: return@launch

        val updatedBreaks = breakOutUseCase(
            emp = emp,
            checkIn = checkIn,
            activeBreak = activeBreak
        )

        _uiState.update {
            it.copy(
                breakInBreakOutList = updatedBreaks,
                isBreakIn = false
            )
        }
    }


    fun displayPinView(value: Boolean) {
        _uiState.update { it.copy(isPinViewVisible = value) }
    }

    fun onPrintClick() {
        viewModelScope.launch {

            val printers = invoicePrinters.value
            val branch = branchDetail.value ?: return@launch

            if (printers.isEmpty()) return@launch
            val state = _uiState.value
            if (printers.isNotEmpty()) {
                timeCardRepo.print(
                    printers = printers,
                    branch = branch,
                    checkInOutDate = state.checkInCheckOut?.clockInTime?.toFormattedDate() ?: "",
                    empName = state.empDetails?.empName.toText(),
                    breakInOutList = state.breakInBreakOutList
                )
            }
        }
    }

}
