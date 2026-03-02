package com.slatex.pos.presentation.features.order.dialogs.open_item_dialog

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.sync.CourseList

@Stable
data class OpenItemUiState(
    val courseList: List<CourseList> = emptyList(),
    val selectedCourseIndex: Int = 0,
    val itemName: String = "",
    val priceText: String = "0.00",
    val description: String = "",
    val showPricePopup: Boolean = false
) {

    val isAddEnabled: Boolean
        get() =
            itemName.isNotBlank() &&
                    priceText.toDoubleOrNull()?.let { it >= 0.0 } == true
}

sealed class OpenItemEvent {
    data class OnSubmit(val item: OpenItemResult) : OpenItemEvent()
}


