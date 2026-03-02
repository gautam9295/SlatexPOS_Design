package com.slatex.pos.presentation.features.dashboard.time_card

import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList

data class TimeCardUiState(
    val isPinViewVisible: Boolean = true,
    val terminalId: String = "",
    val totalHrs: String = "00:00:00",
    val empDetails: EmpList? = null,
    val isClockIn: Boolean = false,
    val isBreakIn: Boolean = false,
    val checkInCheckOut: CheckInCheckOut? = null,
    val breakInBreakOutList: List<BreakInBreakOut> = emptyList()
)
sealed interface TimeCardEvent {
    data object ClockIn : TimeCardEvent
    data object ClockOut : TimeCardEvent
    data object BreakIn : TimeCardEvent
    data object BreakOut : TimeCardEvent
}
