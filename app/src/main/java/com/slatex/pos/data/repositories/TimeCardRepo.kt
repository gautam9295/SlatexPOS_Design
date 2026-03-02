package com.slatex.pos.data.repositories

import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.di.ApplicationScope
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.presentation.features.dashboard.settings.terminalsettings.TerminalSettingsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimeCardRepo @Inject constructor(
    @param:ApplicationScope private val appScope: CoroutineScope,
    private val branchDetailDao: BranchDetailDao,
    private val checkInCheckOutDao: CheckInCheckOutDao,
    private val breakInBreakOutDao: BreakInBreakOutDao,
    private var printerDetailDao: PrinterDetailDao,
    private var printingRepo: PrintingRepo,
) {
    /* -------------------- REPO SCOPE -------------------- */


    /* -------------------- CACHED STATE -------------------- */

    val invoicePrinters: StateFlow<List<PrinterDetail>> =
        printerDetailDao.getInvoicePrinterListFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val branchDetail: StateFlow<BranchDetail?> =
        branchDetailDao.getBranchDetailFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    fun getCheckInCheckOutFlow(employeeId: Int): Flow<CheckInCheckOut?> {
        return checkInCheckOutDao.getCheckedInObject(employeeId)
    }
    
    private val _breakInOutFlowList = MutableStateFlow(emptyList<BreakInBreakOut>())
    val breakInOutFlowList: StateFlow<List<BreakInBreakOut>> = _breakInOutFlowList
    
    suspend fun getBreakInBreakOutFlowList(employeeId: Int, sessionId: String) = withContext(Dispatchers.IO) {
         breakInBreakOutDao.getBreakInOutFlowList(employeeId, sessionId).collectLatest {
             _breakInOutFlowList.value = it
         }
    }
    
    fun getBreakInBreakOutFlow(employeeId: Int, sessionId: String): Flow<List<BreakInBreakOut>> {
        return breakInBreakOutDao.getBreakInOutFlowList(employeeId, sessionId)
    }


    suspend fun getEmployeeBreakStatus(employeeId: Int, sessionId: String?): Boolean {
        return if (!sessionId.isNullOrEmpty()) {
            breakInBreakOutDao.isEmployeeOnBreak(employeeId, sessionId)
        } else {
            false
        }
    }


    /* -------------------- PRINTING (SAFE SNAPSHOT) -------------------- */

    suspend fun print(
        printers: List<PrinterDetail>,
        branch: BranchDetail,
        checkInOutDate: String,
        empName: String,
        breakInOutList: List<BreakInBreakOut>
    ) = withContext(Dispatchers.IO) {
        printers.forEach { printer ->
            printInternal(
                printerDetail = printer,
                branchDetail = branch,
                empName = empName,
                checkInTime = checkInOutDate,
                checkOutTime = "0",
                breakList = breakInOutList
            )
        }
    }

    /* -------------------- INTERNAL -------------------- */

    private fun printInternal(
        printerDetail: PrinterDetail,
        branchDetail: BranchDetail,
        empName: String,
        checkInTime: String,
        checkOutTime: String,
        breakList: List<BreakInBreakOut>
    ) {
        printingRepo.printTimeCard(
            printerExtraData = printerDetail,
            branchDetail = branchDetail,
            empName = empName,
            checkInTime = checkInTime,
            checkOutTime = checkOutTime,
            checkInOutList = ArrayList(breakList)
        )
    }
}