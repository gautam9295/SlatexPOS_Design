package com.slatex.pos.data.repositories

import com.slatex.pos.core.utils.extensions.toCashDrawerHistory
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.CashDrawerDao
import com.slatex.pos.data.local.room.dao.PaymentDetailsDao
import com.slatex.pos.data.local.room.dao.TenderPriceDetailsDao
import com.slatex.pos.data.repositories.catch_store.AppCacheStore
import com.slatex.pos.domain.dto.print.CashDrawerPrintModel
import com.slatex.pos.domain.dto.print.DeletePrintModel
import com.slatex.pos.domain.dto.print.RefundPrintModel
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CashVaultRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val tenderPriceDetailsDao: TenderPriceDetailsDao,
    private val cashDrawerDao: CashDrawerDao,
    private val allOrderDataDao: AllOrderDataDao,
    private val cache: AppCacheStore,
    private val printingRepo: PrintingRepo,
    private val branchDetailDao: BranchDetailDao,
    private val paymentDetailsDao: PaymentDetailsDao
) {


     val cashDrawerPrinters: List<PrinterDetail>
        get() = cache.cashDrawerPrinters.value

    fun observeTenderPriceDetails(): Flow<List<TenderPriceDetail>> {
        return tenderPriceDetailsDao.observeTenderPriceDetails()
    }

    fun getCashDrawerListData(sessionId: String): Flow<List<CashDrawerDetails>> {
        return cashDrawerDao.getCashDrawer(sessionId)
    }

    fun getCashDrawerHistoryFromCashDrawerSessionId(cashDrawerSessionId: String): Flow<List<CashDrawerHistory>> {
        val ordersFlow =
            allOrderDataDao.getAllOrderDataByCashDrawerSessionId(cashDrawerSessionId)
        val historyFlow = cashDrawerDao.getCashDrawerHistoryListBySessionId(cashDrawerSessionId)

        return combine(
            ordersFlow,
            historyFlow
        ) { orders, history ->
            val branchCashDrawerId = myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID, 0]
            val paymentDetails: List<CashDrawerHistory> =
                orders.asSequence()
                    .flatMap { order ->
                        order.orderPaymentDetails
                            .asSequence()
                            .filter { it.cashDrawerSessionId == cashDrawerSessionId }
                            .map { it.toCashDrawerHistory(order, 0) }
                    }
                    .toList()
            // merge / sort if needed
            (paymentDetails + history)
        }
    }

    fun insertCashDrawer(cashDrawerDetails: CashDrawerDetails) {
        cashDrawerDao.insertCashDrawerEntry(cashDrawerDetails)
    }

    suspend fun insertCashDrawerHistory(cashDrawerHistory: CashDrawerHistory): Long{
        return cashDrawerDao.insertCashInEntry(cashDrawerHistory)
    }

    suspend fun getBranchRoomDetail(): BranchDetail {
        return withContext(Dispatchers.IO) {
            branchDetailDao.getBranchDetail()
        }
    }

    suspend fun printCashDrawerData(
        printerDetail: PrinterDetail,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        totalTrans: String? = null,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>
    ) = withContext(Dispatchers.IO) {
        printingRepo.printCashDrawerData(
            printerDetail = printerDetail,
            branchDetail = branchDetail,
            openBy = openBy,
            openDate = openDate,
            balanceList = balanceList,
            totalTrans = totalTrans,
            cashDrawerPrintModel = cashDrawerPrintModel
        )
    }


    suspend fun printCashierData(
        printerDetail: PrinterDetail,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>,
        refundPrintModel: ArrayList<RefundPrintModel>,
        deletePrintModel: ArrayList<DeletePrintModel>,
        transactionHistoryList: ArrayList<CashDrawerHistory>,
        differentBalance: Double,
        countClosingBalance: Double
    ) = withContext(Dispatchers.IO) {
        printingRepo.printCashierData(
            printerDetail = printerDetail,
            branchDetail = branchDetail,
            openBy = openBy,
            openDate = openDate,
            balanceList = balanceList,
            cashDrawerPrintModel = cashDrawerPrintModel,
            refundPrintModel = refundPrintModel,
            deletePrintModel = deletePrintModel,
            transactionHistoryList = transactionHistoryList,
            differentBalance = differentBalance,
            countClosingBalance = countClosingBalance,
        )
    }

    suspend fun getPaymentDetailsRefName(): List<PaymentDetails> {
        return withContext(Dispatchers.IO) {
            paymentDetailsDao.getPaymentDetailsRefName()
        }
    }
}
