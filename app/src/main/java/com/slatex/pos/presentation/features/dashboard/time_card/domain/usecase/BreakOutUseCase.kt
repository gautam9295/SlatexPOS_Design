package com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.features.dashboard.time_card.domain.BreakInBreakOutBuilder
import javax.inject.Inject

class BreakOutUseCase @Inject constructor(
    private val authRepo: AuthRepo,
    private val prefs: MyPrefs
) {
    suspend operator fun invoke(
        emp: EmpList,
        checkIn: CheckInCheckOut,
        activeBreak: BreakInBreakOut
    ): List<BreakInBreakOut> {

        val updatedBreak = BreakInBreakOutBuilder.buildBreakOut(
            old = activeBreak,
            employeeId = emp.employeeId,
            terminalId = prefs[MyPrefs.TERMINAL_ID, 0],
            approvedByEmployeeId = prefs[MyPrefs.C_EMPLOYEE_ID, 0]
        )

        authRepo.breakOutEmployee(updatedBreak)

        val updatedList = authRepo.getBreakInOutByEmpId(
            emp.employeeId,
            checkIn.clockInOutSessionId
        )

        authRepo.offlineStore(checkIn, updatedList)

        return updatedList
    }
}
