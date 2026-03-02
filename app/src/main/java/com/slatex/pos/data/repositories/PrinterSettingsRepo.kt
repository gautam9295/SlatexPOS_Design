package com.slatex.pos.data.repositories

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrinterSettingsRepo @Inject constructor(
    private val apiService: ApiService,
    private val myPrefs: MyPrefs,
    private val printerDetailDao: PrinterDetailDao
) {
    fun getAllPrinters(): Flow<List<PrinterDetail>> {
        return printerDetailDao.getAllPrinters()
    }


    suspend fun updatePrinterSetting(request: Map<String, Any>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.updatePrinterSetting(request)
    }

    suspend fun updatePrinterDetails(
        printerId: Int,
        invoicePrintType: String?,
        kotPrintType: String?,
        isCashdrawerPrint: String?,
        allowOrderType: String?
    ) {
        return withContext(Dispatchers.IO) {
            printerDetailDao.updatePrinterDetails(
                printerId,
                invoicePrintType,
                kotPrintType,
                isCashdrawerPrint,
                allowOrderType
            )
        }
    }


}
