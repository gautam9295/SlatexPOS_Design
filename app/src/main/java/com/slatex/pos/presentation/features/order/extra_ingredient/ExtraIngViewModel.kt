package com.slatex.pos.presentation.features.order.extra_ingredient

import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.extensions.toItemCartModel
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.dto.response.sync.BranchCateStep
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.ItemSizeList
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.ItemExtraModel
import com.slatex.pos.navigation.ResultStore
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.presentation.features.base.BaseViewModel
import com.slatex.pos.presentation.features.order.extra_ingredient.ExtraIngHelper.updateFromHierarchy
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ChildCategoryUi
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.CurrentCategorySection
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.CurrentItemSection
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ExtraIngEvent
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ExtraIngUiState
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.IngAlertDialogDto
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ParentCategoryUi
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ParentItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.firstOrNull

@HiltViewModel
class ExtraIngViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val repo: OrderRepo
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ExtraIngUiState())
    val uiState = _uiState.asStateFlow()

    val sizesList = mutableListOf<ItemSizeList>()
    val allCategories = mutableListOf<BranchCateStep>()
    val allParentItems = mutableListOf<BranchStepItem>()

    fun loadAllData(
        menuItem: ItemListItem?,
        itemCartModel: ItemCartModel?,
        orderType: Int
    ) {
        viewModelScope.launch {

            /* ------------------ 1. Resolve Base Cart Model ------------------ */

            val baseItemCartModel = when {
                itemCartModel != null -> itemCartModel
                menuItem != null -> menuItem.toItemCartModel(0)
                else -> ItemCartModel()
            }

            val itemId = baseItemCartModel.itemID.takeIf { it != 0 }
                ?: menuItem?.itemId
                ?: 0

            /* ------------------ 2. Load Sizes (IO) ------------------ */

            val sizeList = withContext(Dispatchers.IO) {
                myPrefs.getList(
                    MyPrefs.item_size_list,
                    ItemSizeList::class.java
                )
                    ?.filter { it.itemId == itemId }
                    ?.map { size ->
                        size.copy(
                            price = when (orderType) {
                                1 -> size.priceTakeaway ?: size.price
                                2 -> size.priceDelivery ?: size.price
                                else -> size.price
                            }
                        )
                    }
                    ?: emptyList()
            }.let { sizes ->
                if (sizes.isEmpty()) emptyList()
                else {
                    ExtraIngHelper.setSelectionInSizeList(sizes, baseItemCartModel)
                        .toMutableList()
                        .apply {
                            if (none { it.isSelected }) first().isSelected = true
                        }
                }
            }

            /* ------------------ 3. Load DB Data (IO) ------------------ */

            val (parentItems, categories) = withContext(Dispatchers.IO) {
                repo.getAllParentItems(orderType) to
                        repo.getAllCategories(itemId)
            }

            /* ------------------ 4. Build Hierarchy ------------------ */

            val hierarchy = buildFullHierarchyInternal(
                itemCartModel = baseItemCartModel,
                categories = categories,
                parentItems = parentItems,
                orderType = orderType,
                hasItemDetails = itemCartModel != null
            )

            /* ------------------ 5. Update ItemCartModel ------------------ */

            val updatedItemCartModel =
                if (hierarchy.isNotEmpty() || sizeList.isNotEmpty())
                    baseItemCartModel.updateFromHierarchy(hierarchy, sizeList)
                else
                    baseItemCartModel

            /* ------------------ 6. Decide UI Sections ------------------ */

            val currentItemSection =
                if (sizeList.isNotEmpty()) CurrentItemSection.SIZE
                else CurrentItemSection.PARENT

            val currentCategorySection =
                if (sizeList.isNotEmpty())
                    CurrentCategorySection.Size
                else if (hierarchy.isNotEmpty())
                    CurrentCategorySection.Parent(hierarchy.first())
                else
                    CurrentCategorySection.Size

            /* ------------------ 7. Single UI State Update ------------------ */

            sizesList.apply {
                clear()
                addAll(sizeList)
            }

            allParentItems.apply {
                clear()
                addAll(parentItems)
            }

            allCategories.apply {
                clear()
                addAll(categories)
            }

            _uiState.update {
                it.copy(
                    itemCartModel = updatedItemCartModel,
                    sizeList = sizesList,
                    parentCategoryUiList = hierarchy,
                    currentItemSection = currentItemSection,
                    currentCategorySection = currentCategorySection
                )
            }
        }
    }


