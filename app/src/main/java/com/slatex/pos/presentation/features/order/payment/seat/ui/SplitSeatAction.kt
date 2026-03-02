package com.slatex.pos.presentation.features.order.payment.seat.ui

import com.slatex.pos.domain.dto.response.order.SplitOptionPayments

sealed interface SplitSeatAction {
    data class Select(val item : SplitOptionPayments) : SplitSeatAction
    data object SeatBtn : SplitSeatAction
}