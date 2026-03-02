package com.slatex.pos.presentation.features.dashboard.new_order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.component.layout.RoundedBottomBox
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppDimens.padding8
import com.slatex.pos.theme.DeliveryTabBadgeColor
import com.slatex.pos.theme.DeliveryTabBgColor
import com.slatex.pos.theme.DineInTabBadgeColor
import com.slatex.pos.theme.DineInTabBgColor
import com.slatex.pos.theme.TakeAwayTabBadgeColor
import com.slatex.pos.theme.TakeAwayTabBgColor
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NewOrder(
    openedFrom: NewOrderOpenedFrom,
    allOrderData: AllOrderData?,
    viewModel: NewOrderViewModel = hiltViewModel(),
    onClose: () -> Unit,
    onNewOrder: (AllOrderData) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.setExistingData(openedFrom, allOrderData)
        viewModel.events.collectLatest { event ->
            when (event) {
                is NewOrderEvent.ShowSnackbar -> {
                    snackBarHostState.showSnackbar(event.snackbarData)
                }

                is NewOrderEvent.NavigateMenu -> {
                    onNewOrder(event.allOrderData)
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false, // we handle it manually
            usePlatformDefaultWidth = false // important for custom width
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // 👇 Outside clickable scrim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onClose()
                    }
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd) // 👈 Gravity END
                    .fillMaxHeight()
                    // prevents click-through
                    .fillMaxWidth(Constants.APP_SPLIT_SECONDARY) // same visual width as before
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { },
                shape = RoundedCornerShape(AppDimens.radius8),
                color = AppBgWhite,
                tonalElevation = AppDimens.elevation4
            ) {
                NewOrderContent(
                    openedFrom = openedFrom,
                    allOrderData = allOrderData,
                    state = state,
                    onClose = onClose,
                    onStartOrder = viewModel::onStartOrder,
                    onTabSelected = viewModel::onTabSelected,
                    onOrderModeClick = viewModel::onOrderModeClick,
                    onFieldChange = viewModel::onFieldChange,
                    onNumPadPopUp = { viewModel.showNewOrderDialog(it) },
                    onContactNumberChanged = viewModel::onContactNumberChanged
                )
            }
        }
    }
    SnackbarHost(
        hostState = snackBarHostState
    ) { snackBarData ->
        val vis = (snackBarData.visuals as SnackbarVisualsCustom)
        SweetToastUtil.displayToastTypeWise(vis)
    }
}

