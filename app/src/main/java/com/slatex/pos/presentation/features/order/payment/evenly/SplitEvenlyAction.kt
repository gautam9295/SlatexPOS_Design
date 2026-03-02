package com.slatex.pos.presentation.features.order.payment.evenly

import com.slatex.pos.domain.dto.response.order.SplitOptionPayments

sealed interface SplitEvenlyAction {
    data class Select(val item : SplitOptionPayments) : SplitEvenlyAction
    data object Combine : SplitEvenlyAction
    data object AddMore : SplitEvenlyAction
}