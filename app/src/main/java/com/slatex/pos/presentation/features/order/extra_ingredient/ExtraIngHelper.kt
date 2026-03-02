package com.slatex.pos.presentation.features.order.extra_ingredient

import com.google.gson.Gson
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.BranchCateStep
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.ItemSizeList
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.ItemCategoryWithIng
import com.slatex.pos.domain.order.models.cart.ItemExtraModel
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ChildCategoryUi
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.CurrentCategorySection
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ParentCategoryUi
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ParentItemUi

object ExtraIngHelper {

    fun updateSelectionOnParentItemClick(
        items: List<ParentItemUi>,
        clickedItem: BranchStepItem,
        isMultiSelection: Boolean,
        quantityDelta: Int?
    ): List<ParentItemUi> {

        val clickedIndex = items.indexOfFirst {
            it.item.branchExtraIngredientCategoryStepsId ==
                    clickedItem.branchExtraIngredientCategoryStepsId &&
                    it.item.branchExtraIngredientCategoryStepsItem ==
                    clickedItem.branchExtraIngredientCategoryStepsItem
        }

        if (clickedIndex == -1) return items

        if (isMultiSelection) {
            return items.mapIndexed { index, parentItem ->
                if (index == clickedIndex) {
                    quantityDelta?.let {
                        parentItem.copy(
                            item = parentItem.item.copy(
                                quantity = it
                            )
                        )
                    } ?: run {
                        parentItem.copy(
                            item = parentItem.item.copy(
                                isSelected = !parentItem.item.isSelected
                            )
                        )
                    }
                } else parentItem
            }
        }

        return items.mapIndexed { index, parentItem ->
            quantityDelta?.let {
                if (index == clickedIndex){
                    parentItem.copy(
                        item = parentItem.item.copy(
                            quantity = it
                        )
                    )
                } else {
                    parentItem
                }
            } ?: run {
                parentItem.copy(
                    item = parentItem.item.copy(
                        isSelected =
                            if (index == clickedIndex)
                                !parentItem.item.isSelected
                            else false
                    )
                )
            }

        }
    }

    fun updateSelectionOnChildItemClick(
        items: List<BranchStepPriceItem>,
        clickedItem: BranchStepPriceItem,
        isMultiSelection: Boolean,
        quantityDelta: Int?
    ): List<BranchStepPriceItem> {
        val clickedIndex = items.indexOfFirst {
            it.branchExtraIngredientPriceForParentItem ==
                    clickedItem.branchExtraIngredientPriceForParentItem
        }

        if (clickedIndex == -1) return items

        if (isMultiSelection) {
            return items.mapIndexed { index, childItem ->
                if (index == clickedIndex) {
                    quantityDelta?.let {
                        childItem.copy(
                            quantity = it
                        )
                    } ?: run {
                        childItem.copy(
                            isSelected = !childItem.isSelected
                        )
                    }
                } else childItem
            }
        }

        return items.mapIndexed { index, childItem ->
            quantityDelta?.let {
                childItem.copy(
                    quantity = it
                )
            } ?: run {
                childItem.copy(
                    isSelected = if (index == clickedIndex) !childItem.isSelected else false

                )
            }

        }
    }

    fun expandOnlySelectedParent(
        list: List<ParentCategoryUi>,
        parentId: Int
    ): List<ParentCategoryUi> =
        list.map {
            it.copy(
                isExpanded =
                    it.parentData.branchExtraIngredientCategoryStepsId == parentId
            )
        }

    fun updateParentItemSelection(
        parentList: List<ParentCategoryUi>,
        clickedItem: BranchStepItem,
        currentParent: CurrentCategorySection?,
        quantityDelta: Int? // +1 or -1
    ): Pair<List<ParentCategoryUi>, ParentCategoryUi?> {

        var updatedParent: ParentCategoryUi? = null

        val updatedList =
            parentList.map { parentUi ->

                val isMulti = parentUi.parentData.multiSelectionOrSingleSelection == "2"

                val updatedItems =
                    updateSelectionOnParentItemClick(
                        parentUi.parentItems,
                        clickedItem,
                        isMulti,
                        quantityDelta
                    )

                val updatedUi =
                    parentUi.copy(
                        parentItems = updatedItems,
                        isExpanded = parentUi.parentItems != updatedItems
                    )

                if (
                    currentParent is CurrentCategorySection.Parent &&
                    parentUi.parentData.branchExtraIngredientCategoryStepsId ==
                    currentParent.parentCategoryUi?.parentData?.branchExtraIngredientCategoryStepsId
                ) {
                    updatedParent = updatedUi
                }

                updatedUi
            }

        return updatedList to updatedParent
    }

