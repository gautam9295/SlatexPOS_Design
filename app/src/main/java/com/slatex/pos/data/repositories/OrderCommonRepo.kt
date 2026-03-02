package com.slatex.pos.data.repositories

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.toBase64
import com.slatex.pos.core.utils.extensions.toBitmap
import com.slatex.pos.core.utils.extensions.toIntNumber
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderDiscountDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.OrderItemsStepDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.local.room.dao.OrderPaymentDetailsDao
import com.slatex.pos.data.local.room.dao.OrderTaxesDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.local.room.dao.SplitOptionPaymentDao
import com.slatex.pos.data.local.room.dao.UserDao
import com.slatex.pos.data.managers.TableUpdateManager
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.local_sync.OrderActionSyncModel
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem
import com.slatex.pos.domain.dto.response.order.OrderResponse
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.dto.response.sync.UserDetails
import com.slatex.pos.domain.order.enums.ActionType
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.enums.TableOptions
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderCommonRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val apiService: ApiService,
    private val orderDetailsDao: OrderDetailsDao,
    private val splitOptionPaymentDao: SplitOptionPaymentDao,
    private val orderDiscountDao: OrderDiscountDao,
    private val orderItemsDao: OrderItemsDao,
    private val orderItemsStepDao: OrderItemsStepDao,
    private val orderPaymentDetailsDao: OrderPaymentDetailsDao,
    private val orderTaxesDao: OrderTaxesDao,
    private val canvasItemDao: CanvasItemDao,
    private val orderModeDao: OrderModeDao,
    private val orderTypeDao: OrderTypeDao,
    private val allOrderDataDao: AllOrderDataDao,
    private val tableUpdateManager: TableUpdateManager,
    private val tcpManager: TcpManager,
    private val userDao : UserDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    // region Api
    suspend fun getOrderList(
        request: Map<String, String>
    ): NetworkResponse<AppResponse<List<AllOrderData>>> {
        return apiService.getOrderList(request)
    }

    suspend fun generateTicketInvoice(
        unGenerateTicketOrders: List<AllOrderData>
    ) = withContext(Dispatchers.IO) {

        if (!isOnline(MyApp.appContext)) return@withContext

        val employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        val restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0]

        val sessionIds = unGenerateTicketOrders.map { it.sessionId }

        if (sessionIds.isEmpty()) {
            Logger.e("generateTicketInvoice :: No valid sessionIds")
            return@withContext
        }

        val requestJson =
            sessionIds.joinToString(prefix = "[\"", postfix = "\"]", separator = "\",\"")

        val request = RequestParameters.generateTicketInvoice(
            employeeId.toText(),
            restaurantId.toText(),
            requestJson
        )

        when (val response = apiService.generateTicketInvoice(request)) {

            is NetworkResponse.Success -> {
                if (response.data.status == 1) {

                    val results = response.data.result.orEmpty()

                    if (results.isEmpty()) {
                        Logger.e("generateTicketInvoice :: Empty result from server")
                        return@withContext
                    }

                    results.forEach { item ->
                        val sId = item.sessionId
                        val invoiceNo = item.invoiceNo?.toString()

                        if (sId.isNullOrBlank() || invoiceNo.isNullOrBlank()) {
                            Logger.e("Invalid item from server: $item")
                            return@forEach
                        }

                        val rows = allOrderDataDao.updateInvoiceNumber(invoiceNo, sId)

                        Logger.d("Invoice Update => sessionId=$sId invoiceNo=$invoiceNo rows=$rows")

                        if (rows == 0) {
                            Logger.e("❌ No row updated for sessionId=$sId")
                        } else {
                            sendInvoiceSyncEvent(sId, invoiceNo)
                        }
                    }

                } else {
                    Logger.e("generateTicketInvoice :: API Error :: ${response.data.message}")
                }
            }

            is NetworkResponse.Error -> {
                Logger.e("generateTicketInvoice :: Network Error :: ${response.error.message}")
            }
        }
    }


    private suspend fun sendInvoiceSyncEvent(sessionId: String, invoiceNo: String) {

        val actionModel = OrderActionSyncModel(
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            sessionId = sessionId,
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            timestamp = getCurrentTimestamp(),
            orderActionJson = "",
            mOfflineSyncTypeId = 1,
            mSyncType = ActionType.ORDER_INVOICE.id,
            isSync = "0",
            orderValue = invoiceNo
        )

        val eventString = Gson().toJson(actionModel)
        tcpManager.sendEvent(eventString, MessageType.NEW_INVOICE_ID)
    }


    //endregion

    //region Room

    //region Order
    suspend fun saveAllOrderDataList(list: List<AllOrderData>) = withContext(Dispatchers.IO) {
        if (list.isEmpty()) return@withContext
        try {
            allOrderDataDao.insertAllOrderDataList(list)
        } catch (e: Exception) {
            Logger.e("saveAllOrderDataList ==> ${e.message}")
        }
    }

    suspend fun saveOrders(response: OrderResponse?) = withContext(Dispatchers.IO) {
        if (response == null) return@withContext
        try {
            if (!response.orderDetails.isNullOrEmpty()) {
                Logger.i("Order List Json::- ${Gson().toJson(response.orderDetails)}")
                response.orderDetails.forEach {
                    orderDetailsDao.insertSingleOrderDetail(it)
                }

                response.orderDetails.forEach { singleOrder ->
                    val listType = object : TypeToken<List<SplitOptionPayments>>() {}.type
                    val json = singleOrder.splitOptionPayments
                    if (!json.isNullOrEmpty()) {
                        try {
                            val list: List<SplitOptionPayments> = Gson().fromJson(json, listType)
                            val filtered = list.filter { it.splitOptionPaymentRoomId != 0 }
                            if (filtered.isNotEmpty()) {
                                splitOptionPaymentDao.insertSplitOptionPaymentList(filtered)
                            }
                        } catch (e: Exception) {
                            Logger.e(e.message ?: "")
                        }
                    }
                }
            }

            if (!response.orderItems.isNullOrEmpty()) {
                orderItemsDao.insertOrderItem(response.orderItems)
            }
            if (!response.orderItemsStep.isNullOrEmpty()) {
                orderItemsStepDao.insertOrderItemStep(response.orderItemsStep)
            }
            if (!response.orderDiscount.isNullOrEmpty()) {
                orderDiscountDao.insertOrderDiscount(response.orderDiscount)
            }
            if (!response.orderTaxes.isNullOrEmpty()) {
                orderTaxesDao.insertOrderPaymentTax(response.orderTaxes)
            }
            if (!response.orderPaymentDetails.isNullOrEmpty()) {
                orderPaymentDetailsDao.insertPaymentDetail(response.orderPaymentDetails)
            }
        } catch (e: Exception) {
            Logger.e("saveOrders ==> ${e.message}")
        }
    }


    suspend fun setOldOrderCanvasBook() {

        val branchOrderModeValue = myPrefs[MyPrefs.TEST_ORDER, ""]
        val orderList = allOrderDataDao.getAllOrderDataByOrderType(OrderType.DINE_IN.type)
        val allCanvas = canvasItemDao.getAllCanvasList()

        fun updateCanvas(
            canvas: CanvasItem,
            isBooked: Boolean,
            tableOption: TableOptions,
            sessionId: String
        ) {
            canvas.isBooked = isBooked
            canvas.tableOption = tableOption.type.toText()
            canvas.sessionId = sessionId
            canvas.homeBitmap = canvas.toBitmap(MyApp.appContext).toBase64()
            canvasItemDao.updateItem(canvas)
        }

        if (orderList.isNotEmpty() && allCanvas.isNotEmpty()) {
            // Filter orders matching branch mode
            val fullListFilteredOrders =
                orderList.filter { it.isTestOrderMode == branchOrderModeValue }

            // Mark DINE_IN orders that are not fully paid as unbooked
            fullListFilteredOrders.filter {
                it.orderType?.toInt() == OrderType.DINE_IN.type &&
                        (it.paymentStatus != PaymentStatus.PLACED.value && it.paymentStatus != PaymentStatus.PARTIALLY_PAID.value)
            }.forEach { order ->
                canvasItemDao.getCanvasItemByOrderId(order.tableId!!)?.let { canvas ->
                    updateCanvas(canvas, false, TableOptions.ALL, order.sessionId!!)
                }
            }

            // Reset canvases not linked to any filtered order
            allCanvas.filter { canvas ->
                fullListFilteredOrders.none { it.tableId == canvas.tableNO }
            }.forEach { canvas ->
                updateCanvas(canvas, false, TableOptions.ALL, canvas.sessionId)
            }

            // Mark DINE_IN orders with PLACED or PARTIALLY_PAID as booked
            fullListFilteredOrders.filter {
                it.orderType?.toInt() == OrderType.DINE_IN.type &&
                        (it.paymentStatus == PaymentStatus.PLACED.value || it.paymentStatus == PaymentStatus.PARTIALLY_PAID.value)
            }.forEach { order ->
                canvasItemDao.getCanvasItemByOrderId(order.tableId!!)?.let { canvas ->
                    updateCanvas(canvas, true, TableOptions.OCCUPIED, order.sessionId!!)
                }
            }

        } else if (allCanvas.isNotEmpty()) {
            // No orders, reset all canvases
            allCanvas.forEach { canvas ->
                updateCanvas(canvas, false, TableOptions.ALL, canvas.sessionId)
            }
        }

    }

    suspend fun retrieveAllData(
        orderDetailsItem: OrderDetailsItem
    ): AllOrderData {
        return withContext(Dispatchers.IO) {
            // Retrieve all data
            val retrievedOrderDetails: OrderDetailsItem =
                orderDetailsDao.getBySessionId(orderDetailsItem.sessionId!!)!!


            val retrievedOrderItems = orderItemsDao.getItemData(orderDetailsItem.sessionId!!)
            val retrievedOrderItemsSteps =
                orderItemsStepDao.getOrderItemStep(orderDetailsItem.sessionId)
            val retrievedOrderPayment =
                orderPaymentDetailsDao.getOrderPayment(orderDetailsItem.sessionId)
            /* val orderTaxList = orderTaxesDao.getOrderPaymentTax(orderDetailsItem.sessionId)*/
            val retrievedOrderTaxes = orderTaxesDao.getOrderPaymentTax(orderDetailsItem.sessionId)
            val retrievedOrderDiscounts =
                orderDiscountDao.getOrderDiscount(orderDetailsItem.sessionId)
            val retrievedSplitOptionPayments =
                splitOptionPaymentDao.getSplitOptionPayments(orderDetailsItem.sessionId)
            Logger.d("retrieveAllData", "retrieveAllData: $retrievedOrderItems")

            val retrievedOrderJsonItems: List<OrderItemsItem> =
                retrievedOrderItems.map { orderItem ->
                    orderItem.copy(
                        orderItemsStep = null
                    )
                }

            val stepsGroupedByItemId: Map<String, List<OrderItemsStepItem>> =
                retrievedOrderItemsSteps.groupBy { it.localGenerateOrderItemId.toString() }

            // Map steps to their respective order items
            val mappedOrderItems = retrievedOrderJsonItems.map { item ->
                item.copy(
                    orderItemsStep = stepsGroupedByItemId[item.localGenerateOrderItemId]
                        ?: emptyList()
                )
            }

            AllOrderData(
//                order_detail_room_id = retrievedOrderDetails!!.orderDetailRoomId,
                invoicePrintCount = retrievedOrderDetails.invoicePrintCount,
                totalDiscount = retrievedOrderDetails.totalDiscount ?: 0.0,
                city = retrievedOrderDetails.city,
                restaurantId = retrievedOrderDetails.restaurantId ?: 0,
                userName = retrievedOrderDetails.userName,
                email = retrievedOrderDetails.email,
                tableId = retrievedOrderDetails.tableId,
                tableName = retrievedOrderDetails.tableName,
                subTotalBill = retrievedOrderDetails.subTotalBill ?: 0.0,
                totalBill = retrievedOrderDetails.totalBill ?: 0.0,
                totalOrderTax = retrievedOrderDetails.totalOrderTax ?: 0.0,
                cityName = retrievedOrderDetails.cityName,
                branchId = retrievedOrderDetails.branchId ?: 0,
                isTestOrderMode = retrievedOrderDetails.isTestOrderMode,
                isLaterOrder = retrievedOrderDetails.isLaterOrder,
                orderCollectionDatetime = retrievedOrderDetails.orderCollectionDatetime,
                ticketNo = retrievedOrderDetails.ticketNo,
                packagingChargesValue = retrievedOrderDetails.packagingChargesValue,
                userDeliveryLatitude = retrievedOrderDetails.userDeliveryLatitude,
                state = retrievedOrderDetails.state,
                landmark = retrievedOrderDetails.landmark,
                orderType = retrievedOrderDetails.orderType.toIntNumber(),
                mOrderModeId = retrievedOrderDetails.mOrderModeId ?: 1,
                mOrderModeName = retrievedOrderDetails.mOrderModeName ?: "POS",
                terminalId = retrievedOrderDetails.terminalId,
                pinCode = retrievedOrderDetails.pincode,
                authorizeEmployeeIdForComplementary = retrievedOrderDetails.authorizeEmployeeIdForComplementary,
                orderDateTime = retrievedOrderDetails.orderDateTime,
                orderStartTime = retrievedOrderDetails.orderStartTime,
                userDeliveryLongitude = retrievedOrderDetails.userDeliveryLongitude,
                deliveryChargesValue = retrievedOrderDetails.deliveryChargesValue,
                paymentStatus = retrievedOrderDetails.paymentStatus ?: 0,
                invoiceNo = retrievedOrderDetails.invoiceNo,
                isAcceptOrder = retrievedOrderDetails.isAcceptOrder,
                sessionId = retrievedOrderDetails.sessionId,
                customerNotes = retrievedOrderDetails.customerNotes,
                orderNotes = retrievedOrderDetails.orderNotes,
                authorizeEmployeeIdForForgiveTax = retrievedOrderDetails.authorizeEmployeeIdForForgiveTax,
                deliveryChargesAmountOrPercent = retrievedOrderDetails.deliveryChargesAmountOrPercent,
                street1 = retrievedOrderDetails.street1,
                userId = retrievedOrderDetails.userId,
                packagingChargesAmountOrPercent = retrievedOrderDetails.packagingChargesAmountOrPercent,
                isOrderForgiveTax = retrievedOrderDetails.isOrderForgiveTax,
                deliveryTotalCharges = retrievedOrderDetails.deliveryTotalCharges,
                employeeId = retrievedOrderDetails.employeeId ?: 0,
                street2 = retrievedOrderDetails.street2,
                roundOfBillAmount = retrievedOrderDetails.roundOfBillAmount ?: 0.0,
                packagingTotalCharges = retrievedOrderDetails.packagingTotalCharges,
                phoneNumber = retrievedOrderDetails.phoneNumber,
                orderPdfInvoiceName = retrievedOrderDetails.orderPdfInvoiceName,
                orderAcceptDateTime = retrievedOrderDetails.orderAcceptDateTime,
                orderId = retrievedOrderDetails.orderId,
                seatingCapacity = retrievedOrderDetails.seatingCapacity,
                isQuickOrder = retrievedOrderDetails.isQuickOrder,
                localGenerateOrderId = retrievedOrderDetails.generateOrderId,
                orderItems = mappedOrderItems,
                orderTaxes = retrievedOrderTaxes,
                orderDiscount = retrievedOrderDiscounts,
                orderPaymentDetails = retrievedOrderPayment,
                splitOptionPayments = retrievedSplitOptionPayments
            )
        }
    }

    suspend fun dbInsertUpdate(allOrderData: AllOrderData) {
        try {
            allOrderDataDao.insertAllOrderData(allOrderData)
            if (allOrderData.orderType == OrderType.DINE_IN.type) {
                tableUpdateManager.releaseTable(allOrderData)
                tableUpdateManager.bookTable(allOrderData)
            }
        } catch (e: Exception) {
            Logger.e("dbInsertUpdate :: ${e.message}")
        }

    }


    //endregion

    fun getAllowedOrderTypes(): Flow<List<OrderTypeList>> {
        return orderTypeDao.getOrderTypeFlowList()
    }

    fun getOrderModes(): Flow<List<OrderMode>> {
        return orderModeDao.getActiveOrderModeFlowList()
    }

    //endregion

    suspend fun getUserDetail(mobileNo: String): List<UserDetails> {
        return withContext(Dispatchers.IO) {
            userDao.getUser(mobileNo)
        }
    }


}