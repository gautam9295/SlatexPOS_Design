package com.slatex.pos.presentation.features.order.extra_ingredient.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.ItemSizeList
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.layout.EqualHeightLazyGrid
import com.slatex.pos.presentation.features.base.BaseScreen
import com.slatex.pos.presentation.features.order.extra_ingredient.ExtraIngViewModel
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.LightBrown
import com.slatex.pos.theme.Orange
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.orderCardRefundedStatusColour

@Composable
fun ExtraIngScreen(
    viewModel: ExtraIngViewModel = hiltViewModel(),
    orderType: OrderType,
    menuItem: ItemListItem?,
    itemCartModel: ItemCartModel?,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadAllData(menuItem, itemCartModel, orderType.type)
        viewModel.extraIngEvents.collect { event ->
            when (event) {
                is ExtraIngEvent.NavigateBackToMenu -> {
                    if (event.itemCartModel != null) {
                        onBack()
                    } else {
                        onBack()
                    }
                }
            }
        }
    }

    BaseScreen(
        viewModel = viewModel
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(Constants.APP_SPLIT_PRIMARY)
                    .fillMaxHeight()
                    .background(AppBgWhite)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CommonAppBar(
                        itemCartModel?.itemName?.toText() ?: menuItem?.itemName.toText(),
                        onBack
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .fillMaxWidth()
                    ) {
                        // Category List
                        ParentListSection(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            currentCategorySection = uiState.currentCategorySection,
                            sizeList = uiState.sizeList,
                            expandableList = uiState.parentCategoryUiList,
                            onSizeClick = viewModel::onSizeParentClick,
                            onParentClick = viewModel::onParentClick,
                            onChildClick = viewModel::onChildClick
                        )
                        // Items List
                        ItemsSection(
                            modifier = Modifier
                                .weight(2f)
                                .fillMaxHeight()
                                .padding(horizontal = AppDimens.padding6),
                            currentItemSection = uiState.currentItemSection,
                            sizeList = uiState.sizeList,
                            parentItems = if (uiState.currentCategorySection is CurrentCategorySection.Parent) {
                                (uiState.currentCategorySection as CurrentCategorySection.Parent).parentCategoryUi?.parentItems
                                    ?: emptyList()
                            } else {
                                emptyList()
                            },
                            childItems = if (uiState.currentCategorySection is CurrentCategorySection.Child) {
                                (uiState.currentCategorySection as CurrentCategorySection.Child).childCategoryUi?.items
                                    ?: emptyList()
                            } else {
                                emptyList()
                            },
                            onSizeItemClick = viewModel::onSizeItemClick,
                            onParentItemClickAndCountUpdate = { updatedItem, quantity ->
                                viewModel.onParentItemClick(updatedItem, quantity)
//                                if (uiState.currentCategorySection is CurrentCategorySection.Parent) {
//                                    (uiState.currentCategorySection as CurrentCategorySection.Parent).parentCategoryUi?.let { parentCategoryUi ->
//                                        viewModel.onParentItemClick(updatedItem, quanity)
//                                    }
//                                }
                            },
                            onChildItemClickAndCountUpdate = viewModel::onChildItemClick
                        )
                    }
                }
            }
            SingleItemCartSection(
                modifier = Modifier
                    .weight(Constants.APP_SPLIT_SECONDARY)
                    .fillMaxHeight(),
                item = uiState.itemCartModel,
                onCancelClick = onBack,
                onSaveClick = { viewModel.onSaveClick(itemCartModel == null) },
                onCounterEvent = viewModel::onCounterEvent
            )
        }

    }
    if (uiState.showAlertDialogWithData.showDialog) {
        CustomAlertDialog(
            title = uiState.showAlertDialogWithData.title,
            body = uiState.showAlertDialogWithData.subTitle,
            positiveButtonText = "Okay",
            negativeButtonText = "",
            onDismiss = {
                viewModel.dismissAlertDialog()
            },
            positiveCallback = {
                viewModel.dismissAlertDialog()
            }
        )
    }

}


@Composable
fun ParentListSection(
    modifier: Modifier = Modifier,
    currentCategorySection: CurrentCategorySection,
    sizeList: List<ItemSizeList>,
    expandableList: List<ParentCategoryUi>,
    onSizeClick: () -> Unit,
    onParentClick: (ParentCategoryUi) -> Unit,
    onChildClick: (ChildCategoryUi) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
    ) {
        if (sizeList.isNotEmpty()) {
            item {
                ParentItemBox(
                    modifier = Modifier.padding(horizontal = AppDimens.padding6),
                    title = "Size",
                    bgColor = if (currentCategorySection is CurrentCategorySection.Size) orderCardRefundedStatusColour else AppDarkBlue,
                    contentColor = Color.White,
                    isRequired = true,
                    isExpanded = false,
                    onClick = onSizeClick
                )
            }
        }

        items(
            expandableList,
            key = { it.parentData.branchExtraIngredientCategoryStepsId }) { item ->
            ExpandableListItem(
                modifier = Modifier.padding(horizontal = AppDimens.padding6),
                currentCategorySection = currentCategorySection,
                item = item,
                onParentClick = onParentClick,
                onChildClick = onChildClick
            )
        }
    }
}