    data class ChildToggleResult(
        val updatedParents: List<ParentCategoryUi>,
        val updatedSection: CurrentCategorySection
    )

    fun toggleChildItem(
        parentList: List<ParentCategoryUi>,
        clickedItem: BranchStepPriceItem,
        currentSection: CurrentCategorySection,
        quantityDelta: Int? // +1 or -1
    ): ChildToggleResult {

        var updatedParent: ParentCategoryUi? = null
        var updatedChild: ChildCategoryUi? = null

        val updatedParents =
            parentList.map { parentUi ->

                val updatedItems =
                    parentUi.parentItems.map { parentItem ->

                        if (
                            parentItem.item.branchExtraIngredientCategoryStepsItem ==
                            clickedItem.extraIngredientCategoryStepId
                        ) {
                            parentItem.copy(
                                childCategories =
                                    parentItem.childCategories.map { childCat ->

                                        val updatedChildTemp =
                                            if (
                                                childCat.category?.branchExtraIngredientCategoryStepsId ==
                                                clickedItem.extraIngredientParentCategoryStepId
                                            ) {
                                                val isMulti = childCat.category?.multiSelectionOrSingleSelection == "2"
                                                val updateChildItems = updateSelectionOnChildItemClick(
                                                    childCat.items,
                                                    clickedItem,
                                                    isMulti,
                                                    quantityDelta
                                                )

                                                childCat.copy(
                                                    items = updateChildItems.toMutableList()
                                                )
                                            } else childCat

                                        if (
                                            currentSection is CurrentCategorySection.Child &&
                                            childCat.category?.branchExtraIngredientCategoryStepsId ==
                                            currentSection.childCategoryUi?.category?.branchExtraIngredientCategoryStepsId
                                        ) {
                                            updatedChild = updatedChildTemp
                                        }

                                        updatedChildTemp
                                    }
                            )
                        } else parentItem
                    }

                val updatedUi =
                    parentUi.copy(
                        parentItems = updatedItems,
                        isExpanded = true
                    )

                if (
                    currentSection is CurrentCategorySection.Parent &&
                    parentUi.parentData.branchExtraIngredientCategoryStepsId ==
                    currentSection.parentCategoryUi?.parentData?.branchExtraIngredientCategoryStepsId
                ) {
                    updatedParent = updatedUi
                }

                updatedUi
            }

        val section =
            when (currentSection) {
                is CurrentCategorySection.Parent ->
                    CurrentCategorySection.Parent(updatedParent)

                is CurrentCategorySection.Child ->
                    CurrentCategorySection.Child(updatedChild)

                else -> currentSection
            }

        return ChildToggleResult(updatedParents, section)
    }

    fun setSelectionInSizeList(
        sizeList: List<ItemSizeList>,
        itemCartModelToUse: ItemCartModel
    ): List<ItemSizeList> {
        val selectedSizeIds = itemCartModelToUse.itemExtra.map { it.branchItemSizeId }.toSet()
        return sizeList.map { size -> size.copy(isSelected = size.branchItemSizeId in selectedSizeIds) }
    }


    private fun ItemCartModel.getItemsByCategory(isChild: Boolean): List<ItemExtraModel> {
        return itemExtra
            .filter { it.isChildCategory == isChild }
            .flatMap { it.extraIngredientList }
    }

