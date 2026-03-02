package com.slatex.pos.data.managers


import com.slatex.pos.core.utils.Util.getOrderTypeBasedOnOrderMode
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toRefundItem
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.PrintingRepo
import com.slatex.pos.data.repositories.catch_store.AppCacheStore
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.UpdateOrderEvent
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebsiteOrderManager @Inject constructor(
    private val myPrefs: MyPrefs,
    private val apiService: ApiService,
    private val allOrderDataDao: AllOrderDataDao,
    private val cache: AppCacheStore,
    private var printingRepo: PrintingRepo,
    private val branchDetailDao: BranchDetailDao,
    private val eventManager: EventManager
) {
    val allKotPrintersList: List<PrinterDetail>
        get() = cache.kotPrinters.value

    val allInvoicePrintersList: List<PrinterDetail>
        get() = cache.invoicePrinters.value

    fun updateAllOrderData(allOrderData: AllOrderData) {
        return allOrderDataDao.updateAllOrderData(allOrderData)
    }

    suspend fun handleAcceptOrder(allOrderData: AllOrderData) = withContext(Dispatchers.IO) {
        allOrderData.isAcceptOrder = "1"
        allOrderData.employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        updateAllOrderData(allOrderData)
        EventBusCustom.post(
            tag = EventType.ORDER_UPDATED_EVENT,
            event = UpdateOrderEvent(
                sessionId = allOrderData.sessionId,
                terminalId = (allOrderData.terminalId ?: 0).toString(),
                allOrderData = allOrderData
            )
        )
        allOrderData.let { allOrderData ->
            val kotSetting = myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)
            val kotPrintOnOrderTime = kotSetting?.isFutureOrderKotType == "0"
            val websiteOrderAutoAccept = myPrefs[MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER, "0"] == "1"

            val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)
            val invoiceAutoPrint = invoiceSetting?.isAutoInvoicePrint == "1"
            val orderTypeString = getOrderTypeBasedOnOrderMode(allOrderData.orderType.toString())
            val filteredKotPrintList = allKotPrintersList.filter { printer ->
                printer.allowOrderType?.contains(allOrderData.orderType.toString()) == true
            }
            if (kotPrintOnOrderTime && filteredKotPrintList.isNotEmpty()) {
                printingRepo.processPaymentKotPrint(filteredKotPrintList, allOrderData)
            }

            if (invoiceAutoPrint && !websiteOrderAutoAccept) {
                allInvoicePrintersList.takeIf { it.isNotEmpty() }?.let {
                    printingRepo.printNormalInvoice(
                        printerList = it,
                        allOrderData = allOrderData,
                        branchDetail = getBranchRoomDetail(),
                        orderTypeString = orderTypeString
                    )
                }
            }
        }
        eventManager.buildOrderEvent(allOrderData)

    }

    suspend fun handleRejectOrder(allOrderData: AllOrderData) = withContext(Dispatchers.IO) {
        // refund flow
        val originalPayment = allOrderData.orderPaymentDetails.firstOrNull() ?: return@withContext
        val updatedPayments = updateRefundValue(
            transactionSession = originalPayment.transactionSession,
            refundAmount = originalPayment.amount ?: 0.0,
            refundTips = originalPayment.tipsAmount ?: 0.0,
            isDelete = false,
            orderPaymentDetailList = allOrderData.orderPaymentDetails
        )
        val refundPayment = originalPayment.toRefundItem(
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            refundReason = "Website Order Reject"
        )
        allOrderDataDao.updatePaymentDetailList(
            allOrderData.sessionId,
            updatedPayments + refundPayment
        )
        // reject flow
        allOrderData.isAcceptOrder = "2"
        allOrderData.paymentStatus = PaymentStatus.REFUNDED.value
        updateAllOrderData(allOrderData)
        EventBusCustom.post(
            tag = EventType.ORDER_UPDATED_EVENT,
            event = UpdateOrderEvent(
                sessionId = allOrderData.sessionId,
                terminalId = (allOrderData.terminalId ?: 0).toString(),
                allOrderData = allOrderData
            )
        )
        eventManager.buildOrderEvent(allOrderData)
    }

    suspend fun getBranchRoomDetail(): BranchDetail {
        return withContext(Dispatchers.IO) {
            branchDetailDao.getBranchDetail()
        }
    }

    suspend fun paymentRefund(request: Map<String, Any>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.paymentRefund(request)
    }

    fun updateRefundValue(
        transactionSession: String,
        refundAmount: Double,
        refundTips: Double,
        isDelete: Boolean,
        orderPaymentDetailList: List<OrderPaymentDetailsItem>
    ): List<OrderPaymentDetailsItem> {

        return orderPaymentDetailList.map { item ->
            if (item.transactionSession != transactionSession) return@map item

            if (isDelete) {
                item.copy(
                    deletedAmount = (item.deletedAmount + refundAmount).roundOff(),
                    deletedTips = (item.deletedTips + refundTips).roundOff()
                )
            } else {
                item.copy(
                    refundedAmount = ((item.refundedAmount ?: 0.0) + refundAmount).roundOff(),
                    refundedTips = ((item.refundedTips ?: 0.0) + refundTips).roundOff()
                )
            }
        }
    }
}