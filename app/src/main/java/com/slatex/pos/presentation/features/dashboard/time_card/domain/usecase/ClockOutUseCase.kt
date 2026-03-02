package com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.features.dashboard.time_card.domain.CheckInCheckOutBuilder
import javax.inject.Inject

class ClockOutUseCase @Inject constructor(
    private val authRepo: AuthRepo,
    private val prefs: MyPrefs
) {
    suspend operator fun invoke(
        emp: EmpList,
        old: CheckInCheckOut
    ) {
        val updated = CheckInCheckOutBuilder.buildCheckOut(
            old = old,
            employeeId = emp.employeeId,
            terminalId = prefs[MyPrefs.TERMINAL_ID, 0],
            approvedByEmployeeId = prefs[MyPrefs.C_EMPLOYEE_ID, 0]
        )

        val breaks = authRepo.getBreakInOutByEmpId(
            emp.employeeId,
            updated.clockInOutSessionId
        )

        authRepo.checkOutEmployee(updated)
        authRepo.offlineStore(updated, breaks)
    }
}
