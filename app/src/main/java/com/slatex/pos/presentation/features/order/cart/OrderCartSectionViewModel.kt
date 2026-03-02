package com.slatex.pos.presentation.features.order.cart

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.isFutureDateTime
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateKOTID
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.normalizedForCompare
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.EventManager
import com.slatex.pos.data.managers.PhysicalCashDrawerManager
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.data.payment.PaymentType
import com.slatex.pos.domain.data.payment.getPaymentType
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.dto.response.sync.UserDetails
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.HandleKotInvoicePrintEvent
import com.slatex.pos.domain.event_bus.models.PaymentRefundDeleteEvent
import com.slatex.pos.domain.event_bus.models.UpdateOrderEvent
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.order.cart.ui.CartChargesModel
import com.slatex.pos.presentation.features.order.cart.ui.CartSectionEvent
import com.slatex.pos.presentation.features.order.cart.ui.CartUiState
import com.slatex.pos.presentation.features.order.cart.ui.ChargesEvent
import com.slatex.pos.presentation.features.order.cart.ui.OrderDetailButtonEvent
import com.slatex.pos.presentation.features.order.cart.ui.OrderFooterEvent
import com.slatex.pos.presentation.features.order.cart.ui.SwipeButtonsEvent
import com.slatex.pos.presentation.features.order.cart.ui.default
import com.slatex.pos.presentation.features.order.cart.ui.getChargesModel
import com.slatex.pos.presentation.features.order.cart.ui.updateChargesModel
import com.slatex.pos.presentation.features.order.cart.ui.updateFromNumpad
import com.slatex.pos.presentation.features.order.cart.usecase.CalculateCartHelper
import com.slatex.pos.presentation.features.order.cart.usecase.CalculateCartUseCase
import com.slatex.pos.presentation.features.order.cart.usecase.CartToAllOrderDataReducer
import com.slatex.pos.presentation.features.order.cart.usecase.OrderUiMapper
import com.slatex.pos.presentation.features.order.cart.usecase.ReducedCartState
import com.slatex.pos.presentation.features.order.payment.payment_details.PaymentDetailSectionAction
import com.slatex.pos.presentation.features.order.payment.ui.CommonDialogData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Stable
@HiltViewModel
class OrderCartSectionViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderRepo: OrderRepo,
    private val eventManager: EventManager,
    private val physicalCashDrawerManager: PhysicalCashDrawerManager
) : ViewModel() {

    private val _cartUiState = MutableStateFlow(CartUiState())
    val cartUiState = _cartUiState.asStateFlow()


    fun clearStates() {
        orderRepo.clearCart()
        lastUpdatedCartItems = emptyList()
        lastUpdatedTaxes = emptyList()
        _cartUiState.value = CartUiState()
    }

    override fun onCleared() {
        super.onCleared()
        clearStates()
    }

    private var lastUpdatedCartItems = listOf<ItemCartModel>()
    private var lastUpdatedTaxes = listOf<TaxDetails>()

    init {
        if (myPrefs[MyPrefs.ALLOW_ADVANCE_ORDER_DAYS, 0] != 0) {
            _cartUiState.update { it.copy(maxDays = myPrefs[MyPrefs.ALLOW_ADVANCE_ORDER_DAYS, 0]) }
        }

        EventBusCustom.subscribe<UpdateOrderEvent>(
            tag = EventType.ORDER_UPDATED_EVENT,
            scope = viewModelScope
        ) { event ->
            if (event.sessionId == _cartUiState.value.allOrderData?.sessionId) {
                setAllOrderDataForExistingOrder(event.allOrderData)
            }
        }
    }

    private var cartObserverJob: Job? = null

    fun startObserveCart() {
        cartObserverJob?.cancel()

        cartObserverJob = viewModelScope.launch {
            orderRepo.observeCart(
                currentUiStateProvider = { _cartUiState.value }
            ).collect {
                it.presentationModel?.let {
                    orderRepo.setDataInOrderPresentation(it)
                }
                _cartUiState.value = it.newUiState
            }
        }
    }

    fun setAllOrderDataForExistingOrder(allOrderData: AllOrderData) {
        viewModelScope.launch(Dispatchers.IO) {
            orderRepo.setCurrentCartData(allOrderData)

            val updatedCartUiState = OrderUiMapper.map(
                order = allOrderData,
                gratuities = orderRepo.getFilteredGratuity(allOrderData.seatingCapacity)
            )
            Logger.i("Packaging ==> ${updatedCartUiState.packagingChargesModel}")
            _cartUiState.update {
                it.copy(
                    allOrderData = updatedCartUiState.allOrderData,
                    subTotalCount = updatedCartUiState.subTotalCount,
                    subTotalAmount = updatedCartUiState.subTotalAmount,
                    grandTotal = updatedCartUiState.grandTotal,
                    displayGratuityLayout = updatedCartUiState.displayGratuityLayout,
                    discountChargesModel = updatedCartUiState.discountChargesModel,
                    packagingChargesModel = updatedCartUiState.packagingChargesModel,
                    deliveryChargesModel = updatedCartUiState.deliveryChargesModel,
                    gratuityChargesModel = updatedCartUiState.gratuityChargesModel,
                    taxesList = updatedCartUiState.taxesList
                )
            }

            // 2. Insert items into cart
            val validItems = allOrderData.orderItems.filter { it.isVoidItem != 2 }
            if (validItems.isNotEmpty()) {
                orderRepo.insertOrUpdateItemsFromDb(validItems, allOrderData.orderTaxes)
            }
            startObserveCart()
        }
    }

    fun setAllOrderDataForNewOrder(allOrderData: AllOrderData) {
        viewModelScope.launch {
            val otherChargesType = myPrefs[MyPrefs.otherChargesType, ""]
            val defaultPackagingCharge = myPrefs[MyPrefs.defaultPackagingCharges, ""]
            val defaultDeliveryCharge = myPrefs[MyPrefs.defaultDeliveryCharges, ""]

            _cartUiState.update { current ->
                val filteredGratuity = if (myPrefs[MyPrefs.gratuityTaxableType, ""] != "0") {
                    orderRepo.getFilteredGratuity(allOrderData.seatingCapacity)
                } else null

                val deliveryModel =
                    if (allOrderData.orderType == OrderType.DELIVERY.type && otherChargesType != "0" && defaultDeliveryCharge.isNotEmpty()) {
                        CartChargesModel(
                            isChecked = true,
                            finalAmount = (defaultDeliveryCharge.toDoubleOrNull()
                                ?: 0.0).toPriceString(),
                            isPercentage = false,
                            enteredValue = defaultDeliveryCharge,
                            showNumpadPopup = false
                        )
                    } else {
                        current.deliveryChargesModel
                    }

                val packagingModel =
                    if (
                        (allOrderData.orderType == OrderType.TAKEAWAY.type || allOrderData.orderType == OrderType.DELIVERY.type) &&
                        otherChargesType != "0" &&
                        defaultPackagingCharge.isNotEmpty()
                    ) {
                        CartChargesModel(
                            isChecked = true,
                            finalAmount = (defaultPackagingCharge.toDoubleOrNull()
                                ?: 0.0).toPriceString(),
                            isPercentage = false,
                            enteredValue = defaultPackagingCharge,
                            showNumpadPopup = false
                        )
                    } else {
                        current.packagingChargesModel
                    }

                val gratuityChargesModel = if (filteredGratuity != null) {
                    CartChargesModel(
                        isChecked = true,
                        finalAmount = 0.0.toPriceString(),
                        isPercentage = true,
                        enteredValue = (filteredGratuity.gratuityPercent ?: 0.0).roundOffString(),
                        showNumpadPopup = false
                    )
                } else {
                    CartChargesModel.default()
                }

                current.copy(
                    allOrderData = allOrderData,
                    gratuityChargesModel = gratuityChargesModel,
                    displayGratuityLayout = filteredGratuity != null,
                    deliveryChargesModel = deliveryModel,
                    packagingChargesModel = packagingModel
                )
            }

            orderRepo.setCurrentCartData(allOrderData)
            startObserveCart()
        }
    }


    fun onToggleHeader() {
        _cartUiState.update { it.copy(headerExpanded = !it.headerExpanded) }
    }

    fun onToggleFooter() {
        if (_cartUiState.value.cartItemList.isNotEmpty()) {
            _cartUiState.update { it.copy(expanded = !it.expanded) }
        }
    }

    fun onCounterEvent(item: ItemCartModel, event: CustomCounterEvent) {
        orderRepo.onCounterEvent(item, event)
    }

    fun onEvent(event: ChargesEvent) {
        viewModelScope.launch {
            _cartUiState.update { state ->
                when (event) {

                    is ChargesEvent.Checked -> {
                        state.updateChargesModel(event.type) {
                            copy(isChecked = event.checked)
                        }
                    }

                    is ChargesEvent.TypeChanged -> {
                        state.updateChargesModel(event.type) {
                            copy(isPercentage = event.isPercentage, enteredValue = "")
                        }
                    }

                    is ChargesEvent.NumpadResult -> {
                        val chargesModel = state.getChargesModel(event.type)
                        val subTotalAmount = state.subTotalAmount.toPriceDouble()

                        val enteredValue = event.value?.toDoubleOrNull() ?: 0.0

                        val isValid = when {
                            chargesModel.isPercentage ->
                                enteredValue <= 100.00

                            event.type == ChargesType.DISCOUNT ->
                                enteredValue <= subTotalAmount

                            else -> true
                        }

                        if (isValid) {
                            state.updateChargesModel(event.type) {
                                updateFromNumpad(event.value, event.needToDismiss)
                            }
                        } else {
                            //dismiss popup only
                            state.updateChargesModel(event.type) {
                                copy(showNumpadPopup = event.needToDismiss)
                            }
                        }
                    }
                }
            }
            startObserveCart()
//            orderRepo.calculateReducedState { _cartUiState.value }
        }
    }

    fun onTaxChange(tax: TaxDetails) = orderRepo.onTaxChange(tax)


    fun removeDiscount() {
        _cartUiState.update {
            it.copy(
                discountChargesModel = CartChargesModel.default()
            )
        }
    }

    fun onItemComplimentaryDialogSubmitClick(selectedItem: ItemCartModel) {
        viewModelScope.launch {
            displayComplimentaryItemDialog(false)
            removeDiscount()
            val updateItem = selectedItem.copy(
                isComplementary = 1,
                itemPrice = 0.0,
                totalPrice = 0.0,
                itemOriginalPrice = 0.0,
                totalWithExtraPrice = 0.0,
            )
            orderRepo.updateItemInCart(updateItem)
        }
    }

    fun onItemVoidDialogSubmitClick(selectedItem: ItemCartModel, reason: String) {
        viewModelScope.launch {
            displayVoidItemDialog(false)
            removeDiscount()
            val updateItem = selectedItem.copy(
                isVoidItem = 1,
                isVoidReasons = reason
            )
            orderRepo.updateItemInCart(updateItem)

            _cartUiState.value.allOrderData?.let {
                orderRepo.printSingleItemVoidKot(
                    orderType = OrderType.from(it.orderType),
                    allOrderData = it,
                    itemCartModel = updateItem
                )
            }
        }

    }

    fun onOrderVoidBtnClick(reason: String) {
        viewModelScope.launch {
            _cartUiState.value.allOrderData?.let {
                orderRepo.onOrderVoidOrComplimentary(
                    allOrderData = it,
                    isVoid = true,
                    reason = reason
                )
            }
            displayVoidOrderDialog(false)
            sendEvent(CartSectionEvent.NavigateBack)
        }
    }

    fun onOrderComplimentaryBtnClick() {
        viewModelScope.launch {
            _cartUiState.value.allOrderData?.let {
                orderRepo.onOrderVoidOrComplimentary(allOrderData = it, isVoid = false)
            }
            displayComplimentaryOrderDialog(false)
            sendEvent(CartSectionEvent.NavigateBack)
        }
    }

    fun checkIsAnyChanges(): Boolean {
        val uiOrder = _cartUiState.value.allOrderData
            ?.normalizedForCompare()

        val repoOrder = orderRepo.currentAllOrderData
            ?.normalizedForCompare()

        val hasChanges = uiOrder != repoOrder

        Logger.i("checkIsAnyChanges : There are any changes? == $hasChanges")
        return hasChanges
    }

    fun onOrderDetailButtonEvent(event: OrderDetailButtonEvent) {
        when (event) {

            OrderDetailButtonEvent.Complimentary -> {
                _cartUiState.update {
                    it.copy(showComplimentaryOrderDialog = true)
                }
            }

            OrderDetailButtonEvent.TransferOrder -> {

            }

            is OrderDetailButtonEvent.CustomerInfo -> {
                //This event is handle on OrderScreen ViewModel
                _cartUiState.update {
                    it.copy(showCustomerInfoDialog = true)
                }
            }

            is OrderDetailButtonEvent.Schedule -> {
                _cartUiState.update {
                    it.copy(showScheduleOrderDialog = true)
                }
            }
        }
    }

    fun dismissScheduleOrderDialog() {
        _cartUiState.update { it.copy(showScheduleOrderDialog = false) }
    }

    fun onScheduleOrderClick(dateTime: String, showScheduleOrderDialog: Boolean) {
        val dateToPass = DateUtil.convertDateFormat(dateTime)
        Logger.i("onScheduleOrderClick : $dateTime DateToPass == $dateToPass")
        if (!isFutureDateTime(dateTime)) {
            sendError(msg = "Cannot select past time for today")
        }
        val updatedAllOrderData = _cartUiState.value.allOrderData?.copy(
            isLaterOrder = "1",
            orderCollectionDatetime = dateToPass
        )

        _cartUiState.update {
            it.copy(
                allOrderData = updatedAllOrderData,
                showScheduleOrderDialog = showScheduleOrderDialog
            )
        }
    }

    fun displayComplimentaryOrderDialog(showComplimentaryOrderDialog: Boolean) {
        _cartUiState.update { it.copy(showComplimentaryOrderDialog = showComplimentaryOrderDialog) }
    }

    fun displayVoidOrderDialog(showVoidOrderDialog: Boolean) {
        _cartUiState.update { it.copy(showVoidOrderDialog = showVoidOrderDialog) }
    }

    fun onSwipeButtonsEvent(event: SwipeButtonsEvent) {
        viewModelScope.launch {
            when (event) {
                is SwipeButtonsEvent.Complimentary -> {
                    val notComplementaryCount =
                        lastUpdatedCartItems.count { it.isComplementary == 0 }
                    if (notComplementaryCount > 1) {
                        _cartUiState.update {
                            it.copy(
                                selectedItemForSwipeGesture = event.item,
                                showComplimentaryItemDialog = true
                            )
                        }
                    } else {
                        onOrderDetailButtonEvent(OrderDetailButtonEvent.Complimentary)
                    }
                }

                is SwipeButtonsEvent.Void -> {
                    if (event.item.kotNumberId.isNotEmpty()) {
                        val isAnyComplementaryItem =
                            lastUpdatedCartItems.any { it.isComplementary == 1 }
                        val notVoidedCount = lastUpdatedCartItems.count { it.isVoidItem == 0 }
                        if (!isAnyComplementaryItem && notVoidedCount <= 1) {
                            displayVoidOrderDialog(true)
                        } else {
                            _cartUiState.update {
                                it.copy(
                                    selectedItemForSwipeGesture = event.item,
                                    showVoidItemDialog = true
                                )
                            }
                        }

                    } else {
                        orderRepo.removeCartItem(event.item)
                    }
                }

                is SwipeButtonsEvent.Notes -> {
                    _cartUiState.update {
                        it.copy(
                            selectedItemForSwipeGesture = event.item,
                            showNotesItemDialog = true
                        )
                    }
                }

                is SwipeButtonsEvent.Discount -> {
                    _cartUiState.update {
                        it.copy(
                            selectedItemForSwipeGesture = event.item,
                            showDiscountItemDialog = true
                        )
                    }
                }
            }
        }
    }

    fun displayComplimentaryItemDialog(complimentary: Boolean) {
        _cartUiState.update { it.copy(showComplimentaryItemDialog = complimentary) }
    }

    fun displayVoidItemDialog(void: Boolean) {
        _cartUiState.update { it.copy(showVoidItemDialog = void) }
    }

    fun displayNotesDialog(needToShow: Boolean) {
        _cartUiState.update {
            it.copy(
                showNotesItemDialog = needToShow,
            )
        }
    }

    fun onNotesDialogSubmitClick(notes: String, selectedItem: ItemCartModel) {
        viewModelScope.launch {
            displayNotesDialog(false)
            val updateItem = selectedItem.copy(itemNotes = notes)
            orderRepo.updateItemInCart(updateItem)
            _cartUiState.update {
                it.copy(
                    selectedItemForSwipeGesture = null,
                    showNotesItemDialog = false
                )
            }
        }
    }

    fun displayDiscountItemDialog(needToShow: Boolean) {
        _cartUiState.update {
            it.copy(
                showDiscountItemDialog = needToShow,
            )
        }
    }

    fun onItemDiscountClearOrSubmit(
        selectedItem: ItemCartModel
    ) {
        orderRepo.updateDiscountItemInCart(selectedItem)
        _cartUiState.update {
            it.copy(
                showDiscountItemDialog = false,
                selectedItemForSwipeGesture = null
            )
        }
        onEvent(ChargesEvent.Checked(type = ChargesType.DISCOUNT, checked = false))

    }

    fun displayCustomerInfoDialog(showCustomerInfoDialog: Boolean) {
        _cartUiState.update { it.copy(showCustomerInfoDialog = showCustomerInfoDialog) }
    }

    fun onCustomerDetailUpdate(allOrderData: AllOrderData) {
        viewModelScope.launch {

            // 1️⃣ Read current state once (Main thread)
            val currentState = _cartUiState.value
            val oldOrder = currentState.allOrderData ?: return@launch

            val isSeatChange =
                oldOrder.orderType == OrderType.DINE_IN.type &&
                        oldOrder.seatingCapacity != allOrderData.seatingCapacity

            // 2️⃣ Create updated order (lightweight → keep on Main)
            val updatedOrder = oldOrder.copy(
                orderType = allOrderData.orderType,
                mOrderModeId = allOrderData.mOrderModeId,
                mOrderModeName = allOrderData.mOrderModeName,
                userName = allOrderData.userName,
                email = allOrderData.email,
                phoneNumber = allOrderData.phoneNumber,
                street1 = allOrderData.street1,
                street2 = allOrderData.street2,
                landmark = allOrderData.landmark,
                cityName = allOrderData.cityName,
                pinCode = allOrderData.pinCode,
                customerNotes = allOrderData.customerNotes,
                seatingCapacity = allOrderData.seatingCapacity
            )

            // 3️⃣ Heavy Work → Move to IO
            val gratuityResult = if (isSeatChange &&
                updatedOrder.orderType == OrderType.DINE_IN.type
            ) {
                withContext(Dispatchers.IO) {
                    orderRepo.getFilteredGratuity(updatedOrder.seatingCapacity)
                }
            } else {
                null
            }

            // 4️⃣ Update UI State (Main thread)
            _cartUiState.update { state ->

                if (gratuityResult != null) {

                    val model = CartChargesModel(
                        isChecked = true,
                        finalAmount = 0.0.toPriceString(),
                        isPercentage = true,
                        enteredValue = (gratuityResult.gratuityPercent ?: 0.0)
                            .roundOffString(),
                        showNumpadPopup = false
                    )

                    state.copy(
                        displayGratuityLayout = true,
                        gratuityChargesModel = model,
                        allOrderData = updatedOrder,
                        showCustomerInfoDialog = false
                    )

                } else if (isSeatChange) {

                    state.copy(
                        displayGratuityLayout = false,
                        gratuityChargesModel = CartChargesModel.default(),
                        allOrderData = updatedOrder,
                        showCustomerInfoDialog = false
                    )

                } else {

                    state.copy(
                        allOrderData = updatedOrder,
                        showCustomerInfoDialog = false
                    )
                }
            }

            // 5️⃣ Recalculate only once (if needed)
            if (isSeatChange) {
                startObserveCart()
//                orderRepo.calculateReducedState { _cartUiState.value }
            }
        }
    }


    fun onOrderFooterEvent(event: OrderFooterEvent) {
        viewModelScope.launch {
            when (event) {
                is OrderFooterEvent.Cancel -> {
                    //Handle at Parent level
                }

                OrderFooterEvent.Pay -> {
                    handleSendAndPayBtnClick(false)
                }

                OrderFooterEvent.Send -> {
                    handleSendAndPayBtnClick(true)
                }

                OrderFooterEvent.Void -> {
                    if (_cartUiState.value.cartItemList.isNotEmpty()) {
                        displayVoidOrderDialog(true)
                    }
                }

                OrderFooterEvent.Kot -> {
                    if (_cartUiState.value.cartItemList.isNotEmpty()) {
                        EventBusCustom.post(
                            tag = EventType.HANDLE_KOT_INVOICE_PRINT_EVENT,
                            event = HandleKotInvoicePrintEvent(
                                isKotPrint = true
                            )
                        )
                    }
                }

                OrderFooterEvent.Print -> {
                    if (_cartUiState.value.cartItemList.isNotEmpty()) {
                        EventBusCustom.post(
                            tag = EventType.HANDLE_KOT_INVOICE_PRINT_EVENT,
                            event = HandleKotInvoicePrintEvent(
                                isKotPrint = false
                            )
                        )
                    }
                }

                is OrderFooterEvent.More -> {
                    displayPaymentDetails(event.displayPaymentDetails)

                }
            }
        }
    }


    suspend fun handleSendAndPayBtnClick(isFromSend: Boolean) {
        if (_cartUiState.value.cartItemList.isNotEmpty()) {
            _cartUiState.value.allOrderData?.let {
                val isNewOrder = it.orderItems.all { item -> item.kotNumberId.isNullOrEmpty() }
                if (isNewOrder) {
                    val userDetails = UserDetails(
                        address = it.street1 ?: "",
                        addressType = "",
                        branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                        cityName = it.cityName,
                        country = "",
                        customerNotes = "",
                        employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                        isActive = "1",
                        landmark = it.landmark,
                        latitude = "",
                        restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                        mobileNumber = it.phoneNumber,
                        numberOfGuest = 1,
                        pincode = it.pinCode,
                        stateName = "",
                        street1 = "",
                        street2 = "",
                        userName = it.userName,
                        emailAddress = it.email ?: ""
                    )
                    orderRepo.insertSingleUser(userDetails)
                }

                val needSession = it.sessionId.isEmpty()
                val needKot = it.orderItems.any { item -> item.kotNumberId.isNullOrEmpty() }

                val createSession = if (needSession) generateSessionId() else it.sessionId
                val newKotId = if (needKot) generateKOTID().orEmpty() else ""
                val newData = it.copy(
                    sessionId = createSession,
                    orderItems = it.orderItems.map { item ->
                        item.copy(
                            kotNumberId = if (item.kotNumberId.isNullOrEmpty()) newKotId else item.kotNumberId
                        )
                    }
                )

                val kotSetting = myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)
                val filteredKotPrinterList =
                    orderRepo.getKotPrinterListByOrderType(newData.orderType.toString())
                if (it.isLaterOrder == "1") {
                    if (kotSetting?.isFutureOrderKotType == "0") {
                        orderRepo.printKotOnSend(
                            kotPrinterList = filteredKotPrinterList,
                            allOrderData = newData,
                            newKotId = newKotId,
                            oldOrderItem = orderRepo.currentAllOrderData?.orderItems
                                ?: emptyList()
                        )
                    }
                } else {
                    orderRepo.printKotOnSend(
                        kotPrinterList = filteredKotPrinterList,
                        allOrderData = newData,
                        newKotId = newKotId,
                        oldOrderItem = orderRepo.currentAllOrderData?.orderItems
                            ?: emptyList()
                    )
                }
                myPrefs[MyPrefs.LAST_TICKET_NO] = newData.ticketNo
                orderRepo.storeAllOrderDataInDb(newData)
                eventManager.buildOrderEvent(newData)
                if (isFromSend) {
                    sendEvent(CartSectionEvent.NavigateBack)
                } else {
                    sendEvent(CartSectionEvent.NavigatePayment)
                    if (needKot) {
                        setAllOrderDataForExistingOrder(newData)
                    }
//                    _cartUiState.update { state ->
//                        state.copy(0
//                            allOrderData = newData,
//                            cartItemList = state.cartItemList.map {  row ->
//                                when (row) {
//                                    is SectionRow.Item -> {
//                                        row.copy(
//                                            item = row.item.copy(
//                                                kotNumberId = row.item.kotNumberId.ifEmpty { newKotId }
//                                            )
//                                        )
//                                    }
//                                    else -> row
//                                }
//                            }
//                        )
//                    }
                }
            }
        }

    }


    fun displayPaymentDetails(displayPaymentDetails: Boolean) {
        _cartUiState.update { it.copy(displayPaymentDetails = displayPaymentDetails) }
    }

    fun onPaymentDetailSectionAction(action: PaymentDetailSectionAction) {
        viewModelScope.launch {

            val state = _cartUiState.value
            val order = state.allOrderData ?: return@launch

            val id = when (action) {
                is PaymentDetailSectionAction.Refund -> action.id
                is PaymentDetailSectionAction.Delete -> action.id
            }

            val payment =
                order.orderPaymentDetails.find {
                    it.localGenerateOrderPaymentId == id
                } ?: return@launch

            val isDelete = action is PaymentDetailSectionAction.Delete

            // 🧩 Module List
            val moduleList = myPrefs[MyPrefs.MODULE_LIST_ID, ""]
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val hasModuleTwo = moduleList.contains("2")
            val sessionId = myPrefs[MyPrefs.SESSION_ID, ""]

            // 🧩 Case 4 only: check session mismatch
            if (isDelete &&
                payment.cashDrawerSessionId != sessionId &&
                payment.masterPaymentId == 1
            ) {
                showAlert(
                    title = "Cash Vault Session Mismatch",
                    message = "You cannot delete a payment from a previous shift.",
                )
                return@launch
            }

            // 🧩 Handle drawer and dialog logic
            if (hasModuleTwo) {
                if (sessionId.isEmpty() && payment.masterPaymentId == 1) {
                    showAlert(
                        title = "Open CashDrawer",
                        message = "Please open the cash drawer to proceed with the transaction"
                    )
                    return@launch
                } else {
                    physicalCashDrawerManager.openPhysicalCashDrawer()

                    _cartUiState.update {
                        it.copy(
                            showRefundPaymentDialog = true,
                            selectedPaymentForRefund = payment,
                            isRefundDeleteMode = isDelete
                        )
                    }
                }
            } else {
                _cartUiState.update {
                    it.copy(
                        showRefundPaymentDialog = true,
                        selectedPaymentForRefund = payment,
                        isRefundDeleteMode = isDelete
                    )
                }
            }
        }
    }


    private fun showAlert(title: String, message: String) {
        _cartUiState.update {
            it.copy(
                alertDialog = CommonDialogData(
                    title = title,
                    message = message,
                    positiveText = "Okay",
                    onPositiveClick = {
                        _cartUiState.update { s -> s.copy(alertDialog = null) }
                    }
                )
            )
        }
    }

    fun dismissRefundPaymentDialog() {
        _cartUiState.update {
            it.copy(
                showRefundPaymentDialog = false,
                selectedPaymentForRefund = null
            )
        }
    }

    fun onRefundDeleteSubmit(
        refundAmount: String,
        refundTip: String,
        reason: String
    ) {
        viewModelScope.launch {
            val state = _cartUiState.value
            val order = state.allOrderData ?: return@launch
            val payment = state.selectedPaymentForRefund ?: return@launch
            val isDelete = state.isRefundDeleteMode

            val amt = refundAmount.toDoubleOrNull() ?: 0.0
            val tip = refundTip.toDoubleOrNull() ?: 0.0


            if (amt == 0.0 && tip == 0.0) {
                sendError(msg = if (isDelete) "Enter delete amount or tip required" else "Enter refund amount or tip required")
                return@launch
            }

            val remainingAmount =
                ((payment.amount ?: 0.0) -
                        (payment.refundedAmount ?: 0.0) -
                        payment.deletedAmount).roundOff()

            val remainingTips =
                ((payment.tipsAmount ?: 0.0) -
                        (payment.refundedTips ?: 0.0) -
                        payment.deletedTips).roundOff()

            if (amt >= 0.0 && amt > remainingAmount) {
                sendError(
                    title = if (isDelete) "Invalid amount for deletion" else "Invalid refund amount",
                    msg = if (isDelete) "The entered amount exceeds the available amount. Please enter a valid amount for deletion." else "The entered refund amount exceeds the available amount. Please enter a valid amount for refund.",
                )
                return@launch
            }

            // 3️⃣ Refund / Delete tip validation
            if (tip >= 0.0 && tip > remainingTips) {
                sendError(
                    title = if (isDelete) "Invalid tip amount for deletion" else "Invalid refund tip amount",
                    msg = if (isDelete) "The tip amount is greater than the pending amount. Please enter a valid tip amount for deletion."
                    else "The tip amount is greater than the pending tip amount. Please enter a valid tip amount for refund."
                )
                return@launch
            }

            // 4️⃣ Proceed only if at least one valid value exists
            if (amt <= 0.0 && tip <= 0.0) {
                sendError(msg = "Enter a valid refund or tip amount")
                return@launch
            }

            // this variables are used because of scenario for refund delete broad pos
            val masterPaymentId = payment.masterPaymentId ?: 1
            val mPaymentDeviceModelId = payment.mPaymentDeviceModelId ?: "1"
            val paymentType = getPaymentType(
                currentMasterPaymentId = (masterPaymentId).toString(),
                mPaymentDeviceModelId = mPaymentDeviceModelId
            )
            if(amt == 0.0 && tip > 0.0 && paymentType== PaymentType.Pax){
                sendError(msg = "For PAX payments, refund or deletion of the only tip amount is not allowed.")
                return@launch
            }

            val allowedPaymentIds =
                myPrefs[MyPrefs.ALLOW_Cashdrawer_PaymentIds, ""]
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

            val currentMasterPaymentId = payment.masterPaymentId.toString()

            val cashDrawerSessionId =
                if (allowedPaymentIds.contains(currentMasterPaymentId)) {
                    myPrefs[MyPrefs.SESSION_ID, ""]
                } else ""

            // 5️ Create transaction
            // amt - refund amt
            // tip - refund tip
            // reason - refund reason
            // isDelete - is deleted or refund

            EventBusCustom.post(
                tag = EventType.PAYMENT_REFUND_DELETE_TRIGGER_EVENT,
                event = PaymentRefundDeleteEvent(
                    selectedPaymentForRefund = payment,
                    refundAmount = amt,
                    refundTips = tip,
                    reason = reason,
                    isDelete = isDelete,
                    cashDrawerSessionId = cashDrawerSessionId
                )
            )
            _cartUiState.update {
                it.copy(
                    showRefundPaymentDialog = false,
                    selectedPaymentForRefund = null
                )
            }
        }
    }

    private val _events = MutableSharedFlow<CartSectionEvent>()
    val events = _events.asSharedFlow()

    private fun sendEvent(event: CartSectionEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun getAllOrderDataFromState() = _cartUiState.value.allOrderData

    fun sendError(title: String = "Error", msg: String) {
        sendEvent(
            CartSectionEvent.ShowSnackbar(
                SnackbarVisualsCustom(actionLabel = title, message = msg)
            )
        )
    }
}