    fun applyDefaultsFromCart(
        hierarchy: List<ParentCategoryUi>,
        cart: ItemCartModel
    ) {
        val parentItems = cart.getItemsByCategory(false)
        val childItems = cart.getItemsByCategory(true)

        hierarchy.forEach { parentCat ->
            parentCat.parentItems.forEach { parentItemUi ->

                val extraParent = parentItems.find {
                    it.branchExtraIngredientCategoryStepsItemId ==
                            parentItemUi.item.branchExtraIngredientCategoryStepsItem &&
                            it.stepId == parentItemUi.item.branchExtraIngredientCategoryStepsId
                }
                if (extraParent != null) {
                    parentItemUi.item.isSelected = true
                    parentItemUi.item.quantity = extraParent.extraQty
                } else {
                    parentItemUi.item.isSelected = false
                }
                parentItemUi.childCategories.forEach { childCatUi ->
                    childCatUi.items.forEach { childItem ->

                        val extraItem = childItems.find {
                            it.childStepId == childItem.extraIngredientParentCategoryStepId &&
                                    it.branchExtraIngredientPriceForParentItemId == childItem.branchExtraIngredientPriceForParentItem
                        }
                        if (extraItem != null) {
                            childItem.isSelected = true
                            childItem.quantity = extraItem.extraQty
                        } else {
                            childItem.isSelected = false
                        }
                    }
                }
            }
        }
        Logger.i("parentItems ==> ${Gson().toJson(parentItems)}")
        Logger.i("childItems ==> ${Gson().toJson(childItems)}")
        Logger.i("hierarchy ==> ${Gson().toJson(hierarchy)}")
    }


    fun updateItemCartForSize(
        itemCartModel: ItemCartModel,
        selectedSize: ItemSizeList
    ): ItemCartModel {

        val updatedExtraItems = itemCartModel.itemExtra.map { extra ->

            if (extra.branchItemSizeId > 0) {

                val itemExtraModel = ItemExtraModel().apply {
                    branchItemSizeId = selectedSize.branchItemSizeId ?: 0
                    price = selectedSize.price ?: 0.0
                    stepName = "Size"
                    extraIngredientParentName = selectedSize.name.orEmpty()
                    isPriceApplicable = 1
                }

                extra.copy(
                    branchItemSizeId = selectedSize.branchItemSizeId ?: 0,
                    childStepId = 0,
                    stepId = 0,
                    extraIngredientList = listOf(itemExtraModel)
                )

            } else {
                extra
            }
        }

        return itemCartModel.copy(
            itemExtra = updatedExtraItems
        )
    }

//    fun updateItemCartForParentItem(
//        itemCartModel: ItemCartModel,
//        parentItem: BranchStepItem,
//        parentCategory: BranchCateStep
//    ): ItemCartModel {
//
//        var parentCategoryFound = false
//
//        val updatedExtraItems = itemCartModel.itemExtra.mapNotNull { itemCategoryWithIng ->
//
//            if (itemCategoryWithIng.stepId != parentItem.branchExtraIngredientCategoryStepsId) {
//                return@mapNotNull itemCategoryWithIng
//            }
//
//            parentCategoryFound = true
//
//            val existingList = itemCategoryWithIng.extraIngredientList
//
//            val isAlreadySelected = existingList.any {
//                it.branchExtraIngredientCategoryStepsItemId ==
//                        parentItem.branchExtraIngredientCategoryStepsItem
//            }
//
//            val updatedList =
//                if (isAlreadySelected) {
//                    // 🔴 Toggle OFF
//                    existingList.filterNot {
//                        it.branchExtraIngredientCategoryStepsItemId ==
//                                parentItem.branchExtraIngredientCategoryStepsItem
//                    }
//                } else {
//                    // 🟢 Single selection → replace with new
//                    listOf(createParentExtraItem(parentItem))
//                }
//
//            if (updatedList.isEmpty()) {
//                null
//            } else {
//                itemCategoryWithIng.copy(
//                    extraIngredientList = updatedList
//                )
//            }
//        }.toMutableList()
//
//        // 🆕 Parent category NOT present → add new ItemCategoryWithIng
//        if (!parentCategoryFound) {
//            updatedExtraItems.add(
//                ItemCategoryWithIng(
//                    stepId = parentCategory.branchExtraIngredientCategoryStepsId,
//                    stepName = parentCategory.displayName.toText(),
//                    childStepId = 0,
//                    childStepName = "",
//                    isChildCategory = false,
//                    branchItemSizeId = 0,
//                    extraIngredientList = listOf(createParentExtraItem(parentItem))
//                )
//            )
//        }
//
//        return itemCartModel.copy(
//            itemExtra = updatedExtraItems
//        )
//    }

