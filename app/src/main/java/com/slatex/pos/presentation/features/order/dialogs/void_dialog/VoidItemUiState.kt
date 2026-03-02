package com.slatex.pos.presentation.features.order.dialogs.void_dialog

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.sync.ReasonList
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.order.dialogs.discount_dialog.DiscountItemEvent

@Stable
data class VoidItemUiState(
    val reasons: List<ReasonList> = emptyList(),
    val selectedReason: ReasonList? = null,
    val otherReasonText: String = ""
) {
    val isOtherSelected: Boolean
        get() = selectedReason?.reasonName.equals("Other", true)

    val isSubmitEnabled: Boolean
        get() = selectedReason != null &&
                (!isOtherSelected || otherReasonText.isNotBlank())
}

sealed class VoidItemEvent {
    data class OnSubmit(val reasonList: ReasonList, val reason:String?) : VoidItemEvent()
}
