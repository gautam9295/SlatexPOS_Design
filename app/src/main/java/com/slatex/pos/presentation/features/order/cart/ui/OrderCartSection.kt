package com.slatex.pos.presentation.features.order.cart.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.hasRoleAccess
import com.slatex.pos.core.utils.extensions.toOrderType
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.SectionRow
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.dialog.DateTimePickerDialog
import com.slatex.pos.presentation.component.dividers.CustomDivider
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.component.swipe.ActionIcon
import com.slatex.pos.presentation.component.swipe.SwipeToRevealSide
import com.slatex.pos.presentation.component.swipe.SwipeableItemWithActions
import com.slatex.pos.presentation.component.text.CustomIconText
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrder
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrderOpenedFrom
import com.slatex.pos.presentation.features.order.cart.OrderCartSectionViewModel
import com.slatex.pos.presentation.features.order.dialogs.discount_dialog.DisCountItemDialog
import com.slatex.pos.presentation.features.order.dialogs.notes_dialog.NoteItemDialog
import com.slatex.pos.presentation.features.order.dialogs.payment_options_dialog.InvoicePrintOptionsDialog
import com.slatex.pos.presentation.features.order.dialogs.void_dialog.VoidItemDialog
import com.slatex.pos.presentation.features.order.payment.dialog.refund_dialog.RefundDeletePaymentDialog
import com.slatex.pos.presentation.features.order.payment.payment_details.PaymentDetailSection
import com.slatex.pos.theme.AllTabBgColor
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.ButtonGreenColor
import com.slatex.pos.theme.ButtonLightPinkColor
import com.slatex.pos.theme.ButtonYellowColor
import com.slatex.pos.theme.NotesActionColor
import com.slatex.pos.theme.TakeAwayTabBadgeColor
import com.slatex.pos.theme.TakeAwayTabBgColor
import com.slatex.pos.theme.WebTabBgColor
import com.slatex.pos.theme.orderCardCompletedStatusColour
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OrderCartSection(
    modifier: Modifier = Modifier,
    viewModel: OrderCartSectionViewModel,
    allOrderData: AllOrderData,
    isPaymentScreen: Boolean,
    onCartItemClick: (ItemCartModel) -> Unit,
    onOrderFooterEvent: (OrderFooterEvent) -> Unit,
) {
    val uiState by viewModel.cartUiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(allOrderData) {
        //Load All Taxes List to calculate
        if (uiState.allOrderData == null) {
            if (allOrderData.orderItems.isNotEmpty()) {
                //Existing Order
                viewModel.setAllOrderDataForExistingOrder(allOrderData)
            } else {
                viewModel.setAllOrderDataForNewOrder(allOrderData)
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                CartSectionEvent.NavigateBack -> {
                    onOrderFooterEvent(OrderFooterEvent.Send)
                }

                CartSectionEvent.NavigatePayment -> {
                    onOrderFooterEvent(OrderFooterEvent.Pay)
                }

                is CartSectionEvent.ShowSnackbar -> {
                    snackBarHostState.currentSnackbarData?.dismiss()
                    snackBarHostState.showSnackbar(event.snackbarData)
                }
            }
        }
    }
//    DisposableEffect(Unit) {
//        onDispose {
//            viewModel.clearStates()
//        }
//    }


    Column(modifier = modifier.fillMaxSize()) {
        if (uiState.displayPaymentDetails && isPaymentScreen) {
            PaymentDetailSection(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                itemList = (uiState.allOrderData?.orderPaymentDetails
                    ?: emptyList()).filter { it.transactionType != "3" },
                paymentDetailSectionAction = { viewModel.onPaymentDetailSectionAction(it) }
            )
            SnackbarHost(
                hostState = snackBarHostState
            ) { snackBarData ->
                val vis = (snackBarData.visuals as SnackbarVisualsCustom)
                SweetToastUtil.displayToastTypeWise(vis)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                MainHeader(
                    uiState.headerExpanded,
                    isPaymentScreen = isPaymentScreen,
                    allOrderData.orderType.toOrderType(),
                    uiState.allOrderData,
                    onOrderDetailButtonEvent = {
//                    if (it == OrderDetailButtonEvent.CustomerInfo)
//                        onOrderDetailButtonEvent(it)
//                    else
                        viewModel.onOrderDetailButtonEvent(it)
                    },
                    onMoreIconClicked = { viewModel.onToggleHeader() },
                    onCancelIconClicked = {
                        viewModel.onToggleHeader()
                    })


                // ================= TABLE HEADER =================
                CartHeaderSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            vertical = AppDimens.padding8,
                            horizontal = AppDimens.padding16
                        )
                )
                CustomDivider(
                    modifier = Modifier.padding(horizontal = AppDimens.padding8),
                )

                CartListSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    isPaymentScreen = isPaymentScreen,
                    cartItems = uiState.cartItemList,
                    onItemClick = onCartItemClick,
                    onSwipeButtonsEvent = viewModel::onSwipeButtonsEvent,
                    onCounterEvent = viewModel::onCounterEvent
                )
            }
        }


        OrderCartFooter(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
            allOrderData = allOrderData,
            uiState = uiState,
            isFromMenu = !isPaymentScreen,
            onToggleExpand = viewModel::onToggleFooter,
            onEvent = viewModel::onEvent,
            onTaxChange = viewModel::onTaxChange,
            onOrderFooterEvent = {
                if (it is OrderFooterEvent.Cancel)
                    onOrderFooterEvent(it)
                else
                    viewModel.onOrderFooterEvent(it)
            }
        )
    }
    if (uiState.showCustomerInfoDialog && uiState.allOrderData != null) {
        NewOrder(
            openedFrom = NewOrderOpenedFrom.UPDATE_ORDER,
            allOrderData = uiState.allOrderData,
            onClose = {
                viewModel.displayCustomerInfoDialog(false)
            },
            onNewOrder = {
                viewModel.onCustomerDetailUpdate(it)
            }
        )
    }

    if (uiState.showScheduleOrderDialog) {
        DateTimePickerDialog(
            maxDays = uiState.maxDays,
            onDismiss = {
                viewModel.dismissScheduleOrderDialog()
            },
            onConfirm = { dateTime ->
                viewModel.onScheduleOrderClick(dateTime, false)
            }
        )
    }

    if (uiState.showComplimentaryOrderDialog) {
        CustomAlertDialog(
            title = "Complimentary Order",
            body = "Do you want to mark this Order as complimentary?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            onDismiss = {
                viewModel.displayComplimentaryOrderDialog(false)
            },
            positiveCallback = {
                viewModel.onOrderComplimentaryBtnClick()
            }
        )
    }

    if (uiState.showVoidOrderDialog) {
        VoidItemDialog(
            title = "Void Order",
            onDismiss = { viewModel.displayVoidOrderDialog(false) },
            onSubmit = { reason, other ->
                viewModel.onOrderVoidBtnClick(reason.reasonName.toText())
                // handle submit
            }
        )
    }

    if (uiState.showComplimentaryItemDialog && uiState.selectedItemForSwipeGesture != null) {
        CustomAlertDialog(
            title = "Complimentary Item",
            body = "Do you want to mark this item as complimentary?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            onDismiss = {
                viewModel.displayComplimentaryItemDialog(false)
            },
            positiveCallback = {
                viewModel.onItemComplimentaryDialogSubmitClick(uiState.selectedItemForSwipeGesture!!)
            }
        )
    }
    if (uiState.showVoidItemDialog && uiState.selectedItemForSwipeGesture != null) {
        VoidItemDialog(
            onDismiss = { viewModel.displayVoidItemDialog(false) },
            onSubmit = { reason, other ->
                viewModel.onItemVoidDialogSubmitClick(
                    uiState.selectedItemForSwipeGesture!!,
                    reason.reasonName.toText()
                )
                // handle submit
            }
        )
    }
    if (uiState.showNotesItemDialog && uiState.selectedItemForSwipeGesture != null) {
        NoteItemDialog(
            subTitle = uiState.selectedItemForSwipeGesture?.itemName.toText(),
            oldNotes = uiState.selectedItemForSwipeGesture?.itemNotes.toText(),
            onDismiss = { viewModel.displayNotesDialog(false) },
            onSubmit = { notes ->
                viewModel.onNotesDialogSubmitClick(notes, uiState.selectedItemForSwipeGesture!!)
                // handle submit
            }
        )
    }
    if (uiState.showDiscountItemDialog && uiState.selectedItemForSwipeGesture != null) {
        DisCountItemDialog(
            item = uiState.selectedItemForSwipeGesture!!,
            onDismiss = {
                viewModel.displayDiscountItemDialog(false)
            },
            onClear = { itemCartModel ->
                viewModel.onItemDiscountClearOrSubmit(itemCartModel)
            },
            onSubmit = { itemCartModel ->
                viewModel.onItemDiscountClearOrSubmit(itemCartModel)
            }
        )
    }

    if (uiState.showRefundPaymentDialog && uiState.selectedPaymentForRefund != null) {
        RefundDeletePaymentDialog(
            payment = uiState.selectedPaymentForRefund!!,
            isDeleteMode = uiState.isRefundDeleteMode,
            onDismiss = { viewModel.dismissRefundPaymentDialog() },
            onSubmit = { refundAmt, refundTip, reason ->
                viewModel.onRefundDeleteSubmit(refundAmt, refundTip, reason)
            }
        )
    }
    uiState.alertDialog?.let {
        CustomAlertDialog(
            title = it.title,
            body = it.message,
            positiveButtonText = it.positiveText,
            negativeButtonText = it.negativeText.takeIf { it != null } ?: "",
            positiveCallback = it.onPositiveClick,
            negativeCallback = it.onNegativeClick,
            onDismiss = {}
        )
    }
}

