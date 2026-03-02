package com.slatex.pos.presentation.features.order.extra_ingredient.ui

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.sync.BranchCateStep
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.ItemSizeList
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom


@Stable
data class ExtraIngUiState(
    val showAlertDialogWithData: IngAlertDialogDto = IngAlertDialogDto(),
    val parentCategoryUiList: List<ParentCategoryUi> = emptyList(),
    val sizeList: List<ItemSizeList> = emptyList(),
    val currentCategorySection: CurrentCategorySection = CurrentCategorySection.Size,
    val currentItemSection: CurrentItemSection = CurrentItemSection.NOTHING,
    val itemCartModel: ItemCartModel = ItemCartModel()
)

sealed class ExtraIngEvent {
    data class NavigateBackToMenu(val itemCartModel: ItemCartModel?) : ExtraIngEvent()
}

@Stable
data class ParentCategoryUi(
    val parentData: BranchCateStep,
    val parentItems: List<ParentItemUi>,
    var isExpanded: Boolean = true,
)

@Stable
data class ParentItemUi(
    val item: BranchStepItem,
    val childCategories: List<ChildCategoryUi>
)

@Stable
data class ChildCategoryUi(
    val category: BranchCateStep?, // null = no child category
    val items: MutableList<BranchStepPriceItem> = mutableListOf()
)

enum class CurrentItemSection {
    NOTHING, SIZE, PARENT, CHILD
}

sealed class CurrentCategorySection {
    data object Size : CurrentCategorySection()
    data class Parent(val parentCategoryUi: ParentCategoryUi?) : CurrentCategorySection()
    data class Child(val childCategoryUi: ChildCategoryUi?) : CurrentCategorySection()
}

@Stable
data class IngAlertDialogDto(
    val showDialog: Boolean = false,
    val title: String = "Selection Required",
    val subTitle: String = ""
)