    private fun createParentExtraItem(
        parentCategory: BranchCateStep,
        parentItem: BranchStepItem
    ): ItemExtraModel {
        return ItemExtraModel().apply {
            stepId = parentCategory.branchExtraIngredientCategoryStepsId
            stepName = parentCategory.displayName.toString()
            childStepId = 0
            childStepName = ""
            branchExtraIngredientCategoryStepsItemId =
                parentItem.branchExtraIngredientCategoryStepsItem
            extraIngredientParentName = parentItem.extraIngredientName ?: ""
            branchExtraIngredientPriceForParentItemId = 0
            extraIngredientName = ""
            isChild = false
            price =
                if (parentItem.isPriceApplicable == "1") if (parentItem.isPriceCalculate) (parentItem.price
                    ?: 0.0) * (parentItem.quantity - parentItem.freeQty) else 0.0 else 0.0
            isPriceApplicable = parentItem.isPriceApplicable?.toIntOrNull() ?: 0
            isQuantityApplicable = parentItem.isQuantityApplicable ?: ""
            extraQty = parentItem.quantity
            quantityPrice =
                if (parentItem.isPriceApplicable == "1" && parentItem.isPriceCalculate) (parentItem.price
                    ?: 0.0) else 0.0
        }
    }

    private fun createChildExtraItem(
        parentCategory: BranchCateStep,
        parentItem: BranchStepItem,
        childCategory: BranchCateStep,
        childItem: BranchStepPriceItem
    ): ItemExtraModel {
        return ItemExtraModel().apply {
            stepId = parentCategory.branchExtraIngredientCategoryStepsId
            stepName = parentCategory.displayName.toText()
            childStepId = childCategory.branchExtraIngredientCategoryStepsId
            childStepName = childCategory.displayName ?: ""
            extraIngredientParentName = ""
            branchExtraIngredientCategoryStepsItemId =
                parentItem.branchExtraIngredientCategoryStepsItem
            branchExtraIngredientPriceForParentItemId =
                childItem.branchExtraIngredientPriceForParentItem ?: 0
            extraIngredientName = childItem.extraIngredientName ?: ""
            quantityPrice =
                if (childItem.isPriceApplicable == "1") (childItem.price ?: 0.0) else 0.0
            price = if (childItem.isPriceApplicable == "1") ((childItem.price
                ?: 0.0) * (childItem.quantity - childItem.freeQty)) else 0.0
            isPriceApplicable = childItem.isPriceApplicable?.toInt() ?: 0
            isQuantityApplicable = childItem.isQuantityApplicable ?: ""
            extraQty = childItem.quantity
            isChild = true
        }
    }


