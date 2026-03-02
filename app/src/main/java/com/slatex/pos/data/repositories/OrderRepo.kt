package com.slatex.pos.data.repositories

import com.google.gson.Gson
import com.slatex.pos.core.utils.GsonUtils
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.core.utils.extensions.recalculateItemTotals
import com.slatex.pos.core.utils.extensions.toItemCartModel
import com.slatex.pos.core.utils.extensions.toOrderItemsItem
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.BranchCateStepDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BranchStepItemDao
import com.slatex.pos.data.local.room.dao.BranchStepPriceItemDao
import com.slatex.pos.data.local.room.dao.BranchStepRefDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.PaymentDetailsDao
import com.slatex.pos.data.local.room.dao.UserDao
import com.slatex.pos.data.managers.EventManager
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.catch_store.AppCacheStore
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.customer_facing.OrderPresentationDisplayDetailsModel
import com.slatex.pos.domain.dto.customer_facing.SendOrderDetailsModel
import com.slatex.pos.domain.dto.print.KotPrintType
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.BranchCateStep
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.BranchStepRef
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.dto.response.sync.UserDetails
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.presentation.features.order.cart.ui.CartUiState
import com.slatex.pos.presentation.features.order.cart.usecase.CalculateCartHelper
import com.slatex.pos.presentation.features.order.cart.usecase.CalculateCartUseCase
import com.slatex.pos.presentation.features.order.cart.usecase.CartToAllOrderDataReducer
import com.slatex.pos.presentation.features.order.cart.usecase.MatchMode
import com.slatex.pos.presentation.features.order.cart.usecase.OrderUiMapper.matches
import com.slatex.pos.presentation.features.order.cart.usecase.ReducedCartState
import com.slatex.pos.presentation.features.order.dialogs.open_item_dialog.OpenItemResult
import com.slatex.pos.presentation.features.order.menu.TaxDetailHelper
import com.slatex.pos.printer.InvoiceTicketBuilder.getTaxesForItems
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val menuListDao: MenuListDao,
    private val menuCatDao: MenuCatDao,
    private val menuItemDao: MenuItemDao,
    private var branchStepRefDao: BranchStepRefDao,
    private var branchCateStepDao: BranchCateStepDao,
    private var branchStepItemDao: BranchStepItemDao,
    private var branchStepPriceItemDao: BranchStepPriceItemDao,
    private var paymentDetailsDao: PaymentDetailsDao,
    private var printingRepo: PrintingRepo,
    private val orderCommonRepo: OrderCommonRepo,
    private val cache: AppCacheStore,
    private val eventManager: EventManager,
    private val branchDetailDao: BranchDetailDao,
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val tcpManager: TcpManager,
    private val calculateCartUseCase: CalculateCartUseCase,
    private val cartReducer: CartToAllOrderDataReducer
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)


    //region Restricted Things
    //Note : Do not use anywhere this contains branch taxes
    val allGlobalTaxDetailsList: List<TaxDetails>
        get() = cache.globalTaxes.value

    val allGratuityList: List<GratuityDetails>
        get() = cache.gratuities.value

    val allKotPrintersList: List<PrinterDetail>
        get() = cache.kotPrinters.value

    val allInvoicePrintersList: List<PrinterDetail>
        get() = cache.invoicePrinters.value

