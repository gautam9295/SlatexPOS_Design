package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface PrinterDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrinter(printerDetail: List<PrinterDetail>)
    @Query("SELECT * FROM printer_detail WHERE isActive = '1'")
    fun getAllPrinters(): Flow<List<PrinterDetail>>

    @Query("DELETE FROM printer_detail") // Change the table name accordingly
    suspend fun clearPrinter()

//    @Query("SELECT ipAddress FROM printer_detail WHERE isActive = '1' LIMIT 1")
    @Query("SELECT ipAddress FROM printer_detail")
    suspend fun getIpAddress(): String?

    @Query("SELECT modelName FROM printer_detail")
    suspend fun getModelName(): List<String>


    @Query("SELECT * FROM printer_detail WHERE isAcceptKot = '1' AND (allowOrderType LIKE '%' || :orderType || '%') AND kotPrintType IN (2, 3) ORDER BY kotPrintType ASC")
    suspend fun getKOTPrintList(orderType: Int): List<PrinterDetail>

    @Query("SELECT * FROM printer_detail WHERE isAcceptKot = '1' AND kotPrintType IN (2, 3) ORDER BY kotPrintType ASC")
    fun getKotPrinterListFlow(): Flow<List<PrinterDetail>>

    @Query("SELECT * FROM printer_detail WHERE isAcceptInvoice = '1' AND (:orderType = '' OR allowOrderType LIKE '%' || :orderType || '%') AND invoicePrintType IN (2, 3) ORDER BY invoicePrintType ASC")
    fun getInvoicePrinterListFlow(orderType: String): Flow<List<PrinterDetail>>

    @Query("SELECT * FROM printer_detail WHERE isAcceptInvoice = '1' AND invoicePrintType IN (2, 3) ORDER BY invoicePrintType ASC")
    fun getInvoicePrinterListFlow(): Flow<List<PrinterDetail>>

    @Query("SELECT * FROM printer_detail WHERE isAcceptInvoice = '1' AND (:orderType = '' OR allowOrderType LIKE '%' || :orderType || '%') AND invoicePrintType IN (2, 3) ORDER BY invoicePrintType ASC")
    suspend fun getInvoicePrintList(orderType: String): List<PrinterDetail>

    @Query("SELECT * FROM printer_detail WHERE isCashdrawerPrint = '1'")
    fun getCashDrawerPrinterListFlow(): Flow<List<PrinterDetail>>

    @Query("SELECT * FROM printer_detail WHERE isAcceptInvoice = '1' AND invoicePrintType IN (2, 3) ORDER BY invoicePrintType ASC")
    suspend fun getInvoiceGiftCardPrintList(): List<PrinterDetail>

    @Query("UPDATE printer_detail SET invoicePrintType = :invoicePrintType, kotPrintType = :kotPrintType WHERE printerId = :printerId")
    suspend fun updatePrinterTypes(printerId: Int, invoicePrintType: String, kotPrintType: String)

    @Query("UPDATE printer_detail SET ipAddress=:ipAddress WHERE printerType=:pType AND printerId=:printerId")
    fun updateUSBNativeWithId(ipAddress: String, pType: Int, printerId: Int)

    @Transaction
    @Query("SELECT * from printer_detail WHERE printerType=3")
    fun getEPSONUSBPrinters(): List<PrinterDetail>

    @Transaction
    @Query("SELECT * FROM printer_detail WHERE ipAddress=:ipAddress")
    fun getPrintByIpAddress(ipAddress: String): PrinterDetail?

    @Transaction
    @Query("SELECT COUNT(*) FROM printer_detail WHERE printerType = 3")
    fun getEPSONUSBPrintersCount(): Int


    @Query("UPDATE printer_detail SET ipAddress='' WHERE PrinterType=:pType AND printerId=:branchPrinterId")
    fun updateUSBNativeClear(pType: Int, branchPrinterId: Int)

    //@Query("UPDATE printer_detail SET invoicePrintType = :invoicePrintType, kotPrintType = :kotPrintType, isCashdrawerPrint = :isCashdrawerPrint, allowOrderType = :allowOrderType WHERE printerId = :printerId")
//    suspend fun updatePrinterDetails(printerId: Int, invoicePrintType: String, kotPrintType: String, isCashdrawerPrint:String, allowOrderType: String)
    @Query("UPDATE printer_detail SET invoicePrintType = COALESCE(:invoicePrintType, invoicePrintType),kotPrintType = COALESCE(:kotPrintType, kotPrintType),isCashdrawerPrint = COALESCE(:isCashdrawerPrint, isCashdrawerPrint),allowOrderType = COALESCE(:allowOrderType, allowOrderType)WHERE printerId = :printerId")
    suspend fun updatePrinterDetails(printerId: Int, invoicePrintType: String?, kotPrintType: String?, isCashdrawerPrint: String?, allowOrderType: String?)
}