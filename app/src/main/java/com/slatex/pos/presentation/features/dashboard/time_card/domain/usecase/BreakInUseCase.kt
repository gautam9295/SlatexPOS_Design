package com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.features.dashboard.time_card.domain.BreakInBreakOutBuilder
import javax.inject.Inject

class BreakInUseCase @Inject constructor(
    private val authRepo: AuthRepo,
    private val prefs: MyPrefs
) {
    suspend operator fun invoke(
        emp: EmpList,
        checkIn: CheckInCheckOut
    ): List<BreakInBreakOut> {

        val existing = authRepo.getBreakInOutByEmpId(
            emp.employeeId,
            checkIn.clockInOutSessionId
        )

        val breakIn = BreakInBreakOutBuilder.buildBreakIn(
            employeeId = emp.employeeId,
            clockInOutSessionId = checkIn.clockInOutSessionId,
            terminalId = prefs[MyPrefs.TERMINAL_ID, 0],
            approvedByEmployeeId = prefs[MyPrefs.C_EMPLOYEE_ID, 0]
        )

        authRepo.insertBreakIn(breakIn)

        val updatedList = existing + breakIn
        authRepo.offlineStore(checkIn, updatedList)

        return updatedList
    }
}