    fun ItemCartModel.updateFromHierarchy(
        parentCategoryUiList: List<ParentCategoryUi>,
        sizeList: List<ItemSizeList>
    ): ItemCartModel {
        val newItemCatWithIngList = mutableListOf<ItemCategoryWithIng>()

        sizeList.firstOrNull { it.isSelected }?.let { sizeList ->

            val itemExtraModel = ItemExtraModel().apply {
                branchItemSizeId = sizeList.branchItemSizeId ?: 0
                price = sizeList.price ?: 0.0
//                quantityPrice = sizeList.price ?: 0.0
                stepName = "Size"
                extraIngredientParentName = sizeList.name.orEmpty()
                isPriceApplicable = 1
            }

            newItemCatWithIngList.add(
                ItemCategoryWithIng(
                    stepId = 0,
                    stepName = "Size",
                    childStepId = 0,
                    childStepName = "",
                    isChildCategory = false,
                    branchItemSizeId = sizeList.branchItemSizeId ?: 0,
                    extraIngredientList = listOf(itemExtraModel) //this is just because parent item are always single selection
                )
            )
        }


        val selectedParentCategoryUiList = parentCategoryUiList.filter { parentCategoryUi ->
            parentCategoryUi.parentItems.any { it.item.isSelected }
        }

        selectedParentCategoryUiList.forEach { parentCategoryUi ->
            val selectedParentItemUIList =
                parentCategoryUi.parentItems.filter { it.item.isSelected }
            if (selectedParentItemUIList.isNotEmpty()) {
                val sortedItems = selectedParentItemUIList.sortedBy { it.item.price }

                var remainingFreeByCategory = parentCategoryUi.parentData.maxFreeItem ?: 0

                val parentExtraIngModelList = sortedItems.map { parentItemUi ->

                    val item = parentItemUi.item

                    if (parentCategoryUi.parentData.isMaxFreeItemLevel == "1") {
                        applyFreeLogic(item, item.maxFreeItem ?: 0)
                    } else {
                        remainingFreeByCategory =
                            applyFreeLogic(item, remainingFreeByCategory)
                    }
                    val extraParent = this.itemExtra.find {
                        it.stepId == item.branchExtraIngredientCategoryStepsItem
                    }
                    if (extraParent != null) {
                        item.quantity = 1
                    }

                    createParentExtraItem(parentCategoryUi.parentData, item)
                }

                newItemCatWithIngList += ItemCategoryWithIng(
                    stepId = parentCategoryUi.parentData.branchExtraIngredientCategoryStepsId,
                    stepName = parentCategoryUi.parentData.displayName.toText(),
                    childStepId = 0,
                    childStepName = "",
                    isChildCategory = false,
                    branchItemSizeId = 0,
                    extraIngredientList = parentExtraIngModelList
                )

                selectedParentItemUIList.forEach { parentItemUi ->
                    val selectedChildCategoryUiList =
                        parentItemUi.childCategories.filter { it.category != null && it.items.any { item -> item.isSelected } }
                    if (selectedChildCategoryUiList.isNotEmpty()) {
                        selectedChildCategoryUiList.forEach { childCategoryUi ->
                            val childExtraIngList = mutableListOf<ItemExtraModel>()
                            val selectedChildItems = childCategoryUi.items.filter { it.isSelected }
                            var remainingFreeByChildCategory = childCategoryUi.category?.maxFreeItem ?: 0

                            selectedChildItems.forEach { childItem ->

                                val item = childItem

                                if (childCategoryUi.category?.isMaxFreeItemLevel == "1") {
                                    applyFreeLogic(item, item.maxFreeItem ?: 0)
                                } else {
                                    remainingFreeByChildCategory =
                                        applyFreeLogic(item, remainingFreeByChildCategory)
                                }
//                                val extraChild = this.itemExtra.find {
//                                    it.stepId == childItem.branchExtraIngredientPriceForParentItem &&
//                                            it.childStepId == childItem.branchExtraIngredientPriceForParentItem
//                                }
//                                if (extraChild != null) {
//                                    item.quantity = 1
//                                }


                                childExtraIngList.add(
                                    createChildExtraItem(
                                        parentCategoryUi.parentData,
                                        parentItemUi.item,
                                        childCategoryUi.category!!,
                                        item
                                    )
                                )
                            }
                            newItemCatWithIngList.add(
                                ItemCategoryWithIng(
                                    stepId = parentCategoryUi.parentData.branchExtraIngredientCategoryStepsId,
                                    stepName = parentCategoryUi.parentData.displayName.toText(),
                                    childStepId = childCategoryUi.category?.branchExtraIngredientCategoryStepsId ?: 0,
                                    childStepName = childCategoryUi.category?.displayName.toText(),
                                    isChildCategory = true,
                                    branchItemSizeId = 0,
                                    extraIngredientList = childExtraIngList
                                )
                            )
                        }
                    }
                }
            }
        }
        var extraPrice = 0.0
        newItemCatWithIngList.forEach {
            extraPrice += it.extraIngredientList.sumOf { it.price }
        }

        val totalPrice = (this.itemPrice + extraPrice) * this.itemQty

        return copy(
            totalPrice = totalPrice,
            totalWithExtraPrice = totalPrice,
            itemExtra = newItemCatWithIngList
        )
    }

    private fun applyFreeLogic(
        item: BranchStepItem,
        remaining: Int
    ): Int {
        return when {
            remaining <= 0 -> {
                item.freeQty = 0
                item.isPriceCalculate = true
                remaining
            }

            item.quantity <= remaining -> {
                item.freeQty = item.quantity
                item.isPriceCalculate = false
                remaining - item.quantity
            }

            else -> {
                item.freeQty = remaining
                item.isPriceCalculate = true
                0
            }
        }
    }

    private fun applyFreeLogic(
        item: BranchStepPriceItem,
        remaining: Int
    ): Int {
        return when {
            remaining <= 0 -> {
                item.freeQty = 0
                item.isPriceApplicable = "1"
                remaining
            }

            item.quantity <= remaining -> {
                item.freeQty = item.quantity
                item.isPriceApplicable = "0"
                remaining - item.quantity
            }

            else -> {
                item.freeQty = remaining
                item.isPriceApplicable = "1"
                0
            }
        }
    }

}