//region ParentClick

    fun onParentClick(parent: ParentCategoryUi) {
        _uiState.update { state ->
            state.copy(
                currentCategorySection = CurrentCategorySection.Parent(parent),
                parentCategoryUiList =
                    ExtraIngHelper.expandOnlySelectedParent(
                        state.parentCategoryUiList,
                        parent.parentData.branchExtraIngredientCategoryStepsId
                    ),
                currentItemSection = CurrentItemSection.PARENT
            )
        }
    }

    fun onChildClick(childCategoryUi: ChildCategoryUi) {
        _uiState.update {
            it.copy(
                currentCategorySection = CurrentCategorySection.Child(childCategoryUi),
                currentItemSection = CurrentItemSection.CHILD
            )
        }
    }

    fun onSizeParentClick() {
        _uiState.update {
            it.copy(
                currentCategorySection = CurrentCategorySection.Size,
                currentItemSection = CurrentItemSection.SIZE
            )
        }
    }

//endregion

//region ItemsClick

    fun onSizeItemClick(item: ItemSizeList) {
        _uiState.update { state ->
            val updatedSizeList = state.sizeList.map {
                it.copy(isSelected = it.branchItemSizeId == item.branchItemSizeId)
            }
            val updatedItemCartModel = state.itemCartModel.updateFromHierarchy(
                state.parentCategoryUiList,
                updatedSizeList
            )
            var currentItemSection = state.currentItemSection
            var currentCategorySection = state.currentCategorySection

            if (
                state.currentCategorySection == CurrentCategorySection.Size &&
                state.parentCategoryUiList.isNotEmpty()
            ) {
                currentItemSection = CurrentItemSection.PARENT
                currentCategorySection = CurrentCategorySection.Parent(
                    state.parentCategoryUiList.first()
                )
            }
            state.copy(
                sizeList = updatedSizeList,
                itemCartModel = updatedItemCartModel,
                currentCategorySection = currentCategorySection,
                currentItemSection = currentItemSection
            )
        }
    }

    fun onParentItemClick(item: BranchStepItem, quantityDelta: Int? = null) {
        _uiState.update { state ->

            val (updatedList, updatedParent) =
                ExtraIngHelper.updateParentItemSelection(
                    parentList = state.parentCategoryUiList,
                    clickedItem = item,
                    currentParent = state.currentCategorySection,
                    quantityDelta = quantityDelta
                )
            val updatedItemCartModel = state.itemCartModel.updateFromHierarchy(
                updatedList,
                state.sizeList
            )

            var currentItemSection = state.currentItemSection
            var currentCategorySection = state.currentCategorySection

            if (
                state.currentCategorySection is CurrentCategorySection.Parent &&
                state.parentCategoryUiList.isNotEmpty()
            ) {
//                updatedParent?.let { parent ->
//
//                    val multiData = parent.parentData.multiSelectionOrSingleSelection ?: ""
//                    val sizeMatrixData = parent.parentData.isMarkAsSizeMatrix ?: ""
//
//                    isChildMultiSelect = multiData == "2"
//                    isChildSizeMatrix = sizeMatrixData == "1"
//                }
//
//               if(updatedParent?.parentData?.multiSelectionOrSingleSelection == "1" && updatedParent.parentData.isSelected){
//                   if(updatedParent.parentData.)
//
//                   if (
//                       state.currentCategorySection == CurrentCategorySection.Size &&
//                       state.parentCategoryUiList.isNotEmpty()
//                   ) {
//                       currentItemSection = CurrentItemSection.PARENT
//                       currentCategorySection = CurrentCategorySection.Parent(
//                           state.parentCategoryUiList.first()
//                       )
//                   }
//               }
            }

            state.copy(
                parentCategoryUiList = updatedList,
                currentCategorySection =
                    updatedParent?.let { CurrentCategorySection.Parent(it) }
                        ?: state.currentCategorySection,
                itemCartModel = updatedItemCartModel
            )
        }
    }

    fun onChildItemClick(item: BranchStepPriceItem, quantityDelta: Int? = null) {
        _uiState.update { state ->

            val result =
                ExtraIngHelper.toggleChildItem(
                    parentList = state.parentCategoryUiList,
                    clickedItem = item,
                    currentSection = state.currentCategorySection,
                    quantityDelta = quantityDelta // +1 or -1
                )
            val updatedItemCartModel = state.itemCartModel.updateFromHierarchy(
                result.updatedParents,
                state.sizeList
            )
            state.copy(
                parentCategoryUiList = result.updatedParents,
                currentCategorySection = result.updatedSection,
                itemCartModel = updatedItemCartModel
            )
        }
    }

