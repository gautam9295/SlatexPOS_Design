package com.slatex.pos.data.repositories.print


import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.room.dao.FailedPrinterDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.domain.dto.print.FailedPrinterModel
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FailPrintRepo @Inject constructor(
    private val failedPrinterDao: FailedPrinterDao,
    private val orderItemsDao: OrderItemsDao,
    private val orderDetailsDao: OrderDetailsDao,
    private val printJobDao: PrintJobDao

) {
    suspend fun getFailPrinterList(): Flow<List<PrintJobEntity>> {
        return withContext(Dispatchers.IO) {
            printJobDao.getAllPrintListByStatus(PrintJobStatus.FAILED)
        }
    }

    suspend fun getFailPrinterDeleted(failedPrinterID: Int) {
        return withContext(Dispatchers.IO) {
            failedPrinterDao.deleteFailedPrinter(failedPrinterID)
        }
    }

    suspend fun deletedAllFailedPrint() {
        return withContext(Dispatchers.IO) {
            printJobDao.deleteFailedJobs()
        }
    }

    suspend fun retryAllFailedPrints() {
        withContext(Dispatchers.IO) {
            printJobDao.retryFailedJobs(PrintJobStatus.FAILED,PrintJobStatus.PENDING)
        }
    }

    suspend fun updatePrintJobStatus(processingJob: PrintJobEntity) {
        withContext(Dispatchers.IO) {
            printJobDao.updateJob(processingJob.id,processingJob.status)

        }
    }

    suspend fun deletePrintJobById(id: Long) {
        withContext(Dispatchers.IO) {
            printJobDao.deleteJobById(id)
        }
    }


    suspend fun updateKotDetails(orderItemRoomId: String, kotPrintCount: Int, kotNumberId: String) {
        return withContext(Dispatchers.IO) {
            orderItemsDao.updateKotDetails(orderItemRoomId, kotPrintCount, kotNumberId)
        }
    }

    suspend fun updateInvoiceCount(sessionId: String, invoicePtintCount: Int) {
        return withContext(Dispatchers.IO) {
            orderDetailsDao.updateInvoiceCount(sessionId, invoicePtintCount)
        }
    }

    fun insertFailedPrinter(failedPrinterModel: FailedPrinterModel) {
        CoroutineScope(Dispatchers.IO).launch {
            failedPrinterDao.insertFailedPrinter(failedPrinterModel)
            Logger.i("insertFailedPrinter done.....")
        }
    }
}