@Composable
fun ItemsSection(
    modifier: Modifier = Modifier,
    currentItemSection: CurrentItemSection,
    sizeList: List<ItemSizeList>,
    parentItems: List<ParentItemUi>,
    childItems: List<BranchStepPriceItem>,
    onSizeItemClick: (ItemSizeList) -> Unit,
    onParentItemClickAndCountUpdate: (BranchStepItem, Int?) -> Unit,
    onChildItemClickAndCountUpdate: (BranchStepPriceItem, Int?) -> Unit,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (currentItemSection) {
            CurrentItemSection.SIZE -> {
                if (sizeList.isNotEmpty()) {
                    EqualHeightLazyGrid(
                        items = sizeList,
                        columns = 3,
                        horizontalSpacing = AppDimens.padding6,
                        verticalSpacing = AppDimens.padding6
                    ) { item, modifier ->

                        ExtraIngItemForSize(
                            modifier = modifier,
                            item = item,
                            onItemClick = {
                                onSizeItemClick(item)
                            }
                        )
                    }
                }
            }

            CurrentItemSection.PARENT -> {
                if (parentItems.isNotEmpty()) {
                    EqualHeightLazyGrid(
                        items = parentItems,
                        columns = 3,
                        horizontalSpacing = AppDimens.padding6,
                        verticalSpacing = AppDimens.padding6
                    ) { item, modifier ->

                        ExtraIngItemForParentCategory(
                            modifier = modifier,
                            item = item,
                            onItemClick = {
                                onParentItemClickAndCountUpdate(it, null)
                            },
                            onItemCountUpdate = {
                                onParentItemClickAndCountUpdate(item.item, it)
                            }
                        )
                    }
                }
            }

            CurrentItemSection.CHILD -> {
                if (childItems.isNotEmpty()) {
                    EqualHeightLazyGrid(
                        items = childItems,
                        columns = 3,
                        horizontalSpacing = AppDimens.padding6,
                        verticalSpacing = AppDimens.padding6,
                        key = {
                            "${(it.branchExtraIngredientPriceForParentItem ?: 0)}_${(it.extraIngredientCategoryStepId ?: 0)}_${(it.extraIngredientParentCategoryStepId ?: 0)}"
                        }
                    ) { item, modifier ->

                        ExtraIngItem(
                            modifier = modifier,
                            item = item,
                            onItemClick = {
                                onChildItemClickAndCountUpdate(item, null)
                            },
                            onItemCountUpdate = {
                                onChildItemClickAndCountUpdate(item, it)
                            }
                        )
                    }
                }
            }

            CurrentItemSection.NOTHING -> {}
        }

    }
}

@Composable
fun ExpandableListItem(
    modifier: Modifier = Modifier,
    currentCategorySection: CurrentCategorySection,
    item: ParentCategoryUi,
    onParentClick: (ParentCategoryUi) -> Unit,
    onChildClick: (ChildCategoryUi) -> Unit,
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        // 🔹 Header
        item.parentData?.let { parent ->


            val isSelected = currentCategorySection is CurrentCategorySection.Parent &&
                    currentCategorySection.parentCategoryUi?.parentData?.branchExtraIngredientCategoryStepsId == parent.branchExtraIngredientCategoryStepsId

            ParentItemBox(
                modifier = Modifier,
                title = parent.displayName.toText(),
                bgColor = if (isSelected) orderCardRefundedStatusColour else AppDarkBlue,
                contentColor = Color.White,
                isRequired = parent.isMandetory == "1",
                isExpanded = item.isExpanded,
                onClick = {
                    onParentClick(item)
                }
            )
        }

        // 🔹 Content
        val selectedPatentItem = item.parentItems.find { it.item.isSelected }

        if (selectedPatentItem != null && item.isExpanded) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                selectedPatentItem.childCategories.forEach { uiItem ->

                    val isSelected = currentCategorySection is CurrentCategorySection.Child &&
                            currentCategorySection.childCategoryUi?.category?.branchExtraIngredientCategoryStepsId == uiItem.category?.branchExtraIngredientCategoryStepsId

                    ParentItemBox(
                        modifier = Modifier.padding(top = AppDimens.padding10),
                        bgColor = if (isSelected) Orange else LightBrown,
                        contentColor = PrimaryLight,
                        title = uiItem.category?.displayName.toText(),
                        isRequired = uiItem.category?.isMandetory == "1",
                        isExpanded = item.isExpanded,
                        onClick = {
                            uiItem.category?.let {
                                onChildClick(uiItem)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ParentItemBox(
    title: String,
    bgColor: Color = AppDarkBlue,
    contentColor: Color = Color.White,
    isRequired: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = bgColor,
                shape = RoundedCornerShape(AppDimens.radius6)
            )
            .clickable { onClick() }
            .padding(AppDimens.padding10),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Title → takes remaining space
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
        )

        // Required badge → wrap content
        if (isRequired) {
            Spacer(modifier = Modifier.width(AppDimens.padding3))

            Box(
                modifier = Modifier
                    .background(
                        color = contentColor,
                        shape = RoundedCornerShape(AppDimens.radius6)
                    )
                    .padding(horizontal = AppDimens.padding10, vertical = AppDimens.padding3)
            ) {
                Text(
                    text = "required",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = bgColor,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(AppDimens.padding3))

        // Arrow icon → fixed width
        Icon(
            imageVector = if (isExpanded)
                Icons.Default.KeyboardArrowDown
            else
                Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = contentColor
        )
    }

}