//    private val allGlobalTaxDetailsList = mutableListOf<TaxDetails>()
//    private val allKotPrintersList = mutableListOf<PrinterDetail>()
//    private val allInvoicePrintersList = mutableListOf<PrinterDetail>()
//    private val allGratuityList = mutableListOf<GratuityDetails>()
//
//    init {
//        scope.launch {
//            launch {
//                taxDetailsDao.getAllTaxesFlow().collectLatest { taxDetails ->
//                    allGlobalTaxDetailsList.clear()
//                    allGlobalTaxDetailsList.addAll(taxDetails)
//                }
//            }
//            launch {
//                gratuityDetailsDao.getGratuityDetailsFlow().collectLatest { gratuityDetails ->
//                    allGratuityList.clear()
//                    allGratuityList.addAll(gratuityDetails)
//                }
//            }
//            launch {
//                printerDetailDao.getKotPrinterListFlow().collectLatest { kotPrintersList ->
//                    allKotPrintersList.clear()
//                    allKotPrintersList.addAll(kotPrintersList)
//                }
//            }
//            launch {
//                printerDetailDao.getInvoicePrinterListFlow().collectLatest { invoicePrinterList ->
//                    allInvoicePrintersList.clear()
//                    allInvoicePrintersList.addAll(invoicePrinterList)
//                }
//            }
//        }
//    }

    fun getKotPrinterListByOrderType(orderType: String): List<PrinterDetail> {
        return allKotPrintersList.filter { it.allowOrderType?.contains(orderType) == true }
    }

    fun getAllGratuityListFromCatch() = allGratuityList

    fun getFilteredGratuity(seatingCapacity: Int): GratuityDetails? {
        val gratuity = allGratuityList.map { it.copy() }
        return gratuity.filter {
            val minGuests = it.minimumNumberOfGuest ?: 0
            when {
                minGuests > 0 -> minGuests <= seatingCapacity
                else -> false // Ignore entries where both are 0
            }
        }.maxByOrNull { it.gratuityPercent ?: 0.0 }
    }
    //endregion

    //region MenuLists
    fun getMenus(orderType: String) = menuListDao.getMenusWithItems(orderType)

    fun getCategories(orderType: String) = menuCatDao.getCategoriesWithItemsByOrderType(orderType)

    fun getItems(orderType: String) = menuItemDao.getMenuItemListByOrderType(orderType)

    fun getFavouriteItems(orderType: String) = menuItemDao.getFavMenuItemListByOrderType(orderType)
    //endregion

    //region currentOrder
    var currentAllOrderData: AllOrderData? = null
    fun setCurrentCartData(allOrderData: AllOrderData) {
        currentAllOrderData = allOrderData

        getTaxDetailsList(allOrderData)
    }
    //endregion

    //region Tax
//    val currentOrderAllTaxDetailsList = mutableListOf<TaxDetails>()
    private val _orderTaxListState =
        MutableStateFlow<List<TaxDetails>>(emptyList())
    val orderTaxListState = _orderTaxListState.asStateFlow()

    fun getTaxDetailsList(allOrderData: AllOrderData) {
        scope.launch {
            val menuIds = allOrderData.orderItems
                .mapNotNull { it.menuId?.toString()?.takeIf { id -> id.isNotBlank() } }
            val oldTaxList = allOrderData.orderTaxes

            // 🔑 DEEP COPY global taxes
            val safeGlobalTaxList = allGlobalTaxDetailsList.map { it.copy() }

            val taxList = TaxDetailHelper.getApplicableTaxes(
                allTaxes = safeGlobalTaxList,   // ✅ SAFE COPY
                orderType = allOrderData.orderType.toString(),
                tableId = allOrderData.tableId.toString(),
                menuIds = menuIds
            )

            if (allOrderData.orderItems.isNotEmpty()) {
                taxList.forEach { newTax ->
                    val oldEnabled =
                        oldTaxList.find { it.groupTaxId == newTax.groupTaxId }
                            ?.isTaxEnabled ?: false

                    // 🔑 This now ONLY affects taxList
                    newTax.isTaxEnabled = oldEnabled
                }
            }

            _orderTaxListState.value = taxList
        }
    }

    //endregion

    //region Cart
    // ----------------------------------------------------------------------
    // Cart – State
    // ----------------------------------------------------------------------
    private val cartItems = mutableListOf<ItemCartModel>()

    private val _cartItemListState = MutableStateFlow<List<ItemCartModel>>(emptyList())
    val cartItemListState = _cartItemListState.asStateFlow()

    fun clearCart() {
        scope.launch {
            currentAllOrderData = null
            cartItems.clear()
            _cartItemListState.value = emptyList()
        }
    }

    // ----------------------------------------------------------------------
// Cart – Finder
// ----------------------------------------------------------------------

    private fun findItemIndex(
        itemId: Int,
        localItemId: String,
        cartItemIndex: Int? = null,
        mode: MatchMode
    ): Int {
        return cartItems.indexOfFirst {
            it.matches(itemId, localItemId, cartItemIndex, mode)
        }
    }

// ----------------------------------------------------------------------
// Cart – Helpers
// ----------------------------------------------------------------------

    private fun nextItemIndex(): Int =
        (cartItems.maxOfOrNull { it.itemIndex } ?: 0) + 1

    private fun updateQty(
        index: Int,
        delta: Int
    ) {
        val item = cartItems[index]
        cartItems[index] = item
            .copy(itemQty = item.itemQty + delta)
            .recalculateItemTotals()
    }

    private fun insertNewItem(item: ItemCartModel) {
        cartItems.add(item.copy(itemIndex = nextItemIndex()))
    }

    fun removeCartItem(item: ItemCartModel) {
        cartItems.removeIf { it.itemIndex == item.itemIndex }
        submitUpdatedCartItems()
    }
