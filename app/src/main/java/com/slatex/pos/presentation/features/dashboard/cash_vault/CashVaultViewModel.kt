package com.slatex.pos.presentation.features.dashboard.cash_vault

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.EventManager
import com.slatex.pos.data.repositories.CashVaultRepo
import com.slatex.pos.domain.dto.print.CashDrawerPrintModel
import com.slatex.pos.domain.dto.print.DeletePrintModel
import com.slatex.pos.domain.dto.print.RefundPrintModel
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.dashboard.cash_vault.dto.CashOptions
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.CashVaultAction
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.CashVaultEvent
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.CashVaultUiState
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.demonetisation.DemonetisationState
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary.CashVaultSummeryDto
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary.CashVaultSummeryEnum
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary.getCashVaultSummeryList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.abs


@Stable
@HiltViewModel
class CashVaultViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val cashVaultRepo: CashVaultRepo,
    private val eventManager: EventManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CashVaultUiState())
    val uiState = _uiState.asStateFlow()

    private val _demonetisationState = MutableStateFlow(DemonetisationState(emptyList()))
    val demonetisationState = _demonetisationState.asStateFlow()

    private val _events = MutableSharedFlow<CashVaultEvent>()
    val events = _events.asSharedFlow()

    private val summeryItems = mutableListOf<CashVaultSummeryDto>()
    var openingBalance = 0.0
    private var cashDrawerHistoryJob: Job? = null
    private var cashDrawerDetailsJob: Job? = null

    private val balanceList = mutableListOf<Triple<Int, String, String>>()
    private val saleSummary = ArrayList<CashDrawerPrintModel>()

    private val tipsSummary = ArrayList<CashDrawerPrintModel>()
    private val refundSummary = ArrayList<RefundPrintModel>()
    private val refundTipsSummary = ArrayList<RefundPrintModel>()
    private val deleteSummary = ArrayList<DeletePrintModel>()

    private val paymentDetailsRefNameList = mutableListOf<PaymentDetails>()

    init {
        viewModelScope.launch {
            supervisorScope {
                launch {
                    getCashVaultSummeryList().let {
                        summeryItems.addAll(it)
                    }
                }
                launch {
                    cashVaultRepo.getPaymentDetailsRefName().let {
                        paymentDetailsRefNameList.clear()
                        paymentDetailsRefNameList.addAll(it)
                    }
                }
                launch {
                    val cashOptions = listOf(
                        CashOptions.START_SESSION,
                        CashOptions.CASH_IN,
                        CashOptions.CASH_OUT,
                        CashOptions.CASH_DROP,
                        CashOptions.END_SESSION,
                    )
                    _uiState.update {
                        it.copy(
                            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                            cashOptionsList = cashOptions,
                            selectedCashOption = cashOptions.firstOrNull()
                        )
                    }
                    myPrefs[MyPrefs.SESSION_ID, ""].let {
                        if (it.isNotEmpty()) {
                            startCollectingCashDrawerDetails(it)
                        }
                    }
                }
            }
        }

        cashVaultRepo
            .observeTenderPriceDetails()
            .onEach { itemFromDb ->
                _demonetisationState.value = DemonetisationState(itemFromDb)
            }
            .launchIn(viewModelScope)
    }


    fun onPinSuccess(emp: EmpList) {
        _uiState.update {
            it.copy(
                isPinViewVisible = false,
                empDetails = emp
            )
        }
        if (
            myPrefs[MyPrefs.TIME_TO_CLOSE_CASH_DRAWER, false] &&
            myPrefs[MyPrefs.SESSION_ID, ""].isNotEmpty()
        ) {
            _uiState.update {
                it.copy(
                    selectedCashOption = CashOptions.END_SESSION
                )
            }
        }
    }

    fun displayPin(value: Boolean) {
        _uiState.update {
            it.copy(
                isPinViewVisible = value,
            )
        }
    }

    fun startCollectingCashDrawerDetails(sessionId: String) {
        stopCollectingCashDrawerDetails() // prevent duplicate collectors

        cashDrawerHistoryJob = viewModelScope.launch {
            cashVaultRepo
                .getCashDrawerHistoryFromCashDrawerSessionId(sessionId)
                .collectLatest { history ->
                    val openingEntry = CashDrawerHistory(
                        amount = openingBalance,
                        isCreditAmount = "0",
                        typeOfPayment = "0",
                        branchCashDrawerId = 0,
                        terminalId = 0,
                        cashDrawerSessionId = "",
                        employeeId = 0,
                        localDateTime =
                            _uiState.value.openedCashDrawerDetail?.localDateTime
                                ?: getCurrentDateTimeUtc()
                    )

                    val updatedHistory = buildList {
                        addAll(history)
                    }.sortedByDescending { it.localDateTime }
                    updateSummeryListByHistory(updatedHistory)

                    _uiState.update {
                        it.copy(
                            dummyOpeningBalanceTransactionHistory = openingEntry,
                            historyList = updatedHistory,
                            summaryItems = summeryItems
                        )
                    }
                }
        }

        cashDrawerDetailsJob = viewModelScope.launch {
            cashVaultRepo
                .getCashDrawerListData(sessionId)
                .collectLatest { cashDrawerDetails ->
                    val openedCashDrawer =
                        cashDrawerDetails.firstOrNull { it.isOpen == "1" }

                    openingBalance = openedCashDrawer?.openingBalance ?: openingBalance
                    updateSummeryListByHistory(_uiState.value.historyList)

                    _uiState.update {
                        it.copy(
                            cashDrawerDetails = cashDrawerDetails,
                            openedCashDrawerDetail = openedCashDrawer,
                            summaryItems = summeryItems
                        )
                    }
                }
        }
    }

    fun stopCollectingCashDrawerDetails() {
        cashDrawerHistoryJob?.cancel()
        cashDrawerDetailsJob?.cancel()

        cashDrawerHistoryJob = null
        cashDrawerDetailsJob = null
    }


    fun onCashOptionClick(cashOptions: CashOptions) {
        resetDemonetisationSelection()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedCashOption = cashOptions
                )
            }
        }
    }

    fun updateDemonetisationTotal(total: Double) {
        _uiState.update {
            it.copy(
                denominationTotalAmount = total
            )
        }
    }

    fun resetDemonetisationSelection() {
        viewModelScope.launch {
            val current = _demonetisationState.value.also { it.reset() }
            _demonetisationState.value = current
        }
    }


    fun onAmountChanged(value: String) {
        _uiState.update {
            it.copy(
                denominationTotalAmount = value.toDoubleOrNull() ?: 0.0,
            )
        }
    }

    fun showNumpadPopup(value: Boolean) {
        _uiState.update {
            it.copy(showNumpadPopup = value)
        }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update {
            it.copy(
                description = value,
            )
        }
    }

    fun onTabSelected(selectedTab: Int) {
        _uiState.update {
            it.copy(
                selectedTab = selectedTab,
                description = ""
            )
        }
    }

    fun onSave() {
        val state = _uiState.value

        viewModelScope.launch {
            when (state.selectedCashOption) {
                CashOptions.START_SESSION -> {
                    if (!validate()) return@launch
                    handleStartSessionInsert(state)
                }

                CashOptions.CASH_IN -> {
                    if (!validate()) return@launch
                    handleCashVaultTransaction(state, CashVaultAction.CASH_IN)
                }

                CashOptions.CASH_OUT -> {
                    if (!validate()) return@launch
                    handleCashVaultTransaction(state, CashVaultAction.CASH_OUT)
                }

                CashOptions.CASH_DROP -> {
                    if (!validate()) return@launch
                    handleCashVaultTransaction(state, CashVaultAction.CASH_DROP)
                }

                CashOptions.END_SESSION -> {
                    if (!validate()) return@launch
                    handleEndSessionInsert(state)
                }

                else -> {}
            }
        }

    }


    fun validate(): Boolean {
        val state = _uiState.value

        val restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0]
        val branchId = myPrefs[MyPrefs.BRANCH_ID, 0]
        val terminalId = state.terminalId
        val empId = state.empDetails?.employeeId

        return when (state.selectedCashOption) {
            CashOptions.START_SESSION -> {

                if (restaurantId == 0 || branchId == 0 || terminalId == 0 || empId == null || empId == 0) {
                    sendError("Missing Required Values", title = "Alert")
                    return false
                } else {
                    return true
                }
            }

            CashOptions.CASH_IN -> {
                if (restaurantId == 0 || branchId == 0 || terminalId == 0 || empId == null || empId == 0) {
                    sendError("Missing Required Values", title = "Alert")
                    return false
                } else {
                    if (state.denominationTotalAmount == 0.0) {
                        sendError("Please enter the cash-in amount.", title = "Cash-In Required")
                        return false
                    }
                    return true
                }
            }

            CashOptions.CASH_OUT -> {
                if (restaurantId == 0 || branchId == 0 || terminalId == 0 || empId == null || empId == 0) {
                    sendError("Missing Required Values", title = "Alert")
                    return false
                } else {
                    if (state.denominationTotalAmount == 0.0) {
                        sendError("Please enter the cash-out amount.", title = "Cash-Out Required")
                        return false
                    }

                    if (state.denominationTotalAmount > state.totalBalance) {
                        sendError(
                            "Insufficient cash out balance. Please verify available funds and try again.",
                            title = "Cash Out Failed"
                        )
                        return false
                    }
                    return true
                }
            }

            CashOptions.CASH_DROP -> {
                if (restaurantId == 0 || branchId == 0 || terminalId == 0 || empId == null || empId == 0) {
                    sendError("Missing Required Values", title = "Alert")
                    return false
                } else {
                    if (state.denominationTotalAmount == 0.0) {
                        sendError("Cash Drop Required")
                        return false
                    }
                    if (state.denominationTotalAmount > state.totalBalance) {
                        sendError(
                            "Insufficient cash drop balance. Please verify available funds and try again.",
                            title = "Cash Drop Failed"
                        )
                        return false
                    }
                    return true
                }
            }

            CashOptions.END_SESSION -> {
                if (restaurantId == 0 || branchId == 0 || terminalId == 0 || empId == null || empId == 0) {
                    sendError("Missing Required Values", title = "Alert")
                    return false
                } else {
                    if (state.totalBalance > 0.0 && state.denominationTotalAmount == 0.0) {
                        sendError(
                            "Please enter the count balance amount, count the cash correctly.",
                            title = "Closing Amount Required"
                        )
                        return false
                    } else if ((state.denominationTotalAmount - state.totalBalance) != 0.0 && state.description.isEmpty()) {
                        sendError(
                            "Provide mandatory description before closing the cash vault.",
                            title = "Description Required"
                        )
                        return false
                    } else {
                        return true
                    }

                }
            }

            else -> false
        }
    }


    private fun sendError(msg: String, title: String = "Error", isSuccess: Boolean = false) {
        viewModelScope.launch {
            _events.emit(
                CashVaultEvent.ShowSnackbar(
                    SnackbarVisualsCustom(
                        message = msg,
                        actionLabel = title,
                        type = if (isSuccess) SnackbarType.SUCCESS else SnackbarType.ERROR
                    )
                )
            )
        }
    }

    suspend fun updateSummeryListByHistory(
        cashDrawerHistory: List<CashDrawerHistory>
    ) {
        // Group once instead of filtering multiple times
        val groupedByType = cashDrawerHistory.groupBy { it.typeOfPayment }

        val cashIn = groupedByType["1"].orEmpty().sumOf { it.amount }
        val cashOut = groupedByType["2"].orEmpty().sumOf { it.amount }
        val cashDrop = groupedByType["3"].orEmpty().sumOf { it.amount }

        val saleList = groupedByType["Sale"].orEmpty()
        val sale = saleList.sumOf { it.amount }
        val tip = saleList.sumOf { it.tipsAmount ?: 0.0 }

        val refundList = groupedByType["Refund"].orEmpty()
        val refund = refundList.sumOf { it.amount }
        val refundTip = refundList.sumOf { it.tipsAmount ?: 0.0 }

        val totalBalance =
            (openingBalance +
                    cashIn -
                    cashDrop -
                    cashOut +
                    abs(sale) +
                    abs(tip) -
                    abs(refund) -
                    abs(refundTip)).roundOff()

        _uiState.update { it.copy(totalBalance = totalBalance) }

        summeryItems.forEach { summeryDto ->
            summeryDto.amount = when (summeryDto.cashVaultSummeryEnum) {
                CashVaultSummeryEnum.OPENING_BALANCE -> openingBalance
                CashVaultSummeryEnum.CASH_IN -> cashIn
                CashVaultSummeryEnum.CASH_OUT -> cashOut
                CashVaultSummeryEnum.CASH_DROP -> cashDrop
                CashVaultSummeryEnum.SALE -> sale
                CashVaultSummeryEnum.TIPS -> tip
                CashVaultSummeryEnum.REFUND -> refund
                CashVaultSummeryEnum.REFUNDED_TIPS -> refundTip
                CashVaultSummeryEnum.BALANCE -> totalBalance
            }.toPriceString()
        }
        balanceList.clear()
        balanceList.addAll(
            listOf(
                Triple(0, "Opening Balance", "$%.2f".format(openingBalance)),
                Triple(0, "Cash In", "$%.2f".format(cashIn)),
                Triple(0, "Cash Out", "$%.2f".format(cashOut)),
                Triple(0, "Cash Drop", "$%.2f".format(cashDrop)),
                Triple(0, "Sale", "$%.2f".format(abs(sale))),
                Triple(0, "Tips", "$%.2f".format(abs(tip))),
                Triple(0, "Refund", "$%.2f".format(abs(refund))),
                Triple(0, "Refunded Tips", "$%.2f".format(abs(refundTip))),
                Triple(0, "Balance", "$%.2f".format(totalBalance))
            )
        )
    }

    private suspend fun handleStartSessionInsert(state: CashVaultUiState) =
        withContext(Dispatchers.IO) {
            val employeeId = state.empDetails?.employeeId ?: return@withContext
            val cashDrawerDetails = CashDrawerDetails(
                restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                branchCashDrawerId = myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID, 0],
                cashDrawerSessionId = generateSessionId(),
                terminalId = state.terminalId,
                employeeId = employeeId,
                isOpen = "1",
                openingBalance = state.denominationTotalAmount,
                notes = state.description,
                dateTime = "",
                localDateTime = getCurrentDateTimeUtc()
            )

            cashVaultRepo.insertCashDrawer(cashDrawerDetails)
            myPrefs[MyPrefs.SESSION_ID] = cashDrawerDetails.cashDrawerSessionId
            myPrefs[MyPrefs.TIME_TO_CLOSE_CASH_DRAWER] = false
            startCollectingCashDrawerDetails(cashDrawerDetails.cashDrawerSessionId)
            eventManager.buildCashDrawerEvent(listOf(cashDrawerDetails), emptyList())
            resetDemonetisationSelection()
            _uiState.update {
                it.copy(
                    description = ""
                )
            }
            showAlertOnInsertActions(CashOptions.START_SESSION)
        }

    private suspend fun handleEndSessionInsert(state: CashVaultUiState) =
        withContext(Dispatchers.IO) {
            state.openedCashDrawerDetail?.let { openedCashDrawer ->
                onPrintCashierData()
                val employeeId = state.empDetails?.employeeId ?: return@withContext
                val cashDrawerDetails = CashDrawerDetails(
                    restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                    branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                    branchCashDrawerId = myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID, 0],
                    cashDrawerSessionId = openedCashDrawer.cashDrawerSessionId,
                    terminalId = state.terminalId,
                    employeeId = employeeId,
                    isOpen = "0",
                    openingBalance = 0.0,
                    closingBalance = state.totalBalance,
                    countClosingBalance = state.denominationTotalAmount,
                    differentBalance = (state.denominationTotalAmount - state.totalBalance),
                    notes = state.description,
                    dateTime = "",
                    localDateTime = getCurrentDateTimeUtc()
                )
                cashVaultRepo.insertCashDrawer(cashDrawerDetails)
                //FixMe:

                stopCollectingCashDrawerDetails()
                resetUiOnEndSession()
                showAlertOnInsertActions(CashOptions.END_SESSION)
                myPrefs[MyPrefs.SESSION_ID] = ""
                val filteredList = state.historyList.filter {
                    when (it.typeOfPayment) {
                        "1", "2", "3" -> true
                        else -> false
                    }
                }
                eventManager.buildCashDrawerEvent(listOf(openedCashDrawer,cashDrawerDetails), filteredList)
                resetDemonetisationSelection()
            }
        }

    private fun resetUiOnEndSession() {
        _uiState.update {
            it.copy(
                denominationTotalAmount = 0.0,
                description = "",
                selectedCashOption = CashOptions.START_SESSION,
                cashDrawerDetails = emptyList(),
                openedCashDrawerDetail = null,
                summaryItems = emptyList(),
                selectedTab = 0,
                historyList = emptyList(),
                totalBalance = 0.0
            )
        }
    }

    private suspend fun handleCashVaultTransaction(
        state: CashVaultUiState,
        action: CashVaultAction
    ) = withContext(Dispatchers.IO) {

        val employeeId = state.empDetails?.employeeId ?: return@withContext

        val cashDrawerHistory = CashDrawerHistory(
            branchCashDrawerId = myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID, 0],
            cashDrawerSessionId = myPrefs[MyPrefs.SESSION_ID, ""],
            terminalId = state.terminalId,
            amount = state.denominationTotalAmount,
            employeeId = employeeId,
            paymentDescription = state.description,
            localDateTime = getCurrentDateTimeUtc(),
            typeOfPayment = action.typeOfPayment,
            isCreditAmount = action.isCreditAmount
        )

        val id =  cashVaultRepo.insertCashDrawerHistory(cashDrawerHistory)

        state.openedCashDrawerDetail?.let { cashDrawerDetails ->
            eventManager.buildCashDrawerEvent(
                cashDrawerDetail = listOf(cashDrawerDetails),
                cashDrawerHistoryList = state.historyList + cashDrawerHistory.copy(localOrderCashDrawerHistoryId = id.toInt())
            )
        }
        when (action) {
            CashVaultAction.CASH_IN -> showAlertOnInsertActions(CashOptions.CASH_IN)
            CashVaultAction.CASH_OUT -> showAlertOnInsertActions(CashOptions.CASH_OUT)
            CashVaultAction.CASH_DROP -> showAlertOnInsertActions(CashOptions.CASH_DROP)
        }

        resetDemonetisationSelection()
        _uiState.update {
            it.copy(selectedCashOption = CashOptions.START_SESSION, description = "")
        }
    }

    fun onPrintCashDrawerData() {
        val state = _uiState.value
        groupPaymentModeAmt("Sale", saleSummary)
        viewModelScope.launch {
            cashVaultRepo.cashDrawerPrinters.forEach { printerDetail ->
                if (balanceList.isNotEmpty()) {
                    cashVaultRepo.printCashDrawerData(
                        printerDetail = printerDetail,
                        branchDetail = cashVaultRepo.getBranchRoomDetail(),
                        openBy = state.empDetails?.empName ?: "-",
                        openDate = state.cashDrawerDetails.firstOrNull()?.localDateTime?.utcToLocal()
                            ?: "-",
                        balanceList = balanceList,
                        totalTrans = cashVaultRepo.getPaymentDetailsRefName().size.toString(),
                        cashDrawerPrintModel = saleSummary
                    )
                }
            }
        }
    }


    fun onPrintCashierData() {
        val state = _uiState.value
        groupPaymentModeAmt("Sale", saleSummary)
        groupPaymentModeAmt("Tips", tipsSummary)
        groupPaymentModeAmtRefund("Refund", refundSummary)
        groupPaymentModeAmtRefund("Refunded Tips", refundTipsSummary)
        groupPaymentModeAmtDelete("Delete", deleteSummary)
        viewModelScope.launch {
            cashVaultRepo.cashDrawerPrinters.forEach { printerDetail ->
                if (balanceList.isNotEmpty()) {
                    cashVaultRepo.printCashierData(
                        printerDetail = printerDetail,
                        branchDetail = cashVaultRepo.getBranchRoomDetail(),
                        openBy = state.empDetails?.empName ?: "-",
                        openDate = state.cashDrawerDetails.firstOrNull()?.localDateTime?.utcToLocal()
                            ?: "-",
                        balanceList = balanceList,
                        cashDrawerPrintModel = saleSummary,
                        refundPrintModel = refundSummary,
                        deletePrintModel = deleteSummary,
                        transactionHistoryList = ArrayList(state.historyList),
                        differentBalance = (state.denominationTotalAmount - state.totalBalance),
                        countClosingBalance = state.denominationTotalAmount
                    )
                }
            }
        }
    }

    private fun groupPaymentModeAmt(
        string: String,
        cashDrawerPrintList: ArrayList<CashDrawerPrintModel>
    ) {
        viewModelScope.launch {
            // Filter only Sale transactions
            val saleTransactions = _uiState.value.historyList.filter { it.typeOfPayment == string }

            val totalSaleAmountByMasterPayment = saleTransactions
                .filter { it.masterPaymentId != null } // Ignore transactions where masterPaymentId is null
                .groupBy { it.masterPaymentId } // Group by masterPaymentId
                .mapValues { (_, transactions) -> transactions.sumOf { it.amount } } // Sum amounts for each masterPaymentId

            cashDrawerPrintList.clear()

            // Iterate through paymentDetailsRefNameList and match with masterPaymentId
            paymentDetailsRefNameList.forEach { paymentMethod ->
                val masterPaymentId =
                    paymentMethod.masterPaymentId // Get masterPaymentId from the reference list
                val totalSaleAmount =
                    totalSaleAmountByMasterPayment[masterPaymentId]
                        ?: 0.0 // Get sum or default to 0

                Logger.e("TotalSaleAmt ${paymentMethod.referenceName} ${totalSaleAmount}")

                // Add only non-zero amounts to the print list
                if (totalSaleAmount > 0) {
                    cashDrawerPrintList.add(
                        CashDrawerPrintModel(
                            paymentMethod.referenceName!!, // Use the dynamic name (e.g., Cash, Online Elavon)
                            String.format("%.2f", totalSaleAmount) // Format to 2 decimal places
                        )
                    )
                }
            }

            // Debug Output
            cashDrawerPrintList.forEach {
                Logger.e("Final Output ${it.name} ${it.amount}")
            }
        }

    }


    private fun groupPaymentModeAmtRefund(type: String, summaryList: ArrayList<RefundPrintModel>) {
        summaryList.clear() // Clear previous data

        val transactions = _uiState.value.historyList.filter { it.typeOfPayment == type }

        val totalAmountByMasterPayment = transactions
            .filter { it.masterPaymentId != null }
            .groupBy { it.masterPaymentId }
            .mapValues { (_, trans) -> trans.sumOf { it.amount } }

        paymentDetailsRefNameList.forEach { paymentMethod ->
            val masterPaymentId = paymentMethod.masterPaymentId
            val totalAmount = totalAmountByMasterPayment[masterPaymentId] ?: 0.0

            if (totalAmount > 0) {
                summaryList.add(
                    RefundPrintModel(
                        paymentMethod.referenceName!!,
                        String.format("%.2f", totalAmount)
                    )
                )
            }
        }
    }

    private fun groupPaymentModeAmtDelete(type: String, summaryList: ArrayList<DeletePrintModel>) {
        summaryList.clear() // Clear previous data

        val transactions = _uiState.value.historyList.filter { it.typeOfPayment == type }

        val totalAmountByMasterPayment = transactions
            .filter { it.masterPaymentId != null }
            .groupBy { it.masterPaymentId }
            .mapValues { (_, trans) -> trans.sumOf { it.amount } }

        paymentDetailsRefNameList.forEach { paymentMethod ->
            val masterPaymentId = paymentMethod.masterPaymentId
            val totalAmount = totalAmountByMasterPayment[masterPaymentId] ?: 0.0

            if (totalAmount > 0) {
                summaryList.add(
                    DeletePrintModel(
                        paymentMethod.referenceName!!,
                        String.format("%.2f", totalAmount)
                    )
                )
            }
        }
    }

    fun showAlertOnInsertActions(cashOptions: CashOptions) {
        when (cashOptions) {
            CashOptions.START_SESSION -> {
                sendError(
                    msg = "The cash vault has been successfully opened.",
                    title = "Cash Vault Start Session",
                    isSuccess = true
                )
            }

            CashOptions.CASH_IN -> {
                sendError(
                    msg = "Cash-in has been successfully recorded.",
                    title = "Cash-In Successful",
                    isSuccess = true
                )
            }

            CashOptions.CASH_OUT -> {
                sendError(
                    msg = "Cash-out has been successfully recorded.",
                    title = "Cash-Out Successful",
                    isSuccess = true
                )
            }

            CashOptions.CASH_DROP -> {
                sendError(
                    msg = "Cash drop has been successfully recorded.",
                    title = "Cash Drop Successful",
                    isSuccess = true
                )
            }

            CashOptions.END_SESSION -> {
                sendError(
                    msg = "The cash vault has been successfully closed and recorded.",
                    title = "Cash Vault End Session",
                    isSuccess = true
                )
            }
        }
    }

}