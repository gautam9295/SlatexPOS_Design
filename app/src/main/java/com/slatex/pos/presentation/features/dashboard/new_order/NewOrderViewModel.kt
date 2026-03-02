package com.slatex.pos.presentation.features.dashboard.new_order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateOrderId
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.generateTicketNo
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.domain.dto.response.sync.CustomerInfoValidation
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.order.payment.ui.PaymentDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject


@HiltViewModel
class NewOrderViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderCommonRepo: OrderCommonRepo
) : ViewModel() {

    private val _events = MutableSharedFlow<NewOrderEvent>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events = _events.asSharedFlow()
    private fun sendEvent(event: NewOrderEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun sendError(msg: String) {
        sendEvent(
            NewOrderEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    private val _uiState = MutableStateFlow(NewOrderUiState())
    val uiState = _uiState.asStateFlow()


    init {
        Logger.i("NewOrderViewModel ==> Init")
        viewModelScope.launch {
            orderCommonRepo.getOrderModes().collectLatest { orderModelList ->
                _uiState.update {
                    it.copy(orderModeList = orderModelList)
                }
            }
        }
    }

    override fun onCleared() {
        _uiState.value = NewOrderUiState()
        Logger.i("NewOrderViewModel ==> Clear")
        super.onCleared()
    }

    private var tableId: Int? = null
    private var tableName = ""
    private var openedFrom = NewOrderOpenedFrom.START_NEW_ORDER

    fun setExistingData(openedFrom: NewOrderOpenedFrom, allOrderData: AllOrderData?) {
        viewModelScope.launch {
            this@NewOrderViewModel.openedFrom = openedFrom
            this@NewOrderViewModel.tableId = null
            this@NewOrderViewModel.tableName = ""
            supervisorScope {
                launch {
                    val defaultOrderType = myPrefs[MyPrefs.DEFAULT_ORDER_TYPE, "0"].toInt()
                    orderCommonRepo.getAllowedOrderTypes().collectLatest { orderTypeLists ->

                        val orderTypeToPass = when (openedFrom) {
                            NewOrderOpenedFrom.START_NEW_ORDER -> {
                                defaultOrderType
                            }

                            NewOrderOpenedFrom.HOME_TABLE_UNSELECTED -> {
                                OrderType.DINE_IN.type
                            }

                            NewOrderOpenedFrom.HOME_TABLE_SELECTED -> {
                                allOrderData?.orderType ?: OrderType.DINE_IN.type
                            }

                            NewOrderOpenedFrom.UPDATE_ORDER -> {
                                allOrderData?.orderType ?: defaultOrderType
                            }
                        }

                        _uiState.update {
                            it.copy(
                                currentOrderType = orderTypeToPass,
                                allowedOrderType = orderTypeLists,
                            )
                        }
                    }

                }
                launch {
                    if (allOrderData != null) {
                        tableId = allOrderData.tableId

                        this@NewOrderViewModel.tableName = allOrderData.tableName ?: ""

                        _uiState.update {
                            it.copy(
//                                currentOrderType = allOrderData.orderType,
                                selectedOrderMode = allOrderData.mOrderModeId,
                                contactNumber = allOrderData.phoneNumber ?: "",
                                name = allOrderData.userName ?: "",
                                email = allOrderData.email ?: "",
                                noOfPax = allOrderData.seatingCapacity.toText(),
                                address = (allOrderData.street1 ?: ""),
                                landmark = allOrderData.landmark ?: "",
                                city = allOrderData.cityName ?: "",
                                zipCode = allOrderData.pinCode ?: "",
                                notes = allOrderData.customerNotes ?: "",
                            )
                        }


                    }
                }
            }

        }
    }

    fun onTabSelected(type: Int) {
        _uiState.update {
            it.copy(currentOrderType = type)
        }
    }

    fun onFieldChange(transform: (NewOrderUiState) -> NewOrderUiState) {
        _uiState.update { currentState ->
            transform(currentState)
        }
    }

    fun onOrderModeClick(type: Int) {
        if (_uiState.value.selectedOrderMode == type) {
            _uiState.update {
                it.copy(selectedOrderMode = 1)
            }
        } else {
            _uiState.update {
                it.copy(selectedOrderMode = type)
            }
        }
    }

    fun validateField(
        isRequired: String?,
        input: String?,
        fieldName: String,
        errorMessage: String,
        isForNumberCheck: Boolean = false
    ): Boolean {
        if (isRequired == "1" && input.isNullOrBlank()) {
            sendError(errorMessage)
//            showErrorDialog("$fieldName required", errorMessage)
            return false
        }

        if (isRequired == "1" && isForNumberCheck) {
            val numberValue = input?.toIntOrNull()
            if (numberValue == null || numberValue == 0) {
                sendError("Minimum 1 Pax is required")
//                showErrorDialog("$fieldName required", "Minimum 1 Pax is required")
                return false
            }
        }
        return true
    }


    fun onStartOrder(allOrderData: AllOrderData?) {
        viewModelScope.launch {

            val customerValidation =
                myPrefs.getObject<CustomerInfoValidation>(MyPrefs.CUSTOMER_INFO_VALIDATION)

            val state = _uiState.value
            val isDelivery = state.currentOrderType == OrderType.DELIVERY.type

            // ---------------- VALIDATIONS ----------------

            if (!validateField(
                    customerValidation?.mobileNo, state.contactNumber,
                    "Mobile Number", "Please enter contact number"
                )
            ) return@launch

            if (!validateField(
                    customerValidation?.customerName, state.name,
                    "Customer Name", "Please enter name"
                )
            ) return@launch

            if (!isDelivery) {
                if (!validateField(
                        customerValidation?.email, state.email,
                        "Email", "Please enter email"
                    )
                ) return@launch

                if (!validateField(
                        customerValidation?.numberOfPax, state.noOfPax,
                        "Number of Pax", "Please enter number of Pax", true
                    )
                ) return@launch
            }

            if (isDelivery) {
                if (!validateField(
                        customerValidation?.address, state.address,
                        "Address", "Please enter address"
                    )
                ) return@launch

                if (!validateField(
                        customerValidation?.landmark, state.landmark,
                        "Landmark", "Please enter landmark"
                    )
                ) return@launch

                if (!validateField(
                        customerValidation?.city, state.city,
                        "City", "Please enter city"
                    )
                ) return@launch

                if (!validateField(
                        customerValidation?.zipcode, state.zipCode,
                        "Zipcode", "Please enter zipcode"
                    )
                ) return@launch
            }

            if (!validateField(
                    customerValidation?.notes, state.notes,
                    "Notes", "Please enter note"
                )
            ) return@launch

            if (myPrefs[MyPrefs.generate_ticket_no_type, "0"] == "0") {
                sendError("Ticket Number generating should be Terminal wise.")
                return@launch
            }

            // ✅ ALL validations passed beyond this point

            val isUpdateOrder =
                openedFrom == NewOrderOpenedFrom.UPDATE_ORDER ||
                        openedFrom == NewOrderOpenedFrom.HOME_TABLE_SELECTED

            val orderModel: AllOrderData? = if (isUpdateOrder) {

                // -------- UPDATE ORDER --------
                allOrderData?.copy(
                    orderType = state.currentOrderType,
                    mOrderModeId = state.selectedOrderMode,
                    mOrderModeName = state.orderModeList
                        .find { it.mOrderModeId == state.selectedOrderMode }
                        ?.orderModeTitle ?: allOrderData.mOrderModeName,

                    userName = state.name,
                    email = state.email,
                    phoneNumber = state.contactNumber,
                    street1 = state.address,
                    landmark = state.landmark,
                    cityName = state.city,
                    pinCode = state.zipCode,
                    seatingCapacity = state.noOfPax.toIntOrNull() ?: allOrderData.seatingCapacity,
                    customerNotes = state.notes,
                    orderStartTime = getCurrentDateTimeUtc()
                )

            } else {

                // -------- CREATE ORDER --------
                val ticketNo = generateTicketNo()
                if (ticketNo.isNullOrEmpty()) {
                    sendError("Failed to generate Ticket No.")
                    return@launch
                } else {
                    AllOrderData(
                        orderId = 0,
                        ticketNo = ticketNo,
                        invoiceNo = "",
                        localGenerateOrderId = generateOrderId(),
                        sessionId = generateSessionId(),
                        invoicePrintCount = 0,
                        restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                        branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                        terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                        orderType = state.currentOrderType,
                        mOrderModeId = state.selectedOrderMode,
                        mOrderModeName = state.orderModeList
                            .find { it.mOrderModeId == state.selectedOrderMode }
                            ?.orderModeTitle ?: "POS",
                        isQuickOrder = "0",
                        isLaterOrder = "0",
                        isTestOrderMode = "0",
                        userId = 0,
                        userName = state.name,
                        email = state.email,
                        phoneNumber = state.contactNumber,
                        street1 = state.address,
                        street2 = "",
                        landmark = state.landmark,
                        city = "0",
                        cityName = state.city,
                        state = "",
                        pinCode = state.zipCode,
                        userDeliveryLatitude = "",
                        userDeliveryLongitude = "",
                        tableId = tableId,
                        tableName = tableName,
                        seatingCapacity = state.noOfPax.toIntOrNull() ?: 0,
                        orderDateTime = getCurrentDateTimeUtc(),
                        orderStartTime = getCurrentDateTimeUtc(),
                        orderCollectionDatetime = "",
                        orderAcceptDateTime = "",
                        subTotalBill = 0.0,
                        totalDiscount = 0.0,
                        totalOrderTax = 0.0,
                        roundOfBillAmount = 0.0,
                        totalBill = 0.0,
                        deliveryChargesValue = 0.0,
                        deliveryChargesAmountOrPercent = null,
                        deliveryTotalCharges = 0.0,
                        packagingChargesValue = 0.0,
                        packagingChargesAmountOrPercent = null,
                        packagingTotalCharges = 0.0,
                        paymentStatus = PaymentStatus.PLACED.value,
                        employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                        isAcceptOrder = "1",
                        customerNotes = state.notes
                    )
                }
            }

            // 🚀 SINGLE, STRICT navigation point
            orderModel?.let {
                sendEvent(NewOrderEvent.NavigateMenu(it))
                resetState()
            }
        }
    }

    fun showNewOrderDialog(value: NewOrderDialog) {
        _uiState.update {
            it.copy(newOrderDialog = value)
        }
    }

    fun onContactNumberChanged(value:String) {
        viewModelScope.launch {
            val userList = orderCommonRepo.getUserDetail(value)
            val state = _uiState.value
            if (userList.isNotEmpty()) {
                _uiState.update {
                    it.copy(name = userList.last().userName ?: "")
                }
                if (state.currentOrderType != OrderType.DELIVERY.type){
                    _uiState.update {
                        it.copy(email = userList.last().emailAddress)
                    }
                }
                if (state.currentOrderType == OrderType.DELIVERY.type){

                    _uiState.update {
                        it.copy(
                            address = userList.last().street1?:"",
                            landmark = userList.last().landmark?:"",
                            city = userList.last().cityName?:"",
                            zipCode = userList.last().pincode?:"",
                        )
                    }
                }
            }
            else{
                _uiState.update {
                    it.copy(
                        name = "",
                        email = "",
                        address = "",
                        landmark = "",
                        city = "",
                        zipCode = "",
                    )
                }
            }
        }
    }

    fun resetState() {
        _uiState.update {
            it.copy(
                selectedOrderMode = 1,
                contactNumber = "",
                name = "",
                email = "",
                noOfPax = "",
                address = "",
                landmark = "",
                city = "",
                zipCode = "",
                notes = "",
            )
        }
    }
}