// ----------------------------------------------------------------------
// Cart – Internal Insert / Update
// ----------------------------------------------------------------------

    private fun insertOrUpdateInternal(
        itemId: Int,
        localItemId: String,
        cartItemIndex: Int? = null,
        increaseQty: Boolean? = null,
        isRepeat: Boolean = false,
        newItemProvider: () -> ItemCartModel
    ) {
        val mode = when {
            isRepeat -> MatchMode.REPEAT
            localItemId.isNotEmpty() -> MatchMode.LOAD_FROM_DB
            else -> MatchMode.MENU_CLICK
        }

        val index = findItemIndex(itemId, localItemId, cartItemIndex, mode)

        when {
            index >= 0 && !isRepeat && increaseQty != null -> {
                updateQty(index, if (increaseQty) 1 else -1)
            }

            index >= 0 && isRepeat -> {
                insertNewItem(newItemProvider())
            }

            index < 0 -> {
                insertNewItem(newItemProvider())
            }
        }
    }

// ----------------------------------------------------------------------
// PUBLIC APIs
// ----------------------------------------------------------------------

    fun insertOrUpdateItemOnMenuItemClick(item: ItemListItem) {
        scope.launch {
            runCatching {
                insertOrUpdateInternal(
                    itemId = item.itemId,
                    localItemId = "",
                    increaseQty = true
                ) {
                    item.toItemCartModel(itemIndex = nextItemIndex())
                }
                submitUpdatedCartItems()
            }.onFailure { it.printStackTrace() }
        }
    }

    fun insertOpenItem(item: OpenItemResult) {
        scope.launch {
            runCatching {
                val cartItem = ItemCartModel(
                    itemQty = 1,
                    weightType = "0",
                    itemName = item.name.toText(),
                    itemCourseTitle = item.selectedCourse.title.toText(),
                    mItemsCourseId = item.selectedCourse.mItemsCourseId ?: 0,
                    itemPrice = item.price.toDoubleOrNull() ?: 0.0,
                    totalPrice = item.price.toDoubleOrNull() ?: 0.0,
                    itemOriginalPrice = item.price.toDoubleOrNull() ?: 0.0,
                    itemDescription = "",
                    itemNotes = item.description.toText(),
                    itemPreparationTime = "",
                    menuID = 0,
                    itemID = 0,
                    itemCategoryId = 0,
                    foodType = 0,
                    itemType = 0,
                    numberOfPersonToServe = 1
                )
                insertNewItem(cartItem)
                submitUpdatedCartItems()
            }
        }
    }


    fun insertWeightItem(weightValue: Double, totalValue: Double, item: ItemListItem) {
        scope.launch {
            runCatching {
                val cartItem = ItemCartModel(
                    itemQty = 1,
                    weightValue = weightValue,
                    weightType = item.itemWeightType ?: "",
                    itemName = item.itemName.toText(),
                    itemCourseTitle = item.itemCourseTitle.toText(),
                    mItemsCourseId = item.mItemsCourseId ?: 0,
                    itemPrice = totalValue,
                    totalPrice = totalValue,
                    itemOriginalPrice = item.price ?: 0.0,
                    itemDescription = item.itemDescription.toText(),
                    itemPreparationTime = "",
                    menuID = item.menuId,
                    itemID = item.itemId,
                    itemCategoryId = item.categoryId,
                    foodType = item.foodType ?: 0,
                    itemType = item.itemType ?: 0,
                    numberOfPersonToServe = item.numberOfPersonToServe ?: 0
                )
                insertNewItem(cartItem)
                submitUpdatedCartItems()
            }
        }
    }

    fun updateItemInCart(itemCartModel: ItemCartModel) {
        scope.launch {
            val index = findItemIndex(
                itemCartModel.itemID,
                itemCartModel.localGeneratedItemId,
                mode = MatchMode.LOAD_FROM_DB
            )
            if (index >= 0) {
                cartItems[index] = itemCartModel
                submitUpdatedCartItems()
            }
        }
    }

    fun updateDiscountItemInCart(itemCartModel: ItemCartModel) {
        scope.launch {
            val index = findItemIndex(
                itemCartModel.itemID,
                itemCartModel.localGeneratedItemId,
                mode = MatchMode.DISCOUNT
            )
            if (index >= 0) {
                cartItems[index] = itemCartModel
                submitUpdatedCartItems()
            }
        }
    }

    fun insertUpdateItemFromExtra(
        cartModel: ItemCartModel,
        isInsert: Boolean = false
    ) {
        scope.launch {
            if (isInsert) {
                insertNewItem(cartModel)
            } else {
                updateItemInCart(cartModel)
            }
            submitUpdatedCartItems()
        }
    }

    suspend fun insertOrUpdateItemsFromDb(
        items: List<OrderItemsItem>,
        taxes: List<OrderTaxesItem>
    ) = withContext(Dispatchers.IO) {
        cartItems.clear()
        if (items.isEmpty()) return@withContext

        items.forEachIndexed { index, dbItem ->
            insertNewItem(dbItem.toItemCartModel(taxes, index))
        }
        submitUpdatedCartItems()
    }
