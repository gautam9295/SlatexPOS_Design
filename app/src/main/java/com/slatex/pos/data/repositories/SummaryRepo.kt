package com.slatex.pos.data.repositories

import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.catch_store.AppCacheStore
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import com.slatex.pos.domain.dto.response.summary.SummaryResponse
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepo @Inject constructor(
    private val apiService: ApiService,
    private val cache: AppCacheStore,
    private val printingRepo: PrintingRepo
) {
    val allInvoicePrintersList: List<PrinterDetail>
        get() = cache.invoicePrinters.value

    suspend fun getSummary(request: Map<String, Any>): NetworkResponse<AppResponse<SummaryResponse>> {
        return apiService.getSummary(request)
    }

    suspend fun printData(
        printerExtraData: PrinterDetail,
        summaryTitle: String,
        summarySelectedDate: String,
        allSummary: List<SummaryItem>
    ) = withContext(Dispatchers.IO){
        printingRepo.printSummary(
            printerExtraData = printerExtraData,
            summaryTitle = summaryTitle,
            summarySelectedDate = summarySelectedDate,
            allSummary = allSummary
        )
    }
}
