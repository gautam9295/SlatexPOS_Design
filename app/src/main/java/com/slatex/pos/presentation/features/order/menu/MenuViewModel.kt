package com.slatex.pos.presentation.features.order.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.usb.UsbScaleManager
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.dto.response.sync.CategoryListItem
import com.slatex.pos.domain.dto.response.sync.MenuListItem
import com.slatex.pos.presentation.features.order.menu.ui.MenuUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MenuViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val repo: OrderRepo,
    private val usbScaleManager: UsbScaleManager
) : ViewModel() {

    val branchId by lazy { myPrefs[MyPrefs.BRANCH_ID, 0] }
    val restaurantId by lazy { myPrefs[MyPrefs.RESTAURANT_ID, 0] }

    // ---------------------------------------------------------------------
    // CONSTANTS
    // ---------------------------------------------------------------------
    private companion object {
        const val FAVORITE_MENU_ID = -100
        const val FAVORITE_CATEGORY_ID = -200
        private const val SEARCH_DEBOUNCE_MS = 300L
    }

    // ---------------------------------------------------------------------
    // ORDER TYPE
    // ---------------------------------------------------------------------
    private val orderType = MutableStateFlow<String?>(null)

    fun loadAllDataOnce(orderType: String) {
        this.orderType.value = orderType
    }

    // ---------------------------------------------------------------------
    // RAW DATA (SHARED + IO SAFE)
    // ---------------------------------------------------------------------
    private val allMenus = orderType
        .filterNotNull()
        .flatMapLatest(repo::getMenus)
        .flowOn(Dispatchers.IO)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val allCategories = orderType
        .filterNotNull()
        .flatMapLatest(repo::getCategories)
        .flowOn(Dispatchers.IO)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val allItems = orderType
        .filterNotNull()
        .flatMapLatest(repo::getItems)
        .flowOn(Dispatchers.IO)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------------------------------------------------------------------
    // FAVORITES FLAG (FAST BOOLEAN FLOW)
    // ---------------------------------------------------------------------
    private val hasFavorites = orderType
        .filterNotNull()
        .flatMapLatest { repo.getFavouriteItems(it) }
        .map { list -> list.any { it.isFavourite == "1" } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // ---------------------------------------------------------------------
    // UI STATE
    // ---------------------------------------------------------------------
    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState = _uiState.asStateFlow()

    // ---------------------------------------------------------------------
    // DEBOUNCED SEARCH (CRITICAL FOR 10k+ ITEMS)
    // ---------------------------------------------------------------------
    private val debouncedSearch = uiState
        .map { it.searchQuery }
        .debounce(SEARCH_DEBOUNCE_MS)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    // ---------------------------------------------------------------------
    // AUTO INITIAL SELECTION (OPTIMIZED)
    // ---------------------------------------------------------------------
    init {
        combine(allMenus, allCategories, hasFavorites) { menus, categories, hasFav ->
            Triple(menus, categories, hasFav)
        }
            .flowOn(Dispatchers.Default)
            .onEach { (menus, categories, hasFav) ->

                val state = _uiState.value

                if (hasFav && state.selectedMenuId != FAVORITE_MENU_ID) {
                    _uiState.update {
                        it.copy(
                            selectedMenuId = FAVORITE_MENU_ID,
                            selectedCategoryId = FAVORITE_CATEGORY_ID
                        )
                    }
                    return@onEach
                }

                if (state.selectedMenuId == null) {
                    val firstMenuId = menus.firstOrNull()?.menuId
                    val firstCategoryId = categories
                        .firstOrNull { it.menuId == firstMenuId }
                        ?.categoryId

                    _uiState.update {
                        it.copy(
                            selectedMenuId = firstMenuId,
                            selectedCategoryId = firstCategoryId
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    // ---------------------------------------------------------------------
    // MENUS (FAVORITES FIRST - LIGHTWEIGHT)
    // ---------------------------------------------------------------------
    // ----------------------------------------------------
    // MENUS (SEARCH AWARE + FAVORITES SAFE)
    // ----------------------------------------------------
    val menus = combine(
        allMenus,
        allItems,
        hasFavorites,
        debouncedSearch
    ) { allMenus, allItems, hasFav, search ->

        val baseMenus =
            if (!hasFav) allMenus
            else listOf(
                MenuListItem(
                    menuId = FAVORITE_MENU_ID,
                    menuName = "Favourite",
                    isActive = "1",
                    restaurantId = restaurantId,
                    branchId = branchId,
                )
            ) + allMenus

        if (search.isBlank()) {
            baseMenus
        } else {

            val searchLower = search.lowercase()

            // 1️⃣ Find matching items globally
            val matchingItems = allItems.filter {
                it.itemName
                    .toText()
                    .contains(searchLower, ignoreCase = true)
            }

            // 2️⃣ Extract menuIds that contain matching items
            val matchingMenuIds = matchingItems
                .map { it.menuId }
                .distinct()

            // 3️⃣ Return only menus that contain matching items
            baseMenus.filter { menu ->
                menu.menuId == FAVORITE_MENU_ID || // keep favorite visible if it has items
                        menu.menuId in matchingMenuIds
            }
        }

    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // ---------------------------------------------------------------------
    // CATEGORIES (LIGHTWEIGHT)
    // ---------------------------------------------------------------------
    // ---------------------------------------------------------------------
    // CATEGORIES (FIXED - STRICT GLOBAL SEARCH AWARE)
    // ---------------------------------------------------------------------
    val categories = combine(
        allCategories,
        allItems,
        uiState,
        debouncedSearch
    ) { allCategories, allItems, state, search ->

        if (state.selectedMenuId == FAVORITE_MENU_ID) {
            // KEEP FAVORITE DUMMY CATEGORY LOGIC INTACT
            listOf(
                CategoryListItem(
                    categoryId = FAVORITE_CATEGORY_ID,
                    categoryName = "Favorites",
                    menuId = FAVORITE_MENU_ID,
                    restaurantId = restaurantId,
                    branchId = branchId,
                )
            )
        } else {

            if (search.isBlank()) {
                // NORMAL MODE
                allCategories.filter { it.menuId == state.selectedMenuId }
            } else {
                // 🔥 STRICT SEARCH MODE

                val searchLower = search.lowercase()

                // 1️⃣ Find matching items globally
                val matchingItems = allItems.filter {
                    it.itemName
                        .toText()
                        .contains(searchLower, ignoreCase = true)
                }

                // 2️⃣ Restrict to selected menu
                val matchingCategoryIds = matchingItems
                    .filter { it.menuId == state.selectedMenuId }
                    .map { it.categoryId }
                    .distinct()

                // 3️⃣ Show ONLY categories that contain searched items
                allCategories.filter {
                    it.menuId == state.selectedMenuId &&
                            it.categoryId in matchingCategoryIds
                }
            }
        }

    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // ---------------------------------------------------------------------
    // ITEMS (HEAVY FLOW → DEFAULT DISPATCHER + DEBOUNCED SEARCH)
    // ---------------------------------------------------------------------
    // ---------------------------------------------------------------------
    // ITEMS (GLOBAL SEARCH ENABLED - FAVORITES SAFE)
    // ---------------------------------------------------------------------
    val items = combine(allItems, uiState, debouncedSearch) { allItems, state, search ->

        val hasSearch = search.isNotBlank()
        val searchLower = search.lowercase()

        allItems.asSequence()
            .filter { item ->

                // --------------------------------------------------
                // GLOBAL SEARCH (FIRST FILTER WHEN SEARCH ACTIVE)
                // --------------------------------------------------
                if (hasSearch) {
                    if (!item.itemName
                            .toText()
                            .contains(searchLower, ignoreCase = true)
                    ) return@filter false
                }

                // --------------------------------------------------
                // FAVORITE MENU LOGIC (UNCHANGED)
                // --------------------------------------------------
                when {
                    state.selectedMenuId == FAVORITE_MENU_ID ->
                        item.isFavourite == "1"

                    state.selectedCategoryId == FAVORITE_CATEGORY_ID ->
                        item.menuId == state.selectedMenuId &&
                                item.isFavourite == "1"

                    else ->
                        item.menuId == state.selectedMenuId &&
                                (state.selectedCategoryId == null ||
                                        item.categoryId == state.selectedCategoryId)
                }
            }
            .toList()

    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // ---------------------------------------------------------------------
    // EVENTS (NO HEAVY WORK HERE)
    // ---------------------------------------------------------------------
    fun onMenuItemClick(item: MenuListItem) {

        val search = _uiState.value.searchQuery
        val hasSearch = search.isNotBlank()
        val searchLower = search.lowercase()

        val firstCategoryId = when {

            // -----------------------------------------
            // FAVORITE MENU
            // -----------------------------------------
            item.menuId == FAVORITE_MENU_ID -> {
                FAVORITE_CATEGORY_ID
            }

            // -----------------------------------------
            // SEARCH MODE
            // -----------------------------------------
            hasSearch -> {

                // 1️⃣ Find matching items globally
                val matchingItems = allItems.value.filter {
                    it.itemName
                        .toText()
                        .contains(searchLower, ignoreCase = true)
                }

                // 2️⃣ Restrict to this menu
                val matchingCategoryIds = matchingItems
                    .filter { it.menuId == item.menuId }
                    .map { it.categoryId }
                    .distinct()

                // 3️⃣ Get first filtered category
                allCategories.value
                    .firstOrNull {
                        it.menuId == item.menuId &&
                                it.categoryId in matchingCategoryIds
                    }
                    ?.categoryId
            }

            // -----------------------------------------
            // NORMAL MODE
            // -----------------------------------------
            else -> {
                allCategories.value
                    .firstOrNull { it.menuId == item.menuId }
                    ?.categoryId
            }
        }
        _uiState.update {
            it.copy(
                selectedMenuId = item.menuId,
                selectedCategoryId = firstCategoryId
            )
        }
    }


    fun onMenuCatItemClick(item: CategoryListItem) {
        _uiState.update { it.copy(selectedCategoryId = item.categoryId) }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    override fun onCleared() {
        super.onCleared()
        _uiState.value = MenuUiState()
    }

    fun onResume() {
        viewModelScope.launch(Dispatchers.IO) {
            Logger.i("UsbDevice ::-- ${usbScaleManager.usbDevices.firstOrNull()?.deviceName}")
            usbScaleManager.usbDevices.firstOrNull()?.let { device ->
                usbScaleManager.connectToScale(device.identifier, device.scaleType)
            }
        }
    }
    fun onDestroy() {
        viewModelScope.launch(Dispatchers.IO) {
            usbScaleManager.disconnectScale()
        }
    }
}