//endregion

    private fun submitUpdatedCartItems() {

        _cartItemListState.value = cartItems.toList()
        //FixMe : //Enable/Disable Buttons,Notify Cart Items,Scroll List to Changed
//            orderScreenRepo.setDataInOrderPresentation(
//                OrderPresentationDisplayDetailsModel(
//                    type = OrderPresentationScreenUpdateType.CART_ITEMS,
//                    cartItems = itemCartSectionModel,
//                    lastScrollPos = if(changedPosition >= 0) changedPosition else null
//                )
//            )

    }

    fun onTaxChange(taxToUpdate: TaxDetails) {
        _orderTaxListState.update { taxList ->
            taxList.map { tax ->
                if (tax.groupTaxId == taxToUpdate.groupTaxId) {
                    tax.copy(isTaxEnabled = !tax.isTaxEnabled)
                } else {
                    tax
                }
            }
        }
    }

    private val _cartState = MutableStateFlow<ReducedCartState?>(null)
    val cartState = _cartState.asStateFlow()
    private var lastUpdatedCartItems = listOf<ItemCartModel>()
    private var lastUpdatedTaxes = listOf<TaxDetails>()

    suspend fun observeCart(
        currentUiStateProvider: () -> CartUiState
    ): Flow<ReducedCartState> = withContext(Dispatchers.Default) {
        return@withContext combine(
            cartItemListState,
            orderTaxListState
        ) { items, taxes -> items to taxes }
            .distinctUntilChanged()
            .debounce(100)
            .mapLatest { (items, taxes) ->

                lastUpdatedCartItems = items
                lastUpdatedTaxes = taxes

                calculateReducedState(currentUiStateProvider)
            }
            .filterNotNull()
    }

    suspend fun calculateReducedState(
        currentUiStateProvider: () -> CartUiState
    ): ReducedCartState? = withContext(Dispatchers.Default) {

        val result = calculateCartUseCase(
            cartItems = lastUpdatedCartItems,
            taxList = lastUpdatedTaxes,
            uiState = currentUiStateProvider(),
            orderRepo = this@OrderRepo
        ) ?: return@withContext null

        cartReducer.reduce(
            currentState = currentUiStateProvider(),
            result = result,
            currentAllOrderDataFromRepo = currentAllOrderData
        ).also { reduced ->
            _cartState.value = reduced
            CalculateCartHelper.logCalculation(reduced.calculationResult)
        }
    }


    suspend fun getAllCategories(itemId: Int): List<BranchCateStep> {
        return withContext(Dispatchers.IO) {
            val branchStepRef: List<BranchStepRef> = branchStepRefDao.getBranchStepRef(itemId)
            val parentCategoryStepIds = branchStepRef.mapNotNull { it.categoryStepId }
            val branchCateSteps = branchCateStepDao.getBranchCateStep(parentCategoryStepIds)
            val sequenceMap =
                branchStepRef.associateBy({ it.categoryStepId }, { it.sequence ?: Int.MAX_VALUE })
            branchCateSteps.sortedBy { branchCateStep ->
                sequenceMap[branchCateStep.branchExtraIngredientCategoryStepsId] ?: Int.MAX_VALUE
            }
        }
    }

    suspend fun getAllParentItems(orderType: Int): List<BranchStepItem> =
        withContext(Dispatchers.IO) {
            branchStepItemDao.getBranchStepItemAll().map { item ->
                item.copy(
                    price = when (orderType) {
                        1 -> item.priceTakeaway ?: item.price
                        2 -> item.priceDelivery ?: item.price
                        else -> item.price
                    }
                )
            }
        }


    suspend fun getAllChildItems(
        orderType: Int, childCatId: Int, parentStepId: Int
    ): List<BranchStepPriceItem> = withContext(Dispatchers.IO) {
        branchStepPriceItemDao.getBranchStepPriceItem(childCatId, parentStepId, orderType)
    }

    fun onCounterEvent(item: ItemCartModel, event: CustomCounterEvent) {
        scope.launch {
            runCatching {
                var newQuality = 0
                var needToIncreaseQuantity: Boolean? = null
                when (event) {
                    CustomCounterEvent.Minus -> {
                        if (item.itemQty > 1) {
                            newQuality = item.itemQty - 1
                            needToIncreaseQuantity = false
                        }
                    }

                    CustomCounterEvent.Plus -> {
                        if (item.kotNumberId.isEmpty()) {
                            newQuality = item.itemQty + 1
                            needToIncreaseQuantity = true
                        }
                    }

                    CustomCounterEvent.Repeat -> {
                        newQuality = item.itemQty
                        needToIncreaseQuantity = null
                    }
                }
                insertOrUpdateInternal(
                    itemId = item.itemID,
                    localItemId = item.localGeneratedItemId,
                    cartItemIndex = item.itemIndex,
                    increaseQty = needToIncreaseQuantity,
                    isRepeat = event is CustomCounterEvent.Repeat,
                    newItemProvider = {
                        if (event is CustomCounterEvent.Repeat) {
                            val itemToUse = item.copy(
                                kotNumberId = ""
                            )
                            itemToUse.toItemCartModel(
                                itemIndex = (cartItems.lastOrNull()?.itemIndex ?: 0) + 1
                            )
                        } else {
                            item.copy(itemQty = newQuality)
                        }
                    })
                submitUpdatedCartItems()
            }.onFailure {
                it.printStackTrace()
            }
        }
    }

    fun onOrderVoidOrComplimentary(
        allOrderData: AllOrderData,
        isVoid: Boolean = true,
        reason: String? = null
    ) {
        scope.launch {
            val subToTal = allOrderData.orderItems.sumOf { it.totalItemPrice ?: 0.0 }

            val updatedOrder = if (isVoid) {
                allOrderData.copy(
                    orderTaxes = emptyList(),
                    orderNotes = reason,
                    paymentStatus = PaymentStatus.VOID.value,
                    packagingChargesValue = 0.0,
                    packagingTotalCharges = 0.0,
                    deliveryChargesValue = 0.0,
                    deliveryTotalCharges = 0.0,
                    subTotalBill = subToTal,
                    totalBill = subToTal,
                    totalDiscount = 0.0
                )
            } else {
                allOrderData.copy(
                    orderTaxes = emptyList(),
                    paymentStatus = PaymentStatus.COMPLIMENTARY.value,
                    packagingChargesValue = 0.0,
                    packagingTotalCharges = 0.0,
                    deliveryChargesValue = 0.0,
                    deliveryTotalCharges = 0.0,
                    subTotalBill = subToTal,
                    totalBill = 0.0,
                    totalDiscount = 0.0
                )
            }
            if (isVoid) {
                printVoidOrderKot(
                    orderType = OrderType.from(allOrderData.orderType),
                    allOrderData = updatedOrder
                )
            }
            storeAllOrderDataInDb(updatedOrder)
            eventManager.buildOrderEvent(updatedOrder)
        }
    }

    suspend fun printSingleItemVoidKot(
        orderType: OrderType,
        allOrderData: AllOrderData,
        itemCartModel: ItemCartModel
    ) {
        val updatedAllOrderData =
            allOrderData.copy(
                orderItems = listOf(itemCartModel.toOrderItemsItem())
            )
        printVoidKotInternal(
            orderType = orderType,
            kotPrintType = KotPrintType.VOID_ITEM,
            allOrderData = updatedAllOrderData
        )
    }

    suspend fun printVoidOrderKot(
        orderType: OrderType,
        allOrderData: AllOrderData
    ) {
        printVoidKotInternal(
            orderType = orderType,
            kotPrintType = KotPrintType.VOID_ORDER,
            allOrderData = allOrderData
        )
    }

    suspend fun printKotOnSend(
        kotPrinterList: List<PrinterDetail>,
        allOrderData: AllOrderData,
        newKotId: String,
        oldOrderItem: List<OrderItemsItem>

    ) {
        printingRepo.processMenuKotPrint(
            kotPrinterList = kotPrinterList,
            allOrderData = allOrderData.copy(),
            tempNewKotNo = newKotId,
            oldOrderItem = oldOrderItem,
            newOrderItem = emptyList(),
        )
    }


    private suspend fun printVoidKotInternal(
        orderType: OrderType,
        kotPrintType: KotPrintType,
        allOrderData: AllOrderData
    ) = withContext(Dispatchers.IO) {

        val kotSetting =
            myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)

        if (kotSetting?.isPrintCancelKot == "0") return@withContext

        val isConsolidated = kotSetting?.isConsolidateApplicable == "1"

        val printers = getKotPrinterListByOrderType(orderType.type.toString())

        printers.forEach { printer ->
            val ip = printer.ipAddress ?: return@forEach
            val printCount = printer.kotCount ?: 1

            repeat(printCount) {
                if (printer.isKotAllMenuAccess == "1") {
                    if (isConsolidated) {
                        // Handle full order cancellation
                        printingRepo.printKotTicket(
                            printerExtraData = printer.toPrinterExtraData(),
                            orderDetailsItem = allOrderData,
                            isAdded = kotPrintType.code,
                            isConsolidateKot = "",
                            currentPrinter = printer
                        )
                    } else {
                        val groupedOrderItems =
                            allOrderData.orderItems.filter { !it.kotNumberId.isNullOrEmpty() && it.isVoidItem >= 1 }
                                .groupBy { it.kotNumberId }.values.toList()
                        groupedOrderItems.forEach { kotOrderItems ->
                            val newFullOrder = allOrderData.copy(
                                orderItems = kotOrderItems
                            )
                            printingRepo.printKotTicket(
                                printerExtraData = printer.toPrinterExtraData(),
                                orderDetailsItem = newFullOrder,
                                isAdded = kotPrintType.code,
                                isConsolidateKot = "",
                                currentPrinter = printer
                            )
                        }
                    }

                } else {
                    //find item which is assign to current printer

                    val filteredItems =
                        filterVoidItemsByPrinter(allOrderData.orderItems, printer)

                    if (isConsolidated) {

                        if (filteredItems.isNotEmpty()) {
                            val updatedAllOrderData =
                                allOrderData.copy(orderItems = filteredItems)
                            printingRepo.printKotTicket(
                                printerExtraData = printer.toPrinterExtraData(),
                                orderDetailsItem = updatedAllOrderData,
                                isAdded = kotPrintType.code,
                                isConsolidateKot = "",
                                currentPrinter = printer
                            )
                        }
                    } else {
                        // Non-consolidated printing - group by kotNumberId
                        val groupedOrderItems =
                            filteredItems.filter { !it.kotNumberId.isNullOrEmpty() && it.isVoidItem >= 1 }
                                .groupBy { it.kotNumberId }.values.toList()
                        groupedOrderItems.forEach { kotOrderItems ->
                            val newFullOrder = allOrderData.copy(
                                orderItems = kotOrderItems
                            )
                            printingRepo.printKotTicket(
                                printerExtraData = printer.toPrinterExtraData(),
                                orderDetailsItem = newFullOrder,
                                isAdded = kotPrintType.code,
                                isConsolidateKot = "",
                                currentPrinter = printer
                            )
                        }
                    }

                }
            }
        }

    }

    suspend fun printKotOnKotFromPayment(
        kotPrinterList: List<PrinterDetail>,
        allOrderData: AllOrderData,
    ) = withContext(Dispatchers.IO) {
        printingRepo.processPaymentKotPrint(
            kotPrinterList = kotPrinterList,
            allOrderData = allOrderData,
        )
    }

    private fun filterVoidItemsByPrinter(
        items: List<OrderItemsItem>,
        printer: PrinterDetail
    ): List<OrderItemsItem> {
        val allowedItemIds =
            printer.kotItemIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet()
                ?: emptySet()
        val filteredOrderItemList =
            items.filter { it.itemId in allowedItemIds && it.isVoidItem >= 1 }

        return filteredOrderItemList
    }


    suspend fun handleInvoicePrinterList(
        fullOrderData: AllOrderData,
        seatNo: List<Int>? = null,
        printBySeat: Boolean? = null,
        combine: Boolean? = null
    ) = withContext(Dispatchers.IO) {
        if (allInvoicePrintersList.isEmpty()) return@withContext
//            invoicePrinter.run {
//                clear()
//                addAll(mInvoiceList)
//            }

        allInvoicePrintersList.forEach { printerDetail ->
            val printCount = printerDetail.invoiceCount ?: return@forEach

            repeat(printCount) {
//                updateInvoiceCountIfNeeded(printerDetail)
                val splitList =
                    fullOrderData?.splitOptionPayments.takeIf { !it.isNullOrEmpty() }
                        ?: emptyList()
                val invoiceSetting =
                    myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)
                val filteredSplitPayments = seatNo?.let {
                    splitList.filter { sop -> sop.seatItemId in it }
                } ?: splitList

                val isSeatPayment = splitList.firstOrNull()?.mSplitOptionId == 4
                //selectedPayOption == 1 // if selected item is split by seat
                if (invoiceSetting != null && invoiceSetting.isSeatInvoice == "1" && isSeatPayment) {
                    Logger.i("handleInvoicePrinterList :: If")
                    handleSeatBasedInvoice(
                        fullOrderData,
                        printerDetail,
                        seatNo,
                        printBySeat,
                        combine,
                        filteredSplitPayments
                    )
                } else {
                    Logger.i("handleInvoicePrinterList :: Else")
                    handleNonSeatInvoice(fullOrderData, printerDetail, seatNo)
                }

            }
        }

    }

    suspend fun handleSeatBasedInvoice(
        fullOrderData: AllOrderData,
        printerDetail: PrinterDetail,
        seatNo: List<Int>?,
        printBySeat: Boolean?,
        combine: Boolean?,
        filteredSplitPayments: List<SplitOptionPayments>
    ) = withContext(Dispatchers.IO) {
        val branchDetail = getBranchRoomDetail()
        val orderTypeString = Util.getOrderTypeBasedOnOrderMode(fullOrderData.orderType.toString())
        when {
            !seatNo.isNullOrEmpty() -> seatNo.forEach { seatId ->
                printSeatInvoice(fullOrderData, printerDetail, seatId, isCombine = false)
            }

            combine == true -> printInvoice(
                printerDetail,
                fullOrderData,
                branchDetail,
                orderTypeString,
                isCombineSeat = true,
                seatNo = null
            )

            filteredSplitPayments.isNotEmpty() && fullOrderData.paymentStatus == PaymentStatus.COMPLETED.value -> {
                if (printBySeat == true) {
                    filteredSplitPayments.groupBy { it.seatItemId }.forEach { (seatId, _) ->
                        if (seatId != null) {
                            printSeatInvoice(fullOrderData, printerDetail, seatId, isCombine = true)
                        }
                    }
                } else {
                    printInvoice(
                        printerDetail,
                        fullOrderData,
                        branchDetail,
                        orderTypeString,
                        isCombineSeat = true,
                        seatNo = null
                    )
                }
            }

            filteredSplitPayments.isNotEmpty() -> {
                if (seatNo == null && printBySeat == null) {
                    printInvoice(
                        printerDetail,
                        fullOrderData,
                        branchDetail,
                        orderTypeString,
                        isCombineSeat = true,
                        seatNo = null
                    )
                } else {
                    filteredSplitPayments.groupBy { it.seatItemId }.forEach { (seatId, payments) ->
//                    val shouldPrint = printBySeat == true || payments.all { it.availableAmount == 0.0 }
//                    if (shouldPrint) {
                        if (seatId != null) {
                            printSeatInvoice(
                                fullOrderData,
                                printerDetail,
                                seatId,
                                isCombine = false
                            )
                        }
//                    }
                    }
                }
            }

            else -> Logger.i("invoiceSetting.isSeatInvoice Else")
        }
    }

    suspend fun handleNonSeatInvoice(
        fullOrderData: AllOrderData,
        printerDetail: PrinterDetail,
        seatNo: List<Int>?
    ) = withContext(Dispatchers.IO) {
        val branchDetail = getBranchRoomDetail()
        val orderTypeString = Util.getOrderTypeBasedOnOrderMode(fullOrderData.orderType.toString())
        if (!seatNo.isNullOrEmpty() && seatNo.size > 1) {
            seatNo.forEach {

                printInvoice(
                    printerDetail,
                    fullOrderData,
                    branchDetail,
                    orderTypeString,
                    isCombineSeat = true,
                    seatNo = it.toString()
                )

            }
        } else {
            printInvoice(
                printerDetail,
                fullOrderData,
                branchDetail,
                orderTypeString,
                isCombineSeat = false,
                seatNo = null
            )

        }
    }

    suspend fun printSeatInvoice(
        fullOrderData: AllOrderData,
        printerDetail: PrinterDetail,
        seatId: Int,
        isCombine: Boolean
    ) {
        val filteredItems = fullOrderData.orderItems.filter {
            (it.guest ?: "0").toInt() == seatId
        }

        val seatOrder = fullOrderData!!.copy().apply {
            orderItems = filteredItems
            subTotalBill = filteredItems.sumOf {
                if (it.isVoidItem == 1 || it.isComplementary == 1) 0.0 else (it.totalItemPrice
                    ?: 0.0)
            }

            val packaging = filteredItems.sumOf { it.orderPackaging ?: 0.0 }
            val delivery = filteredItems.sumOf { it.orderDelivery ?: 0.0 }
            val discount = filteredItems.sumOf { it.orderDiscount ?: 0.0 }

            packagingChargesValue = packaging
            deliveryTotalCharges = delivery

            orderDiscount = fullOrderData.orderDiscount.map {
                OrderDiscountItem(localGenerateOrderDiscountId = it.localGenerateOrderDiscountId).apply {
                    finalDiscountAmount = discount
                    typeOfDiscount = it.typeOfDiscount
                    discountAmount = it.discountAmount
                }
            }

            orderTaxes = getTaxesForItems(orderItems, fullOrderData.orderTaxes).toMutableList()
            val totalTax = orderTaxes.sumOf { (it.taxAmount ?: 0.0) + it.dependentAmt }
            totalBill = (subTotalBill) - discount + totalTax + packaging + delivery
        }
        val branchDetail = getBranchRoomDetail()
        val orderTypeString = Util.getOrderTypeBasedOnOrderMode(fullOrderData.orderType.toString())
        printInvoice(
            printerDetail,
            seatOrder,
            branchDetail,
            orderTypeString,
            isCombineSeat = isCombine,
            seatNo = seatId.toString()
        )
    }

    suspend fun printInvoice(
        printerDetail: PrinterDetail,
        orderDetailsItem: AllOrderData,
        branchDetail: BranchDetail,
        orderType: String,
        isCombineSeat: Boolean = true,
        seatNo: String? = null,
    ) {
        printingRepo.printInvoice(
            printerDetail = printerDetail,
            orderDetailsItem = orderDetailsItem,
            branchDetail = branchDetail,
            orderType = orderType,
            isCombineSeat = isCombineSeat,
            seatNo = seatNo,
        )

    }

    suspend fun getBranchRoomDetail(): BranchDetail {
        return withContext(Dispatchers.IO) {
            branchDetailDao.getBranchDetail()
        }
    }

    suspend fun storeAllOrderDataInDb(allOrderData: AllOrderData) {
        orderCommonRepo.dbInsertUpdate(allOrderData)
    }

    fun getPaymentModeList(): Flow<List<PaymentDetails>> {
        return paymentDetailsDao.getPaymentDetailFlow()
    }

    fun storeOnlineTransactionOfflineTable(sessionId: String) {
        scope.launch {
            eventManager.storeOnlineTransactionOfflineTable(sessionId)
        }
    }

    suspend fun getOrderHistory(
        request: Map<String, Any>
    ): NetworkResponse<AppResponse<List<AllOrderData>>> {
        return apiService.getOrderHistory(request)
    }

    suspend fun insertSingleUser(userDetails: UserDetails) {
        return withContext(Dispatchers.IO) {
            userDao.insertsingleuser(userDetails)
        }
    }

    private var sendPresentationJob: Job? = null

    suspend fun setDataInOrderPresentation(model: OrderPresentationDisplayDetailsModel) =
        withContext(Dispatchers.IO) {
            sendPresentationJob?.cancel()

            sendPresentationJob = scope.launch {
                delay(300) // wait 1 second for possible newer action

//            Logger.i("OrderScreenRepo", "Sending data to customer facing screen: $model")

                if (myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE, "0"] == "1") {
                    val modelToPass = SendOrderDetailsModel(
                        myPrefs[MyPrefs.TERMINAL_ID, 0],
                        model
                    )

                    val eventString = GsonUtils.toJson(modelToPass)

                    tcpManager.sendEvent(
                        eventString,
                        MessageType.SEND_DATA_TO_CUSTOMER_FACING
                    )
                }
            }
        }

}