package com.slatex.pos.presentation.features.dashboard.home.order_history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil.utcToLocalDateOnly
import com.slatex.pos.core.utils.Util.getOrderTypeBasedOnOrderMode
import com.slatex.pos.core.utils.Util.returnStatusAndColor
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.CalendarButton
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.component.button.OutlineIconButton
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.DineInTabBadgeColor
import com.slatex.pos.theme.PinButtonColour
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.TableRowColor
import kotlinx.coroutines.flow.filter

@Composable
fun OrderHistoryScreen(
    onBack: () -> Unit,
    viewModel: OrderHistoryViewModel = hiltViewModel(),
    onOrderHistoryItemClick: (AllOrderData) -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.loadInitial(context)
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.isScrollInProgress &&
                    listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ==
                    listState.layoutInfo.totalItemsCount - 1
        }
            .filter { it }
            .collect { viewModel.loadNextPage(context) }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        CommonAppBar("Order History", onBack)

        if (uiState.isInitialLoading) {
            LoadingView(onDismiss = {})
        }

        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = AppDimens.padding16),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Column(modifier = Modifier.padding(AppDimens.padding8)) {

                SearchBarRowOrderHistory(
                    searchQuery = uiState.searchQuery,
                    showTypeMenu = uiState.showTypeMenu,
                    selectedDate = uiState.selectedDate,
                    showStatusMenu = uiState.showStatusMenu,
                    selectedOrderType = uiState.selectedOrderType,
                    selectedStatus = uiState.selectedOrderStatus,
                    onSearchChange = { viewModel.onSearchChange(context, it) },
                    onDateSelected = { viewModel.onDateSelected(context, it) },
                    onOrderTypeClick = viewModel::toggleTypeMenu,
                    onStatusClick = viewModel::toggleStatusMenu,
                    onOrderTypeMenuItemClick = {
                        viewModel.onOrderTypeSelected(context, it)
                    },
                    onStatusMenuItemClick = {
                        viewModel.onOrderStatusSelected(context, it)
                    },
                    onDismissRequest = viewModel::dismissMenus,
                    onCancelClick = { viewModel.onCancelClick(context) }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding8))

                Header(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppBgWhite)

                )
                LazyColumn(state = listState) {
                    items(
                        count = uiState.orders.size,
                        key = { index ->
                            uiState.orders[index].orderId ?: 0
                        }
                    ) { index ->
                        ListItem(
                            modifier = Modifier.background(if (index % 2 == 0) Color.White else TableRowColor),
                            data = uiState.orders[index],
                            onItemAction = OrderHistoryAction(
                                onItemPrint = { allOrderData ->
                                    viewModel.printItem(allOrderData)
                                },
                                onItemInfo = { allOrderData ->
                                    onOrderHistoryItemClick(allOrderData)

                                }
                            )
                        )
                    }

                    if (uiState.isPageLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppDimens.padding16),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBarRowOrderHistory(
    searchQuery: String,
    selectedDate: String? = null,
    showTypeMenu: Boolean,
    showStatusMenu: Boolean,
    selectedOrderType: OrderTypeFilter,
    selectedStatus: OrderStatusFilter,
    onSearchChange: (String) -> Unit,
    onDateSelected: (String) -> Unit,
    onOrderTypeMenuItemClick: (OrderTypeFilter) -> Unit,
    onStatusMenuItemClick: (OrderStatusFilter) -> Unit,
    onOrderTypeClick: () -> Unit,
    onStatusClick: () -> Unit,
    onDismissRequest: () -> Unit,
    onCancelClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        CustomIconTextField(
            modifier = Modifier.weight(2.3f),
            value = searchQuery,
            leadingIcon = R.drawable.ic_search,
            placeholder = "Search",
            onValueChange = onSearchChange
        )

        Spacer(modifier = Modifier.width(AppDimens.padding12))

        CalendarButton(
            modifier = Modifier.weight(0.8f),
            color = Color.White,
            borderWidth = 1.dp,
            borderColor = Color.Black,
            borderRadius = AppDimens.radius8,
            selectedDate = selectedDate,
            onDateSelected = onDateSelected
        )
        Spacer(modifier = Modifier.width(AppDimens.padding12))

        Box(modifier = Modifier.weight(1.2f)) {
            CustomOutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                text = selectedOrderType.label.replace("_", "-"),
                icon = R.drawable.ic_order_filter_icon,
                onClick = onOrderTypeClick
            )

            DropdownMenu(
                modifier = Modifier.background(Color.White),
                expanded = showTypeMenu,
                onDismissRequest = onDismissRequest
            ) {
                OrderTypeFilter.entries.forEach {

                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = AppDimens.padding3)   // ↓ reduces vertical spacing
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(AppDimens.padding8)
                                        .rotate(45f)
                                        .background(
                                            color = it.color,
                                            shape = RectangleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(AppDimens.padding8))
                                Text(it.label.replace("_", "-"))
                            }

                        },
                        onClick = { onOrderTypeMenuItemClick(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(AppDimens.padding12))

        Box(modifier = Modifier.weight(1.2f)) {
            CustomOutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                text = selectedStatus.label.replace("_", " "),
                icon = R.drawable.ic_down_arrow,
                onClick = onStatusClick
            )

            DropdownMenu(
                modifier = Modifier.background(Color.White),
                expanded = showStatusMenu,
                onDismissRequest = onDismissRequest
            ) {
                OrderStatusFilter.entries.forEach {
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = AppDimens.padding3)   // ↓ reduces vertical spacing
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(AppDimens.padding8)
                                        .rotate(45f)
                                        .background(
                                            color = it.color,
                                            shape = RectangleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(AppDimens.padding8))
                                Text(it.label.replace("_", " "))
                            }

                        },
                        onClick = { onStatusMenuItemClick(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(AppDimens.padding12))

        CustomIconButton(
            modifier = Modifier
                .weight(0.3f)
                .size(AppDimens.iconSize40),
            icon = R.drawable.ic_close,
            iconColor = Color.Black,
            bgColor = PinButtonColour,
            onClick = onCancelClick,
        )

    }
}


