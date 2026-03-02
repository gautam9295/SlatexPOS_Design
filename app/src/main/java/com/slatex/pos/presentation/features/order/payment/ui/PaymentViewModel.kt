package com.slatex.pos.presentation.features.order.payment.ui

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateOfflinePaymentId
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toRefundOrDeleteTransaction
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.preference.MyPrefs.Companion.SESSION_ID
import com.slatex.pos.data.managers.EventManager
import com.slatex.pos.data.managers.PhysicalCashDrawerManager
import com.slatex.pos.data.payment.common.PaymentProcessor
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.data.payment.PaymentCallback
import com.slatex.pos.domain.data.payment.PaymentRequest
import com.slatex.pos.domain.data.payment.PaymentResponse
import com.slatex.pos.domain.data.payment.PaymentType
import com.slatex.pos.domain.data.payment.getPaymentType
import com.slatex.pos.domain.dto.customer_facing.OrderPresentationDisplayDetailsModel
import com.slatex.pos.domain.dto.customer_facing.OrderPresentationScreenUpdateType
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.dto.response.sync.SplitOptionList
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.HandleKotInvoicePrintEvent
import com.slatex.pos.domain.event_bus.models.PaymentRefundDeleteEvent
import com.slatex.pos.domain.event_bus.models.UpdateOrderEvent
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.order.payment.evenly.SplitEvenlyAction
import com.slatex.pos.presentation.features.order.payment.evenly.SplitEvenlyReducer
import com.slatex.pos.presentation.features.order.payment.seat.ui.SplitSeatAction
import com.slatex.pos.presentation.features.order.payment.ui.reducers.LoadExistingPaymentReducer
import com.slatex.pos.presentation.features.order.payment.ui.reducers.PaymentCalculator
import com.slatex.pos.presentation.features.order.payment.ui.reducers.PaymentStatusReducer
import com.slatex.pos.presentation.features.order.payment.ui.reducers.PaymentValidator
import com.slatex.pos.presentation.features.order.payment.ui.reducers.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
@Stable
class PaymentViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val loadExistingPaymentReducer: LoadExistingPaymentReducer,
    private val paymentProcessor: PaymentProcessor,
    private val repo: OrderRepo,
    private val physicalCashDrawerManager: PhysicalCashDrawerManager,
    private val paymentStatusReducer: PaymentStatusReducer,
    private val eventManager: EventManager,
    private val splitEvenlyReducer: SplitEvenlyReducer,
    private val paymentValidator: PaymentValidator,
    private val paymentCalculator: PaymentCalculator
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState

    val paymentOptionList = buildList {

        // Static option
        add(
            SplitOptionList(
                sequence = 0,
                splitOptionName = "Fast Cash $$",
                mSplitOptionId = 0,
                hasRoleAccess = true
            )
        )

        myPrefs.getList(
            MyPrefs.SPLIT_OPTION,
            SplitOptionList::class.java
        )
            .orEmpty()
            .sortedBy { it.sequence }
            .map { option ->
                option.copy(
                    hasRoleAccess = resolveRoleAccess(option.splitOptionName ?: "")
                )
            }
            .let { addAll(it) }
    }


    init {
        viewModelScope.launch {

//            EventBusCustom.subscribe<UpdateOrderEvent>(
//                tag = EventType.ORDER_UPDATED_EVENT,
//                scope = viewModelScope
//            ) { event ->
//                if (event.sessionId == _uiState.value.allOrderData?.sessionId) {
//                    loadExistingData(event.allOrderData)
//                }
//            }
            EventBusCustom.subscribe<PaymentRefundDeleteEvent>(
                tag = EventType.PAYMENT_REFUND_DELETE_TRIGGER_EVENT,
                scope = viewModelScope
            ) { paymentRequest ->
//                if (event.sessionId == _uiState.value.allOrderData?.sessionId) {
//                    loadExistingData(event.allOrderData)
//                }
//                makePayment(refundDeleteRequest)
                handleRefundDeletePayment(
                    paymentRequest.selectedPaymentForRefund,
                    paymentRequest.refundAmount,
                    paymentRequest.refundTips,
                    paymentRequest.reason,
                    paymentRequest.isDelete,
                    paymentRequest.cashDrawerSessionId
                )

            }
            EventBusCustom.subscribe<HandleKotInvoicePrintEvent>(
                tag = EventType.HANDLE_KOT_INVOICE_PRINT_EVENT,
                scope = viewModelScope
            ) { event ->
                if (event.isKotPrint) {
                    handleKotBtnClickPayment()
                } else {
                    handleInvoicePrint()
                }
            }
        }
        viewModelScope.launch {
            repo.cartState.collectLatest {
//                it?.presentationModel?.let {
//                    repo.setDataInOrderPresentation(it)
//                }
                it?.newUiState?.allOrderData?.let { allOrderData ->
                    loadExistingData(allOrderData)
                }
            }
        }
    }

    fun handleRefundDeletePayment(
        payment: OrderPaymentDetailsItem,
        refundAmount: Double,
        refundTips: Double,
        reason: String,
        isDelete: Boolean,
        cashDrawerSessionId: String,
    ) {
        // created the object for transaction based on values
        val newTransaction = payment.toRefundOrDeleteTransaction(
            refundAmount,
            refundTips,
            reason,
            isDelete,
            cashDrawerSessionId
        )

        Logger.i("transaction type ${newTransaction.transactionType}")

        //send event
//            eventManager.buildOrderEvent(updatedOrder)
//            orderRepo.storeAllOrderDataInDb(updatedOrder)
//            orderRepo.setCurrentCartData(updatedOrder)
        val paymentType = getPaymentType(
            (newTransaction.masterPaymentId ?: 1).toString(),
            newTransaction.mPaymentDeviceModelId ?: "1"
        )
        val paymentRequest = PaymentRequest(
            paymentType = paymentType,
            requestData = newTransaction
        )
        makePayment(paymentRequest)
    }

    suspend fun loadExistingData(allOrderData: AllOrderData) = withContext(Dispatchers.IO) {
        val result = loadExistingPaymentReducer.reduce(allOrderData)
        val splitEvenlyOrSeatFound =
            result.splitOptionPayments.firstOrNull { (it.availableAmount ?: 0.0) > 0.0 }
        _uiState.update {
            it.copy(
                tip = "",
                amountTendered = "",
                loadingDialog = null,
                allOrderData = allOrderData,
                balanceDueTitle = result.balanceDueTitle,
                balanceDueColor = result.balanceDueColor,
                amountDue = if (splitEvenlyOrSeatFound != null) (splitEvenlyOrSeatFound.availableAmount
                    ?: 0.0).toPriceString() else result.amountDue,
                tenderPriceList = result.tenderPriceList,
                paymentOptionList = paymentOptionList,
                selectedPaymentOptionId = result.selectedPaymentOptionId,
                currentPaymentOptionSection = result.currentPaymentOptionSection,
                splitOptionPaymentsEvenly = result.splitOptionPayments,
                splitOptionPaymentsSeat = result.splitOptionPayments,
                selectedSplitSeatItem = splitEvenlyOrSeatFound,
                selectedSplitEvenlyItem = splitEvenlyOrSeatFound,
            )
        }
//        viewModelScope.launch {
            try {
//                allOrderData?.let { allOrderData ->
//                    repo.setDataInOrderPresentation(
//                        OrderPresentationDisplayDetailsModel(
//                            type = OrderPresentationScreenUpdateType.CART_PAYMENT_STATUS,
//                            paymentStatus = PaymentStatus.from(allOrderData.paymentStatus).name,
//                            orderStatus = allOrderData.paymentStatus
//                        )
//                    )
//                }
            } catch (e: Exception) {
                Logger.e(tag = "Send To Secondary", msg = e.message.toString())
            }
//        }
//        processOrderDataIfReady()
    }

    fun resetState() {
        _uiState.value = PaymentUiState()
    }

    fun showPaymentDialog(value: PaymentDialog) {
        _uiState.update {
            it.copy(paymentDialog = value)
        }
    }

    fun onTipChanged(value: String) {
        val enteredTipAmount = value.toDoubleOrNull() ?: 0.0
        val enteredAmountTendered = _uiState.value.amountTendered.toDoubleOrNull() ?: 0.0
        if (enteredTipAmount > enteredAmountTendered) {
            _uiState.update {
                it.copy(
                    tip = value,
                    amountTendered = ""
                )
            }
        } else {
            _uiState.update { it.copy(tip = value) }
        }

    }

    fun onAmountTenderChanged(value: String) {
        _uiState.update {
            it.copy(
                amountTendered = value
            )
        }
    }


    fun onChangeDueDialogButtonClick(
        isReceipt: Boolean,
        dataForPayment: DataForPayment
    ) {
        viewModelScope.launch {
            // Calculate changeDue: positive means customer gets change back (overpayment)
            // For change due dialog, this should always be >= 0 since isForOverDue = true
            val changeDueCalculated =
                dataForPayment.tendered - (dataForPayment.amountDue + dataForPayment.tip)
            val updatedDataForPayment = dataForPayment.copy(
                skipPrint = !isReceipt,
                isForOverDue = true
            )
            performPayment(
                dataForPayment = updatedDataForPayment,
                changeDue = changeDueCalculated, // Keep original sign to match previous behavior
            )
            _uiState.update {
                it.copy(
                    paymentDialog = PaymentDialog.None
                )
            }
        }
    }

    fun onBalanceDueDialogButtonClick(
        isReceipt: Boolean,
        updatedOrder: AllOrderData,
        dataForPayment: DataForPayment
    ) {
        viewModelScope.launch {
            if (isReceipt) {
                printInvoiceFromCashDueDialog(updatedOrder, dataForPayment)
            }
            _uiState.update {
                it.copy(
                    paymentDialog = PaymentDialog.None
                )
            }
        }
    }

    fun onTenderListClick(price: String) {
        val enteredTenderedAmount = uiState.value.amountTendered.toDoubleOrNull() ?: 0.0
        val tenderAmount = price.toPriceDouble()

        _uiState.update {
            it.copy(
                amountTendered = (enteredTenderedAmount + tenderAmount).roundOffString()
            )
        }
    }

    fun onPaymentOptionSelected(selectedPaymentOption: SplitOptionList) {
        viewModelScope.launch {
            when (selectedPaymentOption.mSplitOptionId) {
                1 -> {
                    // Split By Seat
                }

                2 -> {
                    // Split By Item
                }

                3 -> {
                    //Split By Evenly
                    handleSplitEvenlyClick(selectedPaymentOption.mSplitOptionId)
                }

                4 -> {
                    handleSplitBySeatClick(selectedPaymentOption.mSplitOptionId)
                }

                else -> {
                    //Fast Cash
                    val updatedAllOrderData = _uiState.value.allOrderData?.copy(
                        splitOptionPayments = emptyList(),
                    ) ?: return@launch


                    loadExistingData(updatedAllOrderData)
                }
            }
        }
    }

    /// region handle split by seat
    private fun handleSplitBySeatClick(mSplitOptionId: Int) {
        val state = _uiState.value
        val currentAllOrderData = state.allOrderData ?: return
//        val seatItems = buildSeatSplitItems(currentAllOrderData)
        val existingSplitOptionPayments = currentAllOrderData.splitOptionPayments
        if (existingSplitOptionPayments.isEmpty()) {
            val totalBill = currentAllOrderData.totalBill

            val splitOptionPayment = SplitOptionPayments(
                totalAmount = totalBill,
                availableAmount = totalBill,
                mSplitOptionId = mSplitOptionId,
                seatItemId = 1,
                receivedAmount = 0.0,
                sessionId = currentAllOrderData.sessionId,
                splitOptionSessionId = generateSessionId()
            )
            _uiState.update {
                it.copy(
                    currentPaymentOptionSection = PaymentOptionsSection.ShowSplitBySeatSection,
                    selectedPaymentOptionId = mSplitOptionId,
                    splitOptionPaymentsSeat = listOf(splitOptionPayment),
                    selectedSplitSeatItem = splitOptionPayment
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    currentPaymentOptionSection = PaymentOptionsSection.ShowEvenlySection,
                    selectedPaymentOptionId = existingSplitOptionPayments.first().mSplitOptionId
                        ?: 0,
                    splitOptionPaymentsSeat = existingSplitOptionPayments
                )
            }
        }
    }

    fun onSplitBySeatDialogDone(
        optionsList: List<SplitOptionPayments>,
        updatedItems: List<OrderItemsItem>
    ) {

        _uiState.update {
            val updateAllOrderData = it.allOrderData?.copy(orderItems = updatedItems)
            it.copy(
                allOrderData = updateAllOrderData,
                paymentDialog = PaymentDialog.None,
                splitOptionPaymentsSeat = optionsList,
                selectedSplitSeatItem = optionsList.firstOrNull(),
                amountDue = if ((optionsList.firstOrNull()?.availableAmount
                        ?: 0.0) > 0.0
                ) (optionsList.firstOrNull()?.availableAmount
                    ?: 0.0).toPriceString() else it.amountDue
            )
        }
    }

    /// end region
    private fun handleSplitEvenlyClick(mSplitOptionId: Int) {
        val state = _uiState.value
        val currentAllOrderData = state.allOrderData ?: return
        val existingSplitOptionPayments = currentAllOrderData.splitOptionPayments
        if (existingSplitOptionPayments.isEmpty()) {
            val totalBill = currentAllOrderData.totalBill

            val splitOptionPayment = SplitOptionPayments(
                totalAmount = totalBill,
                availableAmount = totalBill,
                mSplitOptionId = mSplitOptionId,
                seatItemId = 1,
                receivedAmount = 0.0,
                sessionId = currentAllOrderData.sessionId,
                splitOptionSessionId = generateSessionId()
            )

            _uiState.update {
                it.copy(
                    currentPaymentOptionSection = PaymentOptionsSection.ShowEvenlySection,
                    selectedPaymentOptionId = mSplitOptionId,
                    splitOptionPaymentsEvenly = listOf(splitOptionPayment),
                    selectedSplitEvenlyItem = splitOptionPayment
                )
            }

        } else {
            _uiState.update {
                it.copy(
                    currentPaymentOptionSection = PaymentOptionsSection.ShowEvenlySection,
                    selectedPaymentOptionId = existingSplitOptionPayments.first().mSplitOptionId
                        ?: 0,
                    splitOptionPaymentsEvenly = existingSplitOptionPayments
                )
            }
        }
    }


    val paymentModeState: StateFlow<List<PaymentDetails>> =
        repo.getPaymentModeList()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )


    fun onSplitEvenlyAction(onSplitEvenlyAction: SplitEvenlyAction) {
        val updated = splitEvenlyReducer.reduce(_uiState.value, onSplitEvenlyAction)
        _uiState.value = updated
    }

    fun onSplitItemAction(action: SplitSeatAction) {
        when (action) {
            is SplitSeatAction.SeatBtn -> {
                _uiState.update {
                    it.copy(
                        paymentDialog = PaymentDialog.SplitBySeat
                    )
                }
            }

            is SplitSeatAction.Select -> {
                _uiState.update {
                    it.copy(
                        amountDue = action.item.availableAmount.toPriceString(),
                        selectedSplitSeatItem = action.item
                    )
                }
            }
        }
    }

    private fun showAlert(title: String, message: String) {
        _uiState.update {
            it.copy(
                alertDialog = CommonDialogData(
                    title = title,
                    message = message,
                    positiveText = "OK",
                    onPositiveClick = {
                        _uiState.update { s -> s.copy(alertDialog = null) }
                    }
                )
            )
        }
    }

    private fun shouldBlockCashDrawer(paymentDetail: PaymentDetails): Boolean {
        val moduleList = myPrefs[MyPrefs.MODULE_LIST_ID, ""]
            .split(",")
            .map { it.trim() }

        val hasModule2 = moduleList.contains("2")
        val noSession = myPrefs[SESSION_ID, ""].isEmpty()

        return hasModule2 && noSession && paymentDetail.masterPaymentId == 1
    }

    private fun showChangeDueDialog(
        dataForPayment: DataForPayment
    ) {
        _uiState.update {
            it.copy(
                paymentDialog = PaymentDialog.ChangeDue(
                    title = dataForPayment.paymentDetail.paymentMode ?: "Cash",
                    paymentDetail = dataForPayment.paymentDetail,
                    allOrderData = null,
                    isForOverDue = true,
                    dataForPayment = dataForPayment
                )
            )
        }
    }

    private fun showBalanceDueDialog(
        title: String,
        allOrderData: AllOrderData,
        dataForPayment: DataForPayment
    ) {
        _uiState.update {
            it.copy(
                paymentDialog = PaymentDialog.ChangeDue(
                    title = title,
                    paymentDetail = null,
                    allOrderData = allOrderData,
                    isForOverDue = false,
                    dataForPayment = dataForPayment
                )
            )
        }
    }


    fun handlePaymentClick(paymentDetail: PaymentDetails) {
        viewModelScope.launch {
            if (shouldBlockCashDrawer(paymentDetail)) {
                showAlert(
                    title = "Open CashDrawer",
                    message = "Please open the cash drawer to proceed with the transaction"
                )
                return@launch
            }

            cashPay(
                paymentDetail = paymentDetail
            )
        }
    }

    private var selectedGuest = ""

    private suspend fun cashPay(paymentDetail: PaymentDetails) {
        val state = _uiState.value

        val amountDue = state.amountDue.toPriceDouble()
        val tip = state.tip.toDoubleOrNull() ?: 0.0
        val amountTender = (state.amountTendered.toDoubleOrNull() ?: 0.0)
        val tendered =
            (state.amountTendered.toDoubleOrNull() ?: 0.0).takeIf { it != 0.0 } ?: amountDue

        when (val result = paymentValidator.validate(paymentDetail, amountTender, tip)) {
            is ValidationResult.Error -> {
                showAlert(result.title, result.message)
                return
            }

            ValidationResult.Success -> Unit
        }


        val payableAmount = paymentCalculator.payableAmount(amountTender, tip, amountDue)
        if (payableAmount < 0.0) return

        val isOverDue = paymentCalculator.isOverPayment(paymentDetail, amountTender, amountDue)
        val splitType = SplitType.from(state.selectedPaymentOptionId)
        val dataForPayment = DataForPayment(
            amountDue = amountDue,
            tip = tip,
            amountTender = amountTender,
            tendered = tendered,
            payable = payableAmount,
            isForOverDue = isOverDue,
            paymentDetail = paymentDetail,
            paymentType = splitType,
            selectedSplitItem = when (splitType) {
                SplitType.SplitByEvenly -> state.selectedSplitEvenlyItem
                SplitType.SplitBySeat -> state.selectedSplitSeatItem
                SplitType.FastCash -> null
            },
            isGiftCard = false,
            giftCardNo = ""
        )

        if (isOverDue) {
            showChangeDueDialog(
                dataForPayment = dataForPayment
            )
//            showChangeDueDialog(tendered, payableAmount)
        } else {
            performPayment(
                dataForPayment = dataForPayment,
                changeDue = 0.0
            )
        }
    }

    private suspend fun performPayment(
        dataForPayment: DataForPayment,
        changeDue: Double = 0.0,
    ) {
        val paymentItem =
            buildOrderPaymentItem(
                dataForPayment = dataForPayment,
                changeDue = changeDue
            )
        val paymentType = getPaymentType(
            (dataForPayment.paymentDetail.masterPaymentId ?: 1).toString(),
            dataForPayment.paymentDetail.mPaymentDeviceModelId ?: "1"
        )
        val request = PaymentRequest(paymentType, paymentItem)
        makePayment(request, dataForPayment = dataForPayment)
        if (dataForPayment.paymentDetail.masterPaymentId.toString() == "1") {
            physicalCashDrawerManager.openPhysicalCashDrawer()
        }
    }


    private fun makePayment(
        request: PaymentRequest,
        dataForPayment: DataForPayment? = null
    ) {
        _uiState.update {
            it.copy(
                loadingDialog = LoadingDialogData(
                    message = "Processing your payment, please wait…",
                    isCancelable = request.paymentType == PaymentType.Pax
                )
            )
        }
        paymentProcessor.processPayment(request, object : PaymentCallback {

            override fun onSuccess(response: PaymentResponse.Success) {
                Logger.i("processPayment : Success ==> ${response.message}")
                val newPayment = response.orderPaymentDetailsItem
                    ?: run {
                        _uiState.update { it.copy(loadingDialog = null) }
                        return
                    }

                viewModelScope.launch {

                    val state = _uiState.value
                    val order = state.allOrderData ?: run {
                        _uiState.update { it.copy(loadingDialog = null) }
                        return@launch
                    }

                    val updatedPaymentList = order.orderPaymentDetails + newPayment

                    val result = paymentStatusReducer.partialPaidReducer(
                        oldOrderPaymentList = order.orderPaymentDetails,
                        newPayment = newPayment,
                        totalBill = order.totalBill
                    )

                    val updatedOrder = order.copy(
                        orderPaymentDetails = updatedPaymentList,
                        paymentStatus = result.status.value
                    )
                    Logger.i("processPayment : Success ==> ${updatedOrder.orderPaymentDetails}")

                    handlePaymentSuccess(
                        allOrderData = updatedOrder,
                        orderPaymentDetailsItem = newPayment,
                        dataForPayment = dataForPayment
                    ) {
                        when (request.paymentType) {
                            PaymentType.Pax -> {
                                _uiState.update { state ->
                                    state.copy(loadingDialog = null)
                                }
                            }

                            else -> {
                                _uiState.update { state ->
                                    state.copy(loadingDialog = null)
                                }
                            }
                        }
                    }

                }

                request.requestData?.sessionId?.let {
                    repo.storeOnlineTransactionOfflineTable(it)
                }
            }

            override fun onFailure(response: PaymentResponse.Failure) {
                Logger.i("processPayment : Failure ==> ${response.errorMessage}")

                request.requestData?.sessionId?.let {
                    repo.storeOnlineTransactionOfflineTable(it)
                }

                viewModelScope.launch {
                    _uiState.update { it.copy(loadingDialog = null) }

                    if (request.paymentType == PaymentType.Pax) {
                        MyApp.showAppToast(response.errorMessage)
                    }
                }
            }
        })

    }

    fun dismissLoadingDialog() {
        _uiState.update {
            it.copy(loadingDialog = null)
        }
    }

    private fun handlePaymentSuccess(
        allOrderData: AllOrderData,
        orderPaymentDetailsItem: OrderPaymentDetailsItem,
        dataForPayment: DataForPayment? = null,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            var fullOrderData = _uiState.value.allOrderData
            var updatedOrder = allOrderData.copy()
            when (orderPaymentDetailsItem.transactionType) {
                "1", "2" -> {
                    val paymentStatusResult = paymentStatusReducer.partialPaidReducer(
                        (fullOrderData?.orderPaymentDetails ?: emptyList()),
                        orderPaymentDetailsItem,
                        (fullOrderData?.totalBill ?: 0.0)
                    )

                    if (paymentStatusResult.status == PaymentStatus.PLACED) {
                        _uiState.update {
                            it.copy(
                                splitOptionPaymentsEvenly = emptyList(),
                                splitOptionPaymentsSeat = emptyList(),
                            )
                        }
                        fullOrderData?.copy(splitOptionPayments = emptyList())
                    }

                    val updatedList =
                        (fullOrderData?.orderPaymentDetails ?: emptyList()).map { existing ->
                            if (existing.transactionSession == orderPaymentDetailsItem.transactionSession) {
                                if (orderPaymentDetailsItem.transactionType == "1") {
                                    existing.copy(
                                        refundedAmount = (existing.refundedAmount
                                            ?: 0.0) + (orderPaymentDetailsItem.amount ?: 0.0),
                                        refundedTips = (existing.refundedTips
                                            ?: 0.0) + (orderPaymentDetailsItem.tipsAmount ?: 0.0)
                                    )
                                } else {
                                    existing.copy(
                                        deletedAmount = existing.deletedAmount + (orderPaymentDetailsItem.amount
                                            ?: 0.0),
                                        deletedTips = existing.deletedTips + (orderPaymentDetailsItem.tipsAmount
                                            ?: 0.0)
                                    )
                                }
                            } else existing
                        }

                    val newPaymentDetails = updatedList + orderPaymentDetailsItem
                    val state = _uiState.value
                    val paymentAmount = orderPaymentDetailsItem.amount ?: 0.0
                    val optionList = when (dataForPayment?.paymentType?.id) {
                        3 -> state.splitOptionPaymentsEvenly
                        4 -> state.splitOptionPaymentsSeat
                        else -> emptyList()
                    }
                    val updatedSplitOptionList = optionList.map { item ->
                        if (item.splitOptionSessionId == orderPaymentDetailsItem.splitOptionSessionId) {

                            val oldReceived = item.receivedAmount ?: 0.0
                            val perSeatTotal = (item.availableAmount ?: 0.0) + oldReceived
                            val newReceived =
                                if (orderPaymentDetailsItem.transactionType == "2") {
                                    oldReceived - paymentAmount
                                } else {
                                    oldReceived
                                }
                            val newAvailable = (perSeatTotal - newReceived).coerceAtLeast(0.0)

                            item.copy(
                                receivedAmount = newReceived,
                                availableAmount = newAvailable
                            )
                        } else {
                            item
                        }
                    }

                    fullOrderData = fullOrderData?.copy(
                        totalBill = paymentStatusResult.totalAmount,
                        roundOfBillAmount = paymentStatusResult.totalAmount,
                        splitOptionPayments = updatedSplitOptionList,
                        paymentStatus = paymentStatusResult.status.value,
                        orderPaymentDetails = newPaymentDetails
                    )

                    fullOrderData?.let {
                        eventManager.buildOrderEvent(it)
                        updatedOrder = it
                    }
                    onDone()
                }

                else -> {
                    val state = _uiState.value

                    val selectedItem = dataForPayment?.selectedSplitItem
                    val optionList = when (dataForPayment?.paymentType?.id) {
                        3 -> state.splitOptionPaymentsEvenly
                        4 -> state.splitOptionPaymentsSeat
                        else -> emptyList()
                    }
                    selectedItem?.let { seat ->
                        val paymentAmount = orderPaymentDetailsItem.amount ?: 0.0

                        val updatedList = optionList.map { item ->
                            if (item.splitOptionSessionId == seat.splitOptionSessionId) {
                                val oldReceived = item.receivedAmount ?: 0.0
                                val perSeatTotal = (item.availableAmount ?: 0.0) + oldReceived

                                val newReceived = oldReceived + paymentAmount
                                val newAvailable = (perSeatTotal - newReceived).coerceAtLeast(0.0)

                                item.copy(
                                    receivedAmount = newReceived,
                                    availableAmount = newAvailable
                                )
                            } else {
                                item
                            }
                        }
                        Logger.i("updatedList ==> ${Gson().toJson(updatedList)}")
                        updatedOrder = allOrderData.copy(
                            splitOptionPayments = updatedList
                        )
                    }

                    onDone()
                }

            }

            repo.storeAllOrderDataInDb(updatedOrder)
            eventManager.buildOrderEvent(updatedOrder)
            val shouldSkipPrint = (dataForPayment?.skipPrint ?: false)
            val isFromOverDue = (dataForPayment?.isForOverDue ?: false)
            if (!shouldSkipPrint && dataForPayment != null) {
                val state = _uiState.value
                val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)
                if (invoiceSetting != null) {
                    if (invoiceSetting.isAutoInvoicePrint.equals("1")) {
                        if (invoiceSetting.isSeatInvoice != "1" && updatedOrder.paymentStatus == PaymentStatus.COMPLETED.value) {
                            repo.handleInvoicePrinterList(updatedOrder)
                        } else if (invoiceSetting.isSeatInvoice == "1") {
                            val cashForSeatId = dataForPayment.selectedSplitItem?.seatItemId ?: 0
                            val selectedPayOption = dataForPayment.paymentType.id

                            if (cashForSeatId > 0 && selectedPayOption == 4) {
                                state.splitOptionPaymentsSeat.find { it.seatItemId == cashForSeatId }
                                    ?.let { splitOptionPayment ->
                                        Logger.i("Seat ==> ${splitOptionPayment.seatItemId} :: Amount ==> ${splitOptionPayment.availableAmount}")
                                        if ((splitOptionPayment.availableAmount
                                                ?: 0.0) <= 0.0
                                        ) {
//                                            handleInvoicePrinterList(
//                                                invoicePrinterList,
//                                                listOf(cashForSeatId)
//                                            )
                                            repo.handleInvoicePrinterList(
                                                fullOrderData = updatedOrder,
                                                seatNo = listOf(cashForSeatId)
                                            )
                                        }
                                    }
                            } else {
                                if (updatedOrder.paymentStatus == PaymentStatus.COMPLETED.value) {
                                    repo.handleInvoicePrinterList(updatedOrder)
                                }
                            }
                        }
                    } else {

                        if (invoiceSetting.isSeatInvoice != "1" && updatedOrder.paymentStatus == PaymentStatus.COMPLETED.value) {
                            if (!isFromOverDue) {
                                showBalanceDueDialog(
                                    title = orderPaymentDetailsItem.paymentMode ?: "Cash",
                                    allOrderData = updatedOrder,
                                    dataForPayment = dataForPayment
                                )
                            } else {
                                printInvoiceFromCashDueDialog(updatedOrder, dataForPayment)
                            }
                        } else if (invoiceSetting.isSeatInvoice == "1") {
                            val cashForSeatId = dataForPayment.selectedSplitItem?.seatItemId ?: 0
                            val selectedPayOption = dataForPayment.paymentType.id
                            if (cashForSeatId > 0 && selectedPayOption == 4) {
                                state.splitOptionPaymentsSeat.find { it.seatItemId == cashForSeatId }
                                    ?.let { splitOptionPayment ->
                                        Logger.i("Seat ==> ${splitOptionPayment.seatItemId} :: Amount ==> ${splitOptionPayment.availableAmount}")
                                        if ((splitOptionPayment.availableAmount
                                                ?: 0.0) <= 0.0
                                        ) {
                                            if (!isFromOverDue) {
                                                showBalanceDueDialog(
                                                    title = orderPaymentDetailsItem.paymentMode
                                                        ?: "Cash",
                                                    allOrderData = updatedOrder,
                                                    dataForPayment = dataForPayment
                                                )
//                                                showCashDueDialog(
//                                                    orderPaymentDetailsItem.paymentMode
//                                                        ?: "Cash"
//                                                )
                                            } else {

                                                printInvoiceFromCashDueDialog(
                                                    updatedOrder,
                                                    dataForPayment
                                                )
                                            }
                                        }
                                    }
                            } else {
                                if (updatedOrder.paymentStatus == PaymentStatus.COMPLETED.value) {
                                    if (!isFromOverDue) {
                                        showBalanceDueDialog(
                                            title = orderPaymentDetailsItem.paymentMode ?: "Cash",
                                            allOrderData = updatedOrder,
                                            dataForPayment = dataForPayment
                                        )
                                    } else {
                                        printInvoiceFromCashDueDialog(updatedOrder, dataForPayment)
                                    }
                                }
                            }

                        }
                    }
                }
                //Need to Check For Split by Item In Future
//                repo.handleInvoicePrinterList(updatedOrder, combine = true)
            }

            updatedOrder.sessionId.takeIf { it.isNotEmpty() }?.let { sessionId ->
                EventBusCustom.post(
                    tag = EventType.ORDER_UPDATED_EVENT,
                    event = UpdateOrderEvent(
                        sessionId = sessionId,
                        terminalId = (updatedOrder.terminalId ?: 0).toString(),
                        allOrderData = updatedOrder
                    )
                )
            }

            loadExistingData(updatedOrder)
        }
    }

    private suspend fun buildOrderPaymentItem(
        dataForPayment: DataForPayment,
        changeDue: Double
    ): OrderPaymentDetailsItem {
        val state = _uiState.value
        val paymentDetail = dataForPayment.paymentDetail
        val masterId = paymentDetail.masterPaymentId.toString()
        val currentAllOrderData = state.allOrderData

        val allowedIds =
            myPrefs[MyPrefs.ALLOW_Cashdrawer_PaymentIds, ""]
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

        val cashDrawerSessionId =
            if (allowedIds.contains(masterId)) myPrefs[SESSION_ID, ""] else ""

        return OrderPaymentDetailsItem(
            orderPaymentId = 0,
            paymentMode = paymentDetail.paymentMode,
            amount = dataForPayment.payable,
            receivableAmount = dataForPayment.payable,
            changesDuesAmount = changeDue,
            refundedDateTime = "",
            orderDateTime = DateUtil.getCurrentDateTimeUtc(),
            restaurantId = currentAllOrderData?.restaurantId,
            masterPaymentId = paymentDetail.masterPaymentId,
            refundedTips = 0.0,
            sessionId = currentAllOrderData?.sessionId,
            customPaymentMode = paymentDetail.paymentMode,
            refundedId = "",
            totalBill = currentAllOrderData?.totalBill,
            refundedAmount = 0.0,
            branchPaymentId = paymentDetail.branchPaymentId,
            transactionCardNo = "",
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            authorizationCode = "",
            itemType = null, // this is for SplitByItem's selected item
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            guest = selectedGuest,
            orderId = currentAllOrderData?.orderId,
            tipsAmount = dataForPayment.tip,
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            mSplitOptionId = dataForPayment.paymentType.id,
            localGenerateOrderPaymentId = generateOfflinePaymentId().toString(),
            transactionSession = generateSessionId(),
            transactionType = "0",
            splitOptionSessionId = dataForPayment.selectedSplitItem?.splitOptionSessionId.orEmpty(),
            cashDrawerSessionId = cashDrawerSessionId,
            mPaymentDeviceModelId = paymentDetail.mPaymentDeviceModelId,
//            giftcardNumber = if (dataForPayment.isGiftCard) dataForPayment.giftCardNo else "",
        )
    }

    // region Print

    private suspend fun printInvoiceFromCashDueDialog(
        updatedOrder: AllOrderData,
        dataForPayment: DataForPayment
    ) {
        val selectedPayOption = dataForPayment.paymentType.id
        val cashForSeatId = dataForPayment.selectedSplitItem?.seatItemId ?: 1
        if (selectedPayOption == 4) {
            repo.handleInvoicePrinterList(
                updatedOrder,
                seatNo = listOf(cashForSeatId)
            )
        } else {

            repo.handleInvoicePrinterList(updatedOrder, combine = true)
        }

    }
    fun handleKotBtnClickPayment() {
        viewModelScope.launch {
            uiState.value.allOrderData?.let {
                repo.printKotOnKotFromPayment(
                    kotPrinterList = repo.allKotPrintersList,
                    allOrderData = it,
                )
            }
        }

    }

    fun handleInvoicePrint() {

        val state = _uiState.value
        state.allOrderData?.let { allOrderData ->
            val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)

            val isSeatInvoiceEnabled = invoiceSetting?.isSeatInvoice == "1"
            // val isSeatPayment = selectedPayOption == 1 // if selected item is split by seat
            val isSeatPayment = state.selectedPaymentOptionId == SplitType.SplitBySeat.id // selectedPayOption == 1 (future safe)
            if (isSeatInvoiceEnabled && isSeatPayment) {
                val groupedSeats = allOrderData.orderItems
                    .groupBy { item ->
                        item.guest.takeIf { it != "0" } ?: "1"
                    }

                val hasMultipleSeats = groupedSeats.size > 1
                if (hasMultipleSeats) {
                    // ✅ SHOW INVOICE PRINT OPTIONS DIALOG
                    val seatList = groupedSeats
                        .keys
                        .mapNotNull { it.toIntOrNull() }

                    _uiState.update {
                        it.copy(
                            invoicePrintOptionDialog =
                                InvoicePrintOptionDialog.SeatInvoice(seatList)
                        )
                    }
                } else {
                    // ✅ Only ONE seat → print directly
                    handleInvoicePrinterList(allOrderData)
                }
            } else {
                // ✅ Seat invoice disabled OR not seat payment
                handleInvoicePrinterList(allOrderData)
            }
        }
    }

    fun handleInvoicePrinterList(
        fullOrderData: AllOrderData,
        seatNo: List<Int>? = null,
        printBySeat: Boolean? = null,
        combine: Boolean? = null
    ) {
        viewModelScope.launch {
            repo.handleInvoicePrinterList(
                fullOrderData,
                seatNo,
                printBySeat,
                combine
            )
        }
    }

    fun onInvoicePrintDialogEvent(event: InvoicePrintOptionDialogButtonEvent) {
        viewModelScope.launch {
            when (event) {
                is InvoicePrintOptionDialogButtonEvent.Combine ->
                    handleInvoicePrinterList(event.allOrderData, combine = true)

                is InvoicePrintOptionDialogButtonEvent.PrintBySeat ->
                    handleInvoicePrinterList(event.allOrderData, printBySeat = true)

                is InvoicePrintOptionDialogButtonEvent.PrintSelectedSeats ->
                    handleInvoicePrinterList(event.allOrderData, seatNo = event.seatNoList)
            }
            _uiState.update {
                it.copy(invoicePrintOptionDialog = InvoicePrintOptionDialog.None)
            }
        }
    }

    fun dismissInvoicePrintOptionDialog() {
        _uiState.update {
            it.copy(
                invoicePrintOptionDialog = InvoicePrintOptionDialog.None
            )
        }
    }
    // endRegion
}

