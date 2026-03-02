package com.slatex.pos.presentation.features.order.menu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.toComposeColor
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.CategoryListItem
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.MenuListItem
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.component.layout.EqualHeightLazyGrid
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.presentation.features.order.menu.MenuViewModel
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.LightBrown
import com.slatex.pos.theme.PrimaryLight

@Composable
fun MenuScreen(
    viewModel: MenuViewModel = hiltViewModel(),
    orderType: Int,
    onMenuItemClick: (item: ItemListItem) -> Unit,
    onOpenItemButtonClick: (Boolean) -> Unit,
    onBack: () -> Unit
) {

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onResume()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
//            viewModel.onDestroy()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val snackBarHostState = remember { SnackbarHostState() }
    LaunchedEffect(orderType) {
        viewModel.loadAllDataOnce(orderType.toText())
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val menuList by viewModel.menus.collectAsStateWithLifecycle()
    val categoryList by viewModel.categories.collectAsStateWithLifecycle(initialValue = emptyList())
    val itemList by viewModel.items.collectAsStateWithLifecycle(initialValue = emptyList())


    Column(
        modifier = Modifier.fillMaxSize(),
    ) {

        // top app bar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.1f)
                .padding(horizontal = AppDimens.padding12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomIconButton(
                modifier = Modifier
                    .size(AppDimens.iconSize40),
                icon = R.drawable.ic_back_arrow,
                iconSize = AppDimens.iconSize16,
                iconColor = Color.White,
                bgColor = AppDarkBlue,
                onClick = onBack
            )
            Spacer(Modifier.width(AppDimens.padding12))
            CustomIconTextField(
                modifier = Modifier.weight(6f),
                value = uiState.searchQuery,
                leadingIcon = R.drawable.ic_search,
                placeholder = "Search",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                onValueChange = viewModel::onSearchChange
            )
            Spacer(Modifier.width(AppDimens.padding6))
            CustomOutlinedButton(
                modifier = Modifier.weight(2f),
                text = "Open Item",
                icon = R.drawable.ic_sidebar_pin,
                onClick = {
                    onOpenItemButtonClick(true)
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.9f)
                .padding(horizontal = AppDimens.padding12, vertical = AppDimens.padding6)
        ) {
            MenuListContent(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.2f),
                selectedMenuItem = uiState.selectedMenuId,
                menuList = menuList,
                onItemClick = { viewModel.onMenuItemClick(it) }
            )
            MenuCatListContent(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.2f),
                selectedMenuCatItem = uiState.selectedCategoryId,
                menuCatList = categoryList,
                onItemClick = {
                    viewModel.onMenuCatItemClick(it)
                }
            )
            ItemListContent(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.6f),
                itemList = itemList,
                onItemClick = {
                    onMenuItemClick(it)
                }
            )
        }

    }
    SnackbarHost(
        hostState = snackBarHostState
    ) { snackBarData ->
        val vis = (snackBarData.visuals as SnackbarVisualsCustom)
        SweetToastUtil.displayToastTypeWise(vis)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuListContent(
    modifier: Modifier = Modifier,
    selectedMenuItem: Int?,
    menuList: List<MenuListItem>,
    onItemClick: (MenuListItem) -> Unit
) {
    Box(
        modifier = modifier
            .background(Color.White)
            .padding(AppDimens.padding8)  // optional, same spacing as before
    ) {
        if (selectedMenuItem == null || menuList.isEmpty()) {
            Text(
                modifier = Modifier.fillMaxSize(),
                text = "No Data Found",
                style = MaterialTheme.typography.titleLarge.copy(
                    textAlign = TextAlign.Center,
                    color = PrimaryLight,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = AppDimens.padding8),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
            ) {
                items(menuList, key = { it.menuId }) { item ->
                    val isSelected = selectedMenuItem == item.menuId
                    MenuItemBox(
                        modifier = Modifier,
                        title = item.menuName ?: "",
                        bgColor = if (isSelected) AppDarkBlue else AppBgWhite,
                        fontColor = if (isSelected) Color.White else PrimaryLight,
                        onItemClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}


@Composable
fun MenuCatListContent(
    modifier: Modifier = Modifier,
    selectedMenuCatItem: Int?,
    menuCatList: List<CategoryListItem>,
    onItemClick: (CategoryListItem) -> Unit
) {
    Box(
        modifier = modifier
            .background(LightBrown)
            .padding(AppDimens.padding8)  // optional, same spacing as before
    ) {
        if (selectedMenuCatItem == null || menuCatList.isEmpty()) {
            Text(
                modifier = Modifier.fillMaxSize(),
                text = "No Data Found",
                style = MaterialTheme.typography.titleLarge.copy(
                    textAlign = TextAlign.Center,
                    color = PrimaryLight,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = AppDimens.padding8),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
            ) {

                items(menuCatList, key = { it.categoryId }) { item ->
                    val isSelected = selectedMenuCatItem == item.categoryId
                    MenuItemBox(
                        modifier = Modifier,
                        title = item.categoryName ?: "",
                        bgColor = if (isSelected) AppDarkBlue else AppBgWhite,
                        fontColor = if (isSelected) Color.White else PrimaryLight,
                        onItemClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemListContent(
    modifier: Modifier = Modifier,
    itemList: List<ItemListItem>,
    onItemClick: (ItemListItem) -> Unit
) {
    Box(
        modifier = modifier
            .background(Color.White)
            .padding(AppDimens.padding8)  // optional, same spacing as before
    ) {
        if (itemList.isEmpty()) {
            Text(
                modifier = Modifier.fillMaxSize(),
                text = "No Data Found",
                style = MaterialTheme.typography.titleLarge.copy(
                    textAlign = TextAlign.Center,
                    color = PrimaryLight,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {

            EqualHeightLazyGrid(
                items = itemList,
                columns = 3,
                horizontalSpacing = AppDimens.padding6,
                verticalSpacing = AppDimens.padding6
            ) { item, modifier ->
                val weightType = item.itemWeightType?.toIntOrNull() ?: 0
                MenuItemBox(
                    modifier = modifier,
                    title = when (weightType) {
                        1 -> "${item.itemName} (KG)"
                        2 -> "${item.itemName} (LB)"
                        else -> item.itemName ?: ""
                    },
                    bgColor = item.itemBgColor.toComposeColor(),
                    fontColor = item.itemFontColor.toComposeColor(PrimaryLight),
                    onItemClick = { onItemClick(item) }
                )
            }
        }
    }
}