@Composable
private fun Header(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
    ) {
        TableCell("Date", true)
        TableCell("Invoice", true)
        TableCell("Order Type", true)
        TableCell("Customer Name", true)
        TableCell("Contact Number", true)
        TableCell("Total Bill", true)
        TableCell("Status", true)
        TableCell("Action", true, weight = 1f)
    }
}


@Composable
private fun ListItem(
    modifier: Modifier = Modifier,
    data: AllOrderData,
    onItemAction: OrderHistoryAction
) {
    Row(
        modifier = modifier.fillMaxWidth()
    ) {
        TableCell(data.orderDateTime?.utcToLocalDateOnly() ?: "")
        TableCell(data.invoiceNo ?: "")
        TableCell(getOrderTypeBasedOnOrderMode(data.orderType.toString()))
        TableCell(data.userName ?: "")
        TableCell(data.phoneNumber ?: "")
        TableCell(data.totalBill.toPriceString())
        TableCell(
            returnStatusAndColor(data.paymentStatus).second,
            textColor = returnStatusAndColor(data.paymentStatus).first
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = AppDimens.padding3, vertical = AppDimens.padding6),
            horizontalArrangement = Arrangement.spacedBy(
                AppDimens.padding6,
                alignment = Alignment.CenterHorizontally
            )
        ) {
            OutlineIconButton(
                icon = R.drawable.ic_printer_icon,
                enabled = data.paymentStatus != RoleAccess.ORDER_VOID.id,
                iconTint = PrimaryLight,
                borderColor = PrimaryLight,
                backgroundColor = PrimaryLight.copy(alpha = 0.2f),
                onClick = {
                    if(data.paymentStatus != RoleAccess.ORDER_VOID.id){
                        onItemAction.onItemPrint(data)
                    }
                }
            )
            OutlineIconButton(
                icon = R.drawable.ic_invoice2_gray,
                iconTint = DineInTabBadgeColor,
                borderColor = DineInTabBadgeColor,
                backgroundColor = DineInTabBadgeColor.copy(alpha = 0.2f),
                onClick = { onItemAction.onItemInfo(data) }
            )
        }
    }
}


@Composable
private fun RowScope.TableCell(
    title: String,
    isHeader: Boolean = false,
    weight: Float = 1f,
    textColor: Color = Color.Black
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .padding(horizontal = AppDimens.padding3, vertical = AppDimens.padding10),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            style = if (isHeader) MaterialTheme.typography.titleMedium.copy(
                color = textColor,
                textAlign = TextAlign.Center
            ) else MaterialTheme.typography.titleSmall.copy(
                color = textColor,
                textAlign = TextAlign.Center
            ),
        )
    }
}