@Composable
private fun MainHeader(
    isExpanded: Boolean,
    isPaymentScreen: Boolean,
    orderType: String,
    allOrderData: AllOrderData?,
    onOrderDetailButtonEvent: (OrderDetailButtonEvent) -> Unit,
    onMoreIconClicked: () -> Unit,
    onCancelIconClicked: () -> Unit,
) {


    if (isExpanded) {
        // ✅ EXPANDED → FULL HEIGHT COLUMN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppDimens.padding16),
        ) {

            // HEADER ROW
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.padding3),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Order Detail (${orderType})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    modifier = Modifier
                        .size(AppDimens.iconSize16)
                        .clickable { onCancelIconClicked() }
                )
            }


            Spacer(modifier = Modifier.height(AppDimens.padding6))
            // ================= INFO SECTION =================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding10)
            ) {

                Row {
                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_order_invoice,
                        text = allOrderData?.invoiceNo?.takeIf { it.isNotBlank() } ?: "-"
                    )

                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_ticket,
                        text = allOrderData?.ticketNo?.takeIf { it.isNotBlank() } ?: "-"
                    )
                }

                Row {
                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_order_header_dinein,
                        text = allOrderData?.tableName?.takeIf { it.isNotBlank() } ?: "-"
                    )

                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_order_calender,
                        text = if (!allOrderData?.orderDateTime.isNullOrEmpty()) allOrderData.orderDateTime.utcToLocal() else "-"
                    )
                }

                Row {
                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_user,
                        text = allOrderData?.userName?.takeIf { it.isNotBlank() }
                            ?: "Customer Name"
                    )

                    CustomIconText(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_phone,
                        text = allOrderData?.phoneNumber?.takeIf { it.isNotBlank() }
                            ?: "(XXX) XXX XXXX"
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppDimens.padding6))

            CustomDivider()

            Spacer(modifier = Modifier.height(AppDimens.padding6))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding8)
            ) {

                Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)) {

                    CustomOutlinedButton(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_customer_info,
                        text = "Customer Info",
                        onClick = {
                            onOrderDetailButtonEvent(OrderDetailButtonEvent.CustomerInfo)
                        })
                    CustomOutlinedButton(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_compliemantry,
                        text = "Complimentary",
                        onClick = {
                            onOrderDetailButtonEvent(OrderDetailButtonEvent.Complimentary)
                        })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)) {
                    CustomOutlinedButton(
                        modifier = Modifier.weight(1f),
                        icon = R.drawable.ic_calender_info,
                        text = "Schedule Order",
                        onClick = {
                            onOrderDetailButtonEvent(OrderDetailButtonEvent.Schedule)
                        })
                    Spacer(modifier = Modifier.weight(1f))
//                    CustomOutlinedButton(
//                        modifier = Modifier.weight(1f),
//                        icon = R.drawable.ic_transfer_order,
//                        text = "Transfer Order",
//                        onClick = {
//                            onOrderDetailButtonEvent(OrderDetailButtonEvent.TransferOrder)
//                        })

                }
            }

        }

    } else {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Order Detail (${orderType})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            if (!isPaymentScreen) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(AppDimens.iconSize16)
                        .clickable { onMoreIconClicked() }
                )
            }

        }


    }
}