@Composable
fun NewOrderContent(
    openedFrom: NewOrderOpenedFrom,
    allOrderData: AllOrderData?,
    state: NewOrderUiState,
    onClose: () -> Unit,
    onStartOrder: (AllOrderData?) -> Unit,
    onTabSelected: (Int) -> Unit,
    onOrderModeClick: (Int) -> Unit,
    onFieldChange: ((NewOrderUiState) -> NewOrderUiState) -> Unit,
    onNumPadPopUp: (NewOrderDialog) -> Unit,
    onContactNumberChanged:(String)->Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(color = AppBgWhite),
    ) {
        OrderTypeSection(
            modifier = Modifier,
            allowedOrderTypes = state.allowedOrderType,
            selectedTab = state.currentOrderType,
            onTabSelected = {
                if (allOrderData == null) {
                    onTabSelected(it)
                }
            }
        )
        if (state.orderModeList.isNotEmpty()) {
            Text(
                text = "Order Mode",
                modifier = Modifier.padding(padding8),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            OrderModeSection(
                items = state.orderModeList,
                selectedTab = state.selectedOrderMode,
                onOrderModeClick = onOrderModeClick
            )
        }

        Text(
            text = "Customer Information",
            modifier = Modifier.padding(padding8),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = padding8),
            horizontalArrangement = Arrangement.spacedBy(padding8)

        ) {
            NumpadWithAnchor(
                modifier = Modifier.weight(1f),
                showPopup = state.newOrderDialog == NewOrderDialog.ContactNumber,
                livePreview = true,
                maxLength = 15,
                isDouble = false,
                anchor = { onPlaced ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned(onPlaced)
                            .clickable {
                                onNumPadPopUp(NewOrderDialog.ContactNumber)
                            }
                    ) {
                        CustomIconTextField(
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = R.drawable.ic_phone,
                            value = state.contactNumber,
                            placeholder = "Contact Number",
                            readOnly = true,
                            enabled = false,
                            onValueChange = {},
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            )
                        )
                    }
                },
                defaultValue = state.contactNumber,
                onDone = { value, needToDismiss ->
                    onFieldChange {
                        it.copy(contactNumber = value.filter { it.isDigit() })
                    }
                    if (value.length >= 9) {
                        onContactNumberChanged(value)
                    }
                    if (needToDismiss) {
                        onNumPadPopUp(NewOrderDialog.None)
                    }
                },
                onDismiss = {
                    onNumPadPopUp(NewOrderDialog.None)
                }
            )

            CustomIconTextField(
                modifier = Modifier.weight(1f),
                leadingIcon = R.drawable.ic_user,
                value = state.name,
                placeholder = "Name",
                onValueChange = { changedValue ->
                    onFieldChange {
                        it.copy(name = changedValue)
                    }
                }
            )
        }

        if (state.currentOrderType != 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = padding8)
                    .padding(horizontal = padding8),
                horizontalArrangement = Arrangement.spacedBy(padding8)
            ) {
                CustomIconTextField(
                    modifier = Modifier.weight(1f),
                    leadingIcon = R.drawable.ic_email,
                    value = state.email,
                    placeholder = "Email",
                    onValueChange = { changedValue ->
                        onFieldChange {
                            it.copy(email = changedValue)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                NumpadWithAnchor(
                    modifier = Modifier.weight(1f),
                    showPopup = state.newOrderDialog == NewOrderDialog.NoOfPax,
                    maxLength = 5,
                    anchor = { onPlaced ->

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned(onPlaced)   // IMPORTANT
                                .clickable {
                                    onNumPadPopUp(NewOrderDialog.NoOfPax)
                                }
                        ) {
                            CustomIconTextField(
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = R.drawable.ic_guests,
                                value = state.noOfPax,
                                placeholder = "No Of Pax",
                                readOnly = true,
                                enabled = false,
                                onValueChange = {},
                            )
                        }
                    },
                    defaultValue = state.noOfPax,
                    isDouble = false,
                    onDone = { value, needToDismiss ->
                        onFieldChange {
                            it.copy(noOfPax = value.filter { it.isDigit() })
                        }
                        if (needToDismiss) {
                            onNumPadPopUp(NewOrderDialog.None)
                        }
                    },
                    onDismiss = {
                        onNumPadPopUp(NewOrderDialog.None)
                    }
                )
            }
        } else {
            CustomIconTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = padding8)
                    .padding(horizontal = padding8),
                leadingIcon = R.drawable.ic_address,
                value = state.address,
                placeholder = "Address",
                onValueChange = { changedValue ->
                    onFieldChange {
                        it.copy(address = changedValue)
                    }
                }
            )
            CustomIconTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = padding8)
                    .padding(horizontal = padding8),
                leadingIcon = R.drawable.ic_landmark,
                value = state.landmark,
                placeholder = "Landmark",
                onValueChange = { changedValue ->
                    onFieldChange {
                        it.copy(landmark = changedValue)
                    }
                }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = padding8)
                    .padding(horizontal = padding8),
                horizontalArrangement = Arrangement.spacedBy(padding8)
            ) {
                CustomIconTextField(
                    modifier = Modifier.weight(1f),
                    leadingIcon = R.drawable.ic_city,
                    value = state.city,
                    placeholder = "City",
                    onValueChange = { changedValue ->
                        onFieldChange {
                            it.copy(city = changedValue)
                        }
                    }
                )
                CustomIconTextField(
                    modifier = Modifier.weight(1f),
                    value = state.zipCode,
                    leadingIcon = R.drawable.ic_zipcode,
                    placeholder = "Zip Code",
                    onValueChange = { changedValue ->
                        onFieldChange {
                            it.copy(zipCode = changedValue)
                        }
                    }
                )
            }
        }


        CustomIconTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = padding8)
                .padding(horizontal = padding8),
            leadingIcon = R.drawable.ic_notes,
            value = state.notes,
            placeholder = "Note",
            onValueChange = { changedValue ->
                onFieldChange {
                    it.copy(notes = changedValue)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = padding8)
                .padding(horizontal = padding8),
            horizontalArrangement = Arrangement.spacedBy(padding8)
        ) {
            CustomOutlinedButton(
                modifier = Modifier.weight(1f),
                text = "Cancel"
            ) {
                onClose()
            }
            CustomButton(
                modifier = Modifier.weight(1f),
                text = if (openedFrom == NewOrderOpenedFrom.UPDATE_ORDER || openedFrom == NewOrderOpenedFrom.HOME_TABLE_SELECTED) "Update Order" else "Start Order",
                bgColor = AppDarkBlue
            ) {
                onStartOrder(allOrderData)
            }
        }
        Spacer(modifier = Modifier.height(padding8))
    }

}

