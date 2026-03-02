package com.slatex.pos.presentation.features.dashboard

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.getCurrentTimeZONEDateTime
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestampDB
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.core.utils.Util.flagsBasedOnModuleListIdForSideBar
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.generateOrderId
import com.slatex.pos.core.utils.extensions.generateTicketNo
import com.slatex.pos.core.utils.extensions.hasRoleAccess
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.PhysicalCashDrawerManager
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.customer_facing.ChangeCFScreenModel
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.navigation.DashBoardScreenRoutes
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
import com.slatex.pos.presentation.component.drawer.dto.DrawerItem
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.auth.pin.EmployeeDetailsToDisplay
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrderOpenedFrom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val tcpManager: TcpManager,
    private val authRepo: AuthRepo,
    private val orderCommonRepo: OrderCommonRepo,
    private val physicalCashDrawerManager: PhysicalCashDrawerManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()


    private val _events = MutableSharedFlow<DashboardEvent>()
    val events = _events.asSharedFlow()

    init {
        loadData()
    }

    fun openWelcomeScreen() {
        viewModelScope.launch {
            val modelToPass = ChangeCFScreenModel(myPrefs[MyPrefs.TERMINAL_ID, 0],0)
            val eventString = Gson().toJson(modelToPass)
            tcpManager.sendEvent(eventString, MessageType.CHANGE_CUSTOMER_FACING_SCREEN)
        }
    }
    private fun loadData() {
        viewModelScope.launch {
            val branchDetail = authRepo.getBranchDetail()

            val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
            val userName = myPrefs[MyPrefs.C_EMPLOYEE_NAME, ""]

            branchDetail.let {
                myPrefs[MyPrefs.BRANCH_ID] = it.branchId

                val flags = flagsBasedOnModuleListIdForSideBar(it.mModuleListId.toString())

                val sideBarTop = buildSidebarTop(flags)
                val sideBarBottom = buildSidebarBottom()
                val userInfoTemp = UserInfoTemp(
                    userName = userName,
                    terminalId = terminalId,
                    ipAddress = ""
                )
                _uiState.update { state ->
                    state.copy(
                        userInfoTemp = userInfoTemp,
                        sidebarTop = sideBarTop,
                        sidebarBottom = sideBarBottom,
                    )
                }

            }
        }
    }

    private fun buildSidebarTop(flags: ModuleFlags): List<DrawerItem> {
        val list = mutableListOf(
            DrawerItem(DashBoardScreenRoutes.Home, R.drawable.ic_sidebar_home, "Home"),
            DrawerItem(DashBoardScreenRoutes.NoSale, R.drawable.ic_sidebar_nosale, "No Sale"),
            DrawerItem(DashBoardScreenRoutes.Summary, R.drawable.ic_sidebar_summary, "Summary"),
            DrawerItem(DashBoardScreenRoutes.Settings, R.drawable.ic_sidebar_settings, "Settings"),
        )

        if (flags.showTimecard) list.add(
            1,
            DrawerItem(DashBoardScreenRoutes.TimeCard, R.drawable.ic_sidebar_timecard, "Time Card")
        )

        if (flags.showCashDrawer) list.add(
            index = 2,
            DrawerItem(
                DashBoardScreenRoutes.CashVault,
                R.drawable.ic_sidebar_cashvault,
                "Cash Vault"
            )
        )

//        if (flags.showGiftCard) list.add(
//            DrawerItem(DashBoardScreenRoutes.GiftCard, R.drawable.ic_sidebar_cashvault, "Gift Card")
//        )

        return list
    }

    private fun buildSidebarBottom(): List<DrawerItem> =
        listOf(
            DrawerItem(
                DashBoardScreenRoutes.OnlineOrderSync,
                R.drawable.ic_sidebar_onlineorder,
                "Online Order Sync"
            ),
            DrawerItem(DashBoardScreenRoutes.Sync, R.drawable.ic_sidebar_sync, "Sync")
        )

    fun showLogoutDialog(value: Boolean) {
        _uiState.update { it.copy(showLogoutDialog = value) }
    }


    fun logout() {
        viewModelScope.launch {
            myPrefs.clearEmp()
            sendEvent(DashboardEvent.Logout)
        }
    }

    fun sendError(msg: String) {
        sendEvent(
            DashboardEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }


    fun showTimeCardDialog(value: Boolean) {
        _uiState.update { it.copy(showTimeCardDialog = value) }
    }

    fun updateTimeCardState() {
        _uiState.update {
            it.copy(
                timeCardState = TimeCardState.Init
            )
        }
    }

    fun showNewOrderDialog(
        openedFrom: NewOrderOpenedFrom,
        value: Boolean,
        allOrderData: AllOrderData?
    ) {
        _uiState.update {
            it.copy(
                newOrderOpenedFrom = openedFrom,
                allOrderData = allOrderData,
                showNewOrderDialog = value
            )
        }
    }

    fun newOrderClick() {
        viewModelScope.launch {
            validateForOrderAction(OrderValidationAction.NewOrder)
        }
    }

    fun tableClick(item: CanvasItem, allOrderData: AllOrderData?) {

        viewModelScope.launch {
            if (item.isBooked == true) {
                if (allOrderData != null) {
                    validateForOrderAction(OrderValidationAction.BookedTable(item, allOrderData))
                }
            } else {
                validateForOrderAction(OrderValidationAction.UnbookedTable(item))
            }

        }

    }

    fun onOrderItemClick(allOrderData: AllOrderData) {
        viewModelScope.launch {
            validateForOrderAction(OrderValidationAction.ExistingOrder(allOrderData))
        }
    }

    fun onOrderHistoryItemClick(allOrderData: AllOrderData) {
        viewModelScope.launch {
            sendEvent(
                DashboardEvent.NavigateMenu(allOrderData)
            )
        }
    }


    suspend fun validateForOrderAction(
        action: OrderValidationAction
    ) {
        // ------------------------------------------------------------
        // Cash drawer check (hard stop)
        // ------------------------------------------------------------
        if (
            myPrefs[MyPrefs.TIME_TO_CLOSE_CASH_DRAWER, false] &&
            myPrefs[MyPrefs.SESSION_ID, ""].isNotEmpty()
        ) {
            displayCashVaultDialog(true)
            return
        }

        val skipCheckIn = hasRoleAccess(RoleAccess.AllowWithoutClockin.id)
        val skipBreak = hasRoleAccess(RoleAccess.AllowWithoutBreakIn.id)

        val employeeId = MyPrefs()[MyPrefs.C_EMPLOYEE_ID, 0]
        val (isCheckedIn, isOnBreak) =
            authRepo.getEmployeeClockBreakStatus(employeeId)

        // ------------------------------------------------------------
        // Check-in validation
        // ------------------------------------------------------------
        if (!skipCheckIn && !isCheckedIn) {
            handleCheckInRequired(action)
            return
        }

        // ------------------------------------------------------------
        // Break validation
        // ------------------------------------------------------------
        if (!skipBreak && isOnBreak) {
            handleBreakRequired(action)
            return
        }

        // ------------------------------------------------------------
        // SUCCESS → execute action
        // ------------------------------------------------------------
        proceedWithOrderAction(action)
    }

    private fun handleCheckInRequired(action: OrderValidationAction) {
        when (action) {
            is OrderValidationAction.NewOrder -> showTimeCardDialog(true)
            else -> displayCheckInOutAlertDialog(true)
        }
    }

    private fun handleBreakRequired(action: OrderValidationAction) {
        when (action) {
            is OrderValidationAction.NewOrder -> showTimeCardDialog(true)
            else -> displayBreakInOutAlertDialog(true)
        }
    }

    private fun proceedWithOrderAction(action: OrderValidationAction) {
        when (action) {
            is OrderValidationAction.NewOrder -> {
                showTimeCardDialog(false)
                sendEvent(
                    DashboardEvent.StartOrder(
                        NewOrderOpenedFrom.START_NEW_ORDER
                    )
                )
            }

            is OrderValidationAction.BookedTable -> {
                sendEvent(
                    DashboardEvent.NavigateMenu(action.allOrderData)
                )
            }

            is OrderValidationAction.UnbookedTable -> {
                startDineInOrderFromTable(
                    canvasItem = action.canvasItem,
                    openedFrom = NewOrderOpenedFrom.HOME_TABLE_UNSELECTED
                )
            }

            is OrderValidationAction.ExistingOrder -> {
                sendEvent(
                    DashboardEvent.NavigateMenu(action.allOrderData)
                )
            }
        }
    }


    fun startDineInOrderFromTable(
        canvasItem: CanvasItem,
        openedFrom: NewOrderOpenedFrom
    ) {
        generateTicketNo()?.let { ticketNo ->
            val model = AllOrderData(
                orderType = OrderType.DINE_IN.type,
                ticketNo = ticketNo,
                paymentStatus = PaymentStatus.PLACED.value,
                localGenerateOrderId = generateOrderId(),
                restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                seatingCapacity = canvasItem.seatingCapacity,
                tableId = canvasItem.tableNO,
                tableName = canvasItem.tableName,
                sessionId = ""
            )

            showTimeCardDialog(false)
            sendEvent(
                DashboardEvent.StartOrder(openedFrom, model)
            )
        }
    }


    fun displayCashVaultDialog(showCashVaultDialog: Boolean) {
        _uiState.update { it.copy(showCashVaultAlertDialog = showCashVaultDialog) }
    }

    fun displayCheckInOutAlertDialog(showCheckInOutAlertDialog: Boolean) {
        _uiState.update { it.copy(showCheckInOutAlertDialog = showCheckInOutAlertDialog) }
    }

    fun displayBreakInOutAlertDialog(showBreakInOutAlertDialog: Boolean) {
        _uiState.update { it.copy(showBreakInOutAlertDialog = showBreakInOutAlertDialog) }
    }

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
            showTimeCardDialog(false)
            sendEvent(
                DashboardEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = "Enter valid 4-digit PIN"
                    )
                )
            )
            _uiState.update { it.copy(pin = "") }
            return
        }
        viewModelScope.launch {

            val result = authRepo.getEmpListRoomData()

            val employee = result.find { it.empPin == Util.md5(pin) }

            if (employee == null || employee.empName == null) {
                sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee not found")))
                _uiState.update { it.copy(pin = "") }
                showTimeCardDialog(false)
                return@launch
            } else if (employee.employeeId != myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]) {
                sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Invalid Employee")))
                _uiState.update { it.copy(pin = "") }
                showTimeCardDialog(false)
                return@launch
            } else {
                myPrefs[MyPrefs.C_EMPLOYEE_NAME] = employee.empName
                myPrefs[MyPrefs.C_EMPLOYEE_ID] = employee.employeeId
                myPrefs[MyPrefs.C_EMPLOYEE_CODE] = employee.employeeCode

                // first close the pin entering dialog
                showTimeCardDialog(false)
                updateTimeCardStateBasedOnDb(employee)
            }

        }
    }

    private fun sendEvent(event: DashboardEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }


    fun updateTimeCardStateBasedOnDb(employee: EmpList) {
        viewModelScope.launch {

            val canStartOrderWithoutCheckInOut = hasRoleAccess(RoleAccess.AllowWithoutClockin.id)
            val canStartOrderWithoutBreakInOut = hasRoleAccess(RoleAccess.AllowWithoutBreakIn.id)

            val (isClockIn, isBreakIn) = authRepo.getEmployeeClockBreakStatus(employee.employeeId)

            // -----------------------------------------------------------------------
            // CASE 1 → User can skip BOTH check-in and break-in
            // -----------------------------------------------------------------------
            if (canStartOrderWithoutCheckInOut && canStartOrderWithoutBreakInOut) {
                // No sheet needed for anything
                sendEvent(DashboardEvent.OpenBottomSheet(false))
                return@launch
            }

            // -----------------------------------------------------------------------
            // CASE 2 → Must Check-In, but Break In is FREE
            // -----------------------------------------------------------------------
            if (!canStartOrderWithoutCheckInOut && canStartOrderWithoutBreakInOut) {

                if (!isClockIn) {
                    // Show sheet ONLY for check-in
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.CheckInOptions
                        )
                    }
                    sendEvent(DashboardEvent.OpenBottomSheet(true))
                    return@launch
                }

                // Already checked in → no sheet needed
                sendEvent(DashboardEvent.OpenBottomSheet(false))
                return@launch
            }

            // -----------------------------------------------------------------------
            // CASE 3 → Can skip Check-in but MUST follow break rules
            // -----------------------------------------------------------------------
            if (canStartOrderWithoutCheckInOut && !canStartOrderWithoutBreakInOut) {

                if (isBreakIn) {
                    // Show sheet ONLY for break-end
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.BreakEndOptions
                        )
                    }
                    sendEvent(DashboardEvent.OpenBottomSheet(true))
                    return@launch
                }

                // Not on break → no sheet needed
                sendEvent(DashboardEvent.OpenBottomSheet(false))
                return@launch
            }

            // -----------------------------------------------------------------------
            // CASE 4 → No bypass for check-in NOR break
            // -----------------------------------------------------------------------
            if (!canStartOrderWithoutCheckInOut && !canStartOrderWithoutBreakInOut) {

                if (!isClockIn) {
                    // Must check in
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.CheckInOptions
                        )
                    }
                    sendEvent(DashboardEvent.OpenBottomSheet(true))
                    return@launch
                }

                if (isBreakIn) {
                    // Must break OUT
                    _uiState.update {
                        it.copy(
                            pin = "",
                            empDetails = EmployeeDetailsToDisplay(employee, ""),
                            timeCardState = TimeCardState.BreakEndOptions
                        )
                    }
                    sendEvent(DashboardEvent.OpenBottomSheet(true))
                    return@launch
                }

                // Already checked-in and not on break → nothing required
                sendEvent(DashboardEvent.OpenBottomSheet(false))
                return@launch
            }
        }
    }


    fun checkIn() {
        viewModelScope.launch {
            _uiState.value.empDetails?.empList?.let { emp ->

                val (clockIn, breakIn) = authRepo.getEmployeeClockBreakStatus(emp.employeeId)
                if (clockIn) {
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee already checked in")))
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
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be clocked In")))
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
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be checked in")))
                    return@launch
                }

                if (breakIn) {
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee already on break")))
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
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be checked in")))
                    return@launch
                }

                if (!breakIn) {
                    sendEvent(DashboardEvent.ShowSnackbar(SnackbarVisualsCustom("Employee must be break in")))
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

    fun displayHomeDineInDialog(showHomeDineInDialog: Boolean, allOrderData: AllOrderData?) {
        _uiState.update {
            it.copy(
                allOrderData = allOrderData,
                showHomeDineInDialog = showHomeDineInDialog
            )
        }
    }

    fun syncTerminal(context: Context) {
        // Helper function to show error snackbar and exit
        if (!isOnline(context)) {
            sendError("No Internet Connection")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = RequestParameters.commonRequest()
            when (val response = authRepo.syncTerminal(request.toMap())) {
                is NetworkResponse.Success -> {

                    if (response.data.status == 1 && response.data.result != null) {
                        response.data.result.let {
                            authRepo.handleSyncApiSuccess(it)
                            orderCommonRepo.setOldOrderCanvasBook()
                            _uiState.update { state -> state.copy(isLoading = false) }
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

    fun openPhysicalCashDrawer(){
        viewModelScope.launch {
            physicalCashDrawerManager.openPhysicalCashDrawer()
        }
    }


}

@Stable
data class ModuleFlags(
    val showTimecard: Boolean = false,
    val showCashDrawer: Boolean = false,
    val showGiftCard: Boolean = false
)

@Stable
data class UserInfoTemp(
    val userName: String = "",
    val terminalId: String = "",
    val ipAddress: String = "",
)