@Composable
fun CartHeaderSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(Constants.NAME_WEIGHT),
            text = "Name",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            ),
        )
        Text(
            modifier = Modifier.weight(Constants.QTY_WEIGHT),
            text = "Qty",
            style = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            ),
        )
        Text(
            modifier = Modifier.weight(Constants.PRICE_WEIGHT),
            text = "Price",
            style = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.End,
                fontWeight = FontWeight.Bold
            ),
        )
    }
}

@Composable
fun CartListSection(
    isPaymentScreen: Boolean,
    modifier: Modifier = Modifier,
    cartItems: List<SectionRow>,
    onItemClick: (ItemCartModel) -> Unit,
    onSwipeButtonsEvent: (SwipeButtonsEvent) -> Unit,
    onCounterEvent: (ItemCartModel, CustomCounterEvent) -> Unit,
) {
    // 🔹 Keeps track of which item is currently opened
    var openedItemId by remember { mutableStateOf<Pair<Int, SwipeToRevealSide>?>(null) }

    // 🔹 Triggers swipe reset
    var swipeResetKey by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier.clipToBounds(),
        verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
    ) {
        itemsIndexed(
            cartItems,
//            key = { row ->
//                when (row) {
//                    is SectionRow.Header -> "header_${row.title}"
//                    is SectionRow.Item -> "item_${row.item.itemID}${row.item.localGeneratedItemId}" // 👈 MUST be unique
//                }
//            }
        ) { itemsIndexed, itemType ->
            when (itemType) {
                is SectionRow.Header -> {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = AppDimens.padding8,
                                horizontal = AppDimens.padding16
                            ),
                        text = itemType.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }

                is SectionRow.Item -> {
                    if (!isPaymentScreen) {
                        val itemId = itemType.item.itemID
                        val localGenItemId = itemType.item.localGeneratedItemId
                        SwipeableItemWithActions(
                            modifier = Modifier.fillMaxWidth(),
                            // 🔹 Only one item open at a time
                            revealedSide = if (openedItemId?.first == itemsIndexed)
                                openedItemId?.second ?: SwipeToRevealSide.START
                            else
                                SwipeToRevealSide.NONE,
                            isSwipeEnabled = itemType.item.isVoidItem != 1 && itemType.item.isComplementary != 1,
                            resetKey = swipeResetKey,
                            startActions = {
                                ActionIcon(
                                    modifier = Modifier.fillMaxHeight(),
                                    backgroundColor = WebTabBgColor,
                                    icon = R.drawable.ic_discount,
                                    contentDescription = "Discount",
                                    tint = orderCardCompletedStatusColour,
                                    onClick = {
                                        onSwipeButtonsEvent(SwipeButtonsEvent.Discount(itemType.item))
                                        swipeResetKey++
                                        openedItemId = null
                                    }
                                )

                                ActionIcon(
                                    modifier = Modifier.fillMaxHeight(),
                                    backgroundColor = AllTabBgColor,
                                    icon = R.drawable.ic_sidebar_pin,
                                    contentDescription = "Notes",
                                    tint = NotesActionColor,
                                    onClick = {
                                        onSwipeButtonsEvent(SwipeButtonsEvent.Notes(itemType.item))
                                        swipeResetKey++
                                        openedItemId = null
                                    }
                                )
                            },
                            endActions = {

                                ActionIcon(
                                    modifier = Modifier.fillMaxHeight(),
                                    backgroundColor = WebTabBgColor,
                                    icon = R.drawable.ic_compliemantry,
                                    contentDescription = "Complimentary",
                                    tint = orderCardCompletedStatusColour,
                                    onClick = {
                                        onSwipeButtonsEvent(SwipeButtonsEvent.Complimentary(itemType.item))
                                        swipeResetKey++
                                        openedItemId = null
                                    }
                                )

                                ActionIcon(
                                    modifier = Modifier.fillMaxHeight(),
                                    backgroundColor = TakeAwayTabBgColor,
                                    icon = R.drawable.ic_delete_icon,
                                    contentDescription = "Delete",
                                    tint = TakeAwayTabBadgeColor,
                                    onClick = {
                                        onSwipeButtonsEvent(SwipeButtonsEvent.Void(itemType.item))
                                        swipeResetKey++
                                        openedItemId = null
                                    }
                                )
                            },
                            onExpanded = { side ->
                                openedItemId = Pair(itemsIndexed, side)  // 👈 TRACK OPENED ITEM
                                Logger.i("Swipe", "Opened: $side")
                            },
                            onCollapsed = {
                                if (openedItemId?.first == itemsIndexed) {
                                    openedItemId = null
                                }
                            }
                        ) {
                            CartItem(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppDimens.padding8),
                                cartItemType = CartItemFor.MENU,
                                item = itemType.item,
                                onItemClick = onItemClick,
                                onCounterEvent = onCounterEvent
                            )
                        }
                    } else {
                        CartItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppDimens.padding8),
                            cartItemType = CartItemFor.PAYMENT,
                            item = itemType.item,
                            onItemClick = onItemClick,
                            onCounterEvent = onCounterEvent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCartFooter(
    modifier: Modifier = Modifier,
    allOrderData: AllOrderData,
    uiState: CartUiState,
    isFromMenu: Boolean,
    onToggleExpand: () -> Unit,
    onEvent: (ChargesEvent) -> Unit,
    onTaxChange: (TaxDetails) -> Unit,
    onOrderFooterEvent: (OrderFooterEvent) -> Unit,
) {
    Column(
        modifier = modifier
            .background(color = AppDarkBlue, shape = RoundedCornerShape(AppDimens.radius8))
//            .padding(AppDimens.padding8)
    ) {

        val rotation by animateFloatAsState(
            targetValue = if (!uiState.expanded) 180f else 0f,
            animationSpec = tween(durationMillis = 250),
            label = "arrowRotation"
        )
        // ================= EXPANDED CONTENT =================
        AnimatedVisibility(visible = uiState.expanded && !uiState.headerExpanded) {

            Box(modifier = Modifier.fillMaxWidth()) {
                val paymentStarted =
                    when (PaymentStatus.from(uiState.allOrderData?.paymentStatus ?: 1)) {
                        PaymentStatus.PLACED -> false
                        PaymentStatus.PARTIALLY_PAID,
                        PaymentStatus.COMPLETED,
                        PaymentStatus.VOID,
                        PaymentStatus.REFUNDED,
                        PaymentStatus.COMPLIMENTARY -> true
                    }
                Column(modifier = Modifier.padding(horizontal = AppDimens.padding8)) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AppDimens.padding8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            modifier = Modifier.weight(Constants.NAME_WEIGHT),
                            text = "Sub Total",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                        )
                        Text(
                            modifier = Modifier.weight(Constants.QTY_WEIGHT),
                            text = uiState.subTotalCount.toText(),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textAlign = TextAlign.Center,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                        )
                        Text(
                            modifier = Modifier.weight(Constants.PRICE_WEIGHT),
                            text = uiState.subTotalAmount,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textAlign = TextAlign.End,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                        )
                    }

                    ChargesListItem(
                        modifier = Modifier.fillMaxWidth(),
                        model = uiState.toChargesListItemDto(
                            ChargesType.DISCOUNT,
                            enabled = hasRoleAccess(RoleAccess.ApplyDiscountsOrder.id)
                        ),
                        onEvent = onEvent
                    )

                    if (allOrderData.orderType == OrderType.TAKEAWAY.type || allOrderData.orderType == OrderType.DELIVERY.type) {
                        ChargesListItem(
                            modifier = Modifier.fillMaxWidth(),
                            model = uiState.toChargesListItemDto(
                                ChargesType.PACKAGING,
                                enabled = hasRoleAccess(RoleAccess.RemovePackaging.id)
                            ),
                            onEvent = onEvent
                        )
                    }
                    if (allOrderData.orderType == OrderType.DELIVERY.type) {
                        ChargesListItem(
                            modifier = Modifier.fillMaxWidth(),
                            model = uiState.toChargesListItemDto(
                                ChargesType.DELIVERY,
                                enabled = hasRoleAccess(RoleAccess.RemoveDelivery.id)
                            ),
                            onEvent = onEvent
                        )
                    }
                    if (allOrderData.orderType == OrderType.DINE_IN.type && uiState.displayGratuityLayout) {
                        ChargesListItem(
                            modifier = Modifier.fillMaxWidth(),
                            model = uiState.toChargesListItemDto(
                                ChargesType.GRATUITY,
                                enabled = hasRoleAccess(RoleAccess.RemoveGratuity.id)
                            ),
                            onEvent = onEvent
                        )
                    }

                    LazyColumn {
                        items(
                            items = uiState.taxesList,
                            key = { it.groupTaxId ?: 0 } // use a stable unique key
                        ) { tax ->
                            TaxListItem(
                                tax,
                                onCheckChanged = onTaxChange
                            )
                        }
                    }

                }
                if (paymentStarted) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                color = Color.Gray.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(AppDimens.radius8)
                            )
                            .pointerInput(Unit) {
                                // Consume ALL touch events so they don't pass through
                                awaitPointerEventScope {
                                    while (true) {
                                        awaitPointerEvent()
                                    }
                                }
                            },
                    ) {}
                }
            }
        }

        // ================= TOTAL CARD =================
        if (!uiState.displayPaymentDetails) {
            Spacer(modifier = Modifier.height(AppDimens.padding8))
            Box(
                modifier = Modifier
                    .padding(horizontal = AppDimens.padding8)
                    .fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(AppDimens.radius12)
                    )
                    .clickable { onToggleExpand() }
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding12),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        painter = painterResource(R.drawable.ic_down_arrow),
                        contentDescription = null,
                        modifier = Modifier.rotate(rotation)
                    )

                    Spacer(modifier = Modifier.width(AppDimens.padding6))

                    Text(
                        text = "Total",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = uiState.grandTotal,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        if (isFromMenu) {

            // =================MENU ACTION BUTTONS =================
            Row(
                modifier = Modifier
                    .padding(AppDimens.padding8)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
            ) {
                if (allOrderData.sessionId == "") {
                    CustomButton(
                        modifier = Modifier.weight(1f),
                        text = "Cancel",
                        bgColor = ButtonLightPinkColor,
                        textColor = Color.Black,
                        onClick = {
                            onOrderFooterEvent(OrderFooterEvent.Cancel(uiState.cartItemList.isNotEmpty()))
                        }
                    )
                } else {
                    CustomButton(
                        modifier = Modifier.weight(1f),
                        text = "Void",
                        enabled = hasRoleAccess(RoleAccess.VoidOrderRole.id),
                        bgColor = ButtonLightPinkColor,
                        textColor = Color.Black,
                        onClick = {
                            if (hasRoleAccess(RoleAccess.VoidOrderRole.id)) {
                                onOrderFooterEvent(OrderFooterEvent.Void)
                            }
                        }
                    )
                }

                CustomButton(
                    modifier = Modifier.weight(1f),
                    text = "Send",
                    bgColor = ButtonYellowColor,
                    textColor = Color.Black,
                    onClick = {
                        onOrderFooterEvent(OrderFooterEvent.Send)
                    }
                )

                CustomButton(
                    modifier = Modifier.weight(1f),
                    text = "Pay",
                    bgColor = ButtonGreenColor,
                    textColor = Color.Black,
                    onClick = {
                        onOrderFooterEvent(OrderFooterEvent.Pay)
                    }
                )
            }

        } else {
            // =================PAYMENT ACTION BUTTONS =================
            Row(
                modifier = Modifier
                    .padding(AppDimens.padding8)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
            ) {

                CustomIconTextButton(
                    modifier = Modifier.weight(1f),
                    text = "KOT",
                    textColor = Color.Black,
                    enabled = hasRoleAccess(RoleAccess.ReprintKot.id),
                    icon = R.drawable.ic_printer_icon,
                    iconColor = Color.Black,
                    bgColor = ButtonGreenColor,
                    spacerWidth = AppDimens.padding8,
                    onClick = {
                        if (hasRoleAccess(RoleAccess.ReprintKot.id)) {
                            onOrderFooterEvent(OrderFooterEvent.Kot)
                        }
                    }
                )

                CustomIconTextButton(
                    modifier = Modifier.weight(1f),
                    text = "Print",
                    spacerWidth = AppDimens.padding8,
                    enabled = hasRoleAccess(RoleAccess.ReprintInvoice.id),
                    icon = R.drawable.ic_printer_icon,
                    textColor = Color.Black,
                    iconColor = Color.Black,
                    bgColor = Color.White,
                    onClick = {
                        if (hasRoleAccess(RoleAccess.ReprintInvoice.id)) {
                            onOrderFooterEvent(OrderFooterEvent.Print)
                        }
                    }
                )

                CustomIconTextButton(
                    modifier = Modifier.weight(1f),
                    text = if (uiState.displayPaymentDetails) "Cancel" else "More",
                    spacerWidth = AppDimens.padding8,
                    textColor = Color.Black,
                    icon = R.drawable.ic_more_amount,
                    iconColor = Color.Black,
                    bgColor = ButtonLightPinkColor,
                    onClick = {
                        onOrderFooterEvent(OrderFooterEvent.More(!uiState.displayPaymentDetails))

                    }
                )
            }


        }
    }

}