@Composable
private fun OrderTypeSection(
    modifier: Modifier = Modifier,
    allowedOrderTypes: List<OrderTypeList>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    RoundedBottomBox(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding8),
            horizontalArrangement = Arrangement.spacedBy(padding8)
        ) {
            if (allowedOrderTypes.any { it.orderType == 0 }) {
                OrderTypeTab(
                    modifier = Modifier.weight(.33f),
                    icon = R.drawable.ic_order_header_dinein,
                    label = "Dine In",
                    isSelected = selectedTab == 0,
                    backgroundColor = DineInTabBgColor,
                    badgeColor = DineInTabBadgeColor,
                    onClick = { onTabSelected(0) }
                )
            }
            if (allowedOrderTypes.any { it.orderType == 1 }) {
                OrderTypeTab(
                    modifier = Modifier.weight(.33f),
                    icon = R.drawable.ic_order_header_takeaway,
                    isSelected = selectedTab == 1,
                    label = "Take away",
                    backgroundColor = TakeAwayTabBgColor,
                    badgeColor = TakeAwayTabBadgeColor,
                    onClick = { onTabSelected(1) }
                )
            }
            if (allowedOrderTypes.any { it.orderType == 2 }) {
                OrderTypeTab(
                    modifier = Modifier.weight(.33f),
                    icon = R.drawable.ic_order_header_delivery,
                    label = "Delivery",
                    isSelected = selectedTab == 2,
                    backgroundColor = DeliveryTabBgColor,
                    badgeColor = DeliveryTabBadgeColor,
                    onClick = { onTabSelected(2) }
                )
            }
        }
    }
}

@Composable
private fun OrderModeSection(
    modifier: Modifier = Modifier,
    items: List<OrderMode>,
    selectedTab: Int,
    onOrderModeClick: (Int) -> Unit
) {
    val pages = items.chunked(6)

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(padding8)
    ) {
        items(pages) { pageItems ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                // split pageItems into 2 rows (3 items each)
                val row1 = pageItems.take(3)
                val row2 = pageItems.drop(3)

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    row1.forEach {
                        OrderModeItem(
                            orderMode = it,
                            selectedTab = selectedTab,
                            onOrderModeClick = onOrderModeClick
                        )
                    }
                }

                Spacer(modifier = Modifier.height(padding8))

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    row2.forEach {
                        OrderModeItem(
                            orderMode = it,
                            selectedTab = selectedTab,
                            onOrderModeClick = onOrderModeClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderModeItem(
    orderMode: OrderMode,
    selectedTab: Int,
    onOrderModeClick: (Int) -> Unit,
) {
    Card(
        modifier = Modifier
            .width(155.dp)
            .padding(start = padding8)
            .clickable(
                onClick = {
                    onOrderModeClick(orderMode.mOrderModeId)
                }
            ),
        shape = RoundedCornerShape(6.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppDimens.elevation4
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedTab == orderMode.mOrderModeId) AppDarkBlue else Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = AppDimens.padding8, vertical = AppDimens.padding12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = orderMode.orderModeTitle ?: "",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (selectedTab == orderMode.mOrderModeId) Color.White else AppDarkBlue,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