//endregion


    private suspend fun buildFullHierarchyInternal(
        itemCartModel: ItemCartModel,
        categories: List<BranchCateStep>,
        parentItems: List<BranchStepItem>,
        orderType: Int,
        hasItemDetails: Boolean
    ): List<ParentCategoryUi> = withContext(Dispatchers.IO) {

        val parentCats = categories.filter {
            it.parentExtraIngredientCategorySteps == 0
        }

        val childCats = categories.filter {
            it.parentExtraIngredientCategorySteps != 0
        }

        val result = parentCats.map { parentCat ->

            val parentItemUiList =
                parentItems
                    .filter {
                        it.branchExtraIngredientCategoryStepsId ==
                                parentCat.branchExtraIngredientCategoryStepsId
                    }
                    .map { parentItem ->

                        val childUis =
                            childCats
                                .filter {
                                    it.parentExtraIngredientCategorySteps ==
                                            parentItem.branchExtraIngredientCategoryStepsId
                                }
                                .map { ChildCategoryUi(it) }

                        ParentItemUi(parentItem, childUis)
                    }

            ParentCategoryUi(parentCat, parentItemUiList)
        }

        result.forEach { parentCat ->
            parentCat.parentItems.forEach { parentItemUi ->
                if (parentItemUi.item.quantity <= 0) {
                    parentItemUi.item.quantity = 1
                }

                parentItemUi.childCategories.forEach { childCatUi ->

                    val items =
                        repo.getAllChildItems(
                            orderType,
                            childCatUi.category?.branchExtraIngredientCategoryStepsId ?: 0,
                            parentItemUi.item.branchExtraIngredientCategoryStepsItem
                        )

                    if (parentItemUi.item.isSelected && !hasItemDetails) {
                        items.forEach {
                            if (it.isAutoSelectedItem == "1") {
                                it.isSelected = true
                                it.quantity = 1
                            }
                        }
                    }

                    childCatUi.items.addAll(items)
                }
            }
        }
        // 🔥 Apply saved cart selection
        if (hasItemDetails) {
            ExtraIngHelper.applyDefaultsFromCart(result, itemCartModel)
        }
        result
    }


    //region BottomButtons

    fun onSaveClick(isItemInsert: Boolean) {
        viewModelScope.launch {
            val state = _uiState.value
            val item = state.itemCartModel

            val isValid = validateCurrentItemCart(state.parentCategoryUiList) ||
                    (state.parentCategoryUiList.isEmpty() &&
                            item.itemExtra.isNotEmpty() &&
                            state.sizeList.isNotEmpty())

            if (!isValid) return@launch

            val ingredientTotal = item.itemExtra
                .sumOf { it.extraIngredientList.sumOf(ItemExtraModel::price) }

            val totalAmount = item.itemPrice + ingredientTotal

            item.apply {
                itemOriginalPrice = totalAmount
                totalWithExtraPrice = totalAmount
                totalPrice = totalAmount * itemQty
            }

            repo.insertUpdateItemFromExtra(item, isItemInsert)
            sendEventExtraIng(ExtraIngEvent.NavigateBackToMenu(item))
        }
    }

    private val _extraIngEvents = MutableSharedFlow<ExtraIngEvent>()
    val extraIngEvents = _extraIngEvents.asSharedFlow()

    private fun sendEventExtraIng(event: ExtraIngEvent) {
        viewModelScope.launch {
            _extraIngEvents.emit(event)
        }
    }

    suspend fun validateCurrentItemCart(
        parentCategoryUiList: List<ParentCategoryUi>
    ): Boolean {
        return withContext(Dispatchers.IO) {
            var validated = false


            loop@ for (parentCategoryUiList in parentCategoryUiList) {
                val selectedParents = parentCategoryUiList.parentItems.filter { it.item.isSelected }

                if (parentCategoryUiList.parentData.multiSelectionOrSingleSelection == "1") {
                    validated = if (parentCategoryUiList.parentData.isMandetory == "1") {
                        if (selectedParents.isEmpty()) {
                            val data = IngAlertDialogDto(
                                showDialog = true,
                                subTitle = "You must select at least 1 item from ${parentCategoryUiList.parentData.displayName} to proceed."
                            )
                            _uiState.update { it.copy(showAlertDialogWithData = data) }

                        }
                        selectedParents.isNotEmpty()
                    } else true
                } else {
                    validated = validateMinMax(
                        selectedCount = selectedParents.size,
                        min = parentCategoryUiList.parentData.minimumItem ?: 0,
                        max = parentCategoryUiList.parentData.maximumItem ?: 0,
                        groupName = parentCategoryUiList.parentData.displayName ?: ""
                    )
                }

                if (!validated) break@loop
                selectedParents.forEach { parentItemUi ->
                    for (childCategoryUi in parentItemUi.childCategories) {
                        val selectedChildren = childCategoryUi.items.filter { it.isSelected }
                        childCategoryUi.category?.let { childCategory ->
                            validated =
                                if (childCategory.multiSelectionOrSingleSelection == "1") {
                                    if (childCategory.isMandetory == "1") {
                                        if (selectedChildren.isEmpty()) {
                                            val data = IngAlertDialogDto(
                                                showDialog = true,
                                                subTitle = "You must select at least 1 item from ${childCategory.displayName} to proceed"
                                            )
                                            _uiState.update { it.copy(showAlertDialogWithData = data) }
                                        }
                                        selectedChildren.isNotEmpty()
                                    } else true
                                } else {
                                    val max = childCategory.maximumItem ?: 0
                                    val min = childCategory.minimumItem ?: 0
                                    // honor quantity-based maximum as in original logic
                                    val quantitySum = selectedChildren.sumOf { it.quantity }
                                    validateMinMax(
                                        selectedCount = selectedChildren.size,
                                        min = min,
                                        max = max,
                                        groupName = childCategory.displayName ?: ""
                                    )
                                }
                        }
                        if (!validated) return@withContext false
                    }
                }

            }

            return@withContext validated
        }
    }

    private fun validateMinMax(
        selectedCount: Int,
        min: Int,
        max: Int,
        groupName: String
    ): Boolean {
        val minOk = if (min > 0) selectedCount >= min else true
        val maxOk = if (max > 0) selectedCount <= max else true
        val ok = minOk && maxOk
        if (!ok) {
            val minMsg = if (min > 0) "minimum $min" else ""
            val maxMsg = if (max > 0) "maximum $max" else ""
            val and = if (minMsg.isNotBlank() && maxMsg.isNotBlank()) " and " else ""
            val ruleText = "$minMsg$and$maxMsg"
            val data = IngAlertDialogDto(
                showDialog = true,
                subTitle = "You must select $ruleText items from $groupName, please adjust your selection."
            )
            _uiState.update { it.copy(showAlertDialogWithData = data) }
        }
        return ok
    }
    //endregion

    fun dismissAlertDialog() {
        _uiState.update {
            it.copy(
                showAlertDialogWithData = it.showAlertDialogWithData.copy(
                    showDialog = false,
                    title = "",
                    subTitle = ""
                )
            )
        }
    }

    fun onCounterEvent(itemCartModel: ItemCartModel, customCounterEvent: CustomCounterEvent) {
        viewModelScope.launch {
            val updatedItemCartModel =
                when (customCounterEvent) {
                    CustomCounterEvent.Plus -> {

                        itemCartModel.copy(
                            itemQty = itemCartModel.itemQty + 1
                        )
                    }

                    CustomCounterEvent.Minus -> {
                        if (itemCartModel.itemQty > 1) {
                            itemCartModel.copy(
                                itemQty = itemCartModel.itemQty - 1
                            )
                        } else {
                            itemCartModel
                        }
                    }

                    CustomCounterEvent.Repeat -> {
                        itemCartModel
                    }
                }

            _uiState.update { state ->
                val updatedItemCartModel = updatedItemCartModel.updateFromHierarchy(
                    state.parentCategoryUiList,
                    state.sizeList
                )
                state.copy(
                    itemCartModel = updatedItemCartModel
                )
            }
        }
    }

}


