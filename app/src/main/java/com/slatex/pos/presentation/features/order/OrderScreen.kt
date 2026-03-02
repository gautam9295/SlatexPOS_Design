package com.slatex.pos.presentation.features.order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.features.base.BaseScreen
import com.slatex.pos.presentation.features.order.cart.OrderCartSectionViewModel
import com.slatex.pos.presentation.features.order.cart.ui.OrderCartSection
import com.slatex.pos.presentation.features.order.dialogs.open_item_dialog.OpenItemDialog
import com.slatex.pos.presentation.features.order.dialogs.weight_dialog.WeightItemDialog
import com.slatex.pos.presentation.features.order.menu.ui.MenuScreen
import com.slatex.pos.presentation.features.order.payment.ui.PaymentScreen
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.ButtonGreenColor
import com.slatex.pos.theme.ButtonLightPinkColor
import com.slatex.pos.theme.CheckInButtonColor
import com.slatex.pos.theme.orderCardCompletedStatusColour
import com.slatex.pos.theme.orderCardContactBgColor
import com.slatex.pos.theme.orderCardRefundedStatusColour

@Composable
fun OrderScreen(
    cartVm: OrderCartSectionViewModel = hiltViewModel(),
    viewModel: OrderViewModel = hiltViewModel(),
    allOrderData: AllOrderData,
    onBack: () -> Unit,
    onNavigateToExtraIngredient: (ItemListItem?, ItemCartModel?, OrderType) -> Unit,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartUiState by cartVm.cartUiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.openOrderScreen()
        val paymentStarted = when (PaymentStatus.from(allOrderData.paymentStatus)) {
            PaymentStatus.PLACED -> false
            PaymentStatus.PARTIALLY_PAID -> true
            PaymentStatus.COMPLETED -> true
            PaymentStatus.VOID -> false
            PaymentStatus.REFUNDED -> true
            PaymentStatus.COMPLIMENTARY -> false
        }

        if (allOrderData.mOrderModeId == 2 || paymentStarted) {
            viewModel.displayPaymentScreen(true)
        }
        viewModel.orderEvents.collect { event ->
            when (event) {
                is OrderEvent.NavigateToExtraIngredient -> {
                    onNavigateToExtraIngredient(
                        event.menuItem,
                        event.itemCartModel,
                        event.orderType
                    )
                }

                is OrderEvent.NavigateBack -> {
                    onBack()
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
                if (uiState.isPaymentScreen) {
                    cartVm.getAllOrderDataFromState()?.let {
                        PaymentScreen(
                            allOrderData = it,
                            onBack = {
                                cartVm.getAllOrderDataFromState()?.let { allOrderData ->
                                    val paymentStarted =
                                        when (PaymentStatus.from(allOrderData.paymentStatus)) {
                                            PaymentStatus.PLACED -> false
                                            PaymentStatus.PARTIALLY_PAID -> true
                                            PaymentStatus.COMPLETED -> true
                                            PaymentStatus.VOID -> false
                                            PaymentStatus.REFUNDED -> true
                                            PaymentStatus.COMPLIMENTARY -> false
                                        }
                                    if (allOrderData.mOrderModeId == 2 || paymentStarted) {
                                        onBack()
                                    } else {
                                        viewModel.displayPaymentScreen(false)
                                    }
                                }
                            },
                        )
                    }
                } else {
                    MenuScreen(
                        orderType = allOrderData.orderType,
                        onBack = {
                            if (cartVm.checkIsAnyChanges()) {
                                viewModel.displayCancelOrderDialog(true)
                            } else {
                                onBack()
                            }
                        },
                        onOpenItemButtonClick = { viewModel.displayOpenItemDialog(it) },
                        onMenuItemClick = { viewModel.onItemItemClick(it, allOrderData) },
                    )
                }
            }
            OrderCartSection(
                modifier = Modifier
                    .weight(Constants.APP_SPLIT_SECONDARY)
                    .fillMaxHeight(),
                viewModel = cartVm,
                allOrderData = allOrderData,
                isPaymentScreen = uiState.isPaymentScreen,
                onCartItemClick = {
                    onNavigateToExtraIngredient(null, it, OrderType.from(allOrderData.orderType))
                },
                onOrderFooterEvent = { viewModel.onOrderFooterEvent(it) },
            )
        }
        //region Order Overlay
        if (!uiState.isPaymentScreen) {
            when (val status = PaymentStatus.from(allOrderData.paymentStatus)) {
                PaymentStatus.VOID, PaymentStatus.COMPLETED, PaymentStatus.REFUNDED, PaymentStatus.COMPLIMENTARY -> {
                    OrderOverlay(
                        paymentStatus = status,
                        onGoBack = onBack
                    )
                }

                else -> {}
            }
        }
        if (uiState.isPaymentScreen &&
            cartUiState.allOrderData?.mOrderModeId == 2
            && cartUiState.allOrderData?.isAcceptOrder == "0") {

            PaymentOverlay(
                onGoBack = onBack,
                onAcceptOrder = {
                    viewModel.handleAcceptOrder(cartUiState.allOrderData!!)

                },
                onRejectOrder = {
                    viewModel.handleRejectOrder(
                        cartUiState.allOrderData!!,
                        context
                    )
                }
            )
        }
        //endregion

        //region Order Level Dialog
        if (uiState.showWeightDialog && uiState.selectedWeightItem != null) {
            WeightItemDialog(
                selectedWeightItem = uiState.selectedWeightItem!!,
                onDismiss = {
                    viewModel.displayWeightDialog(false, null)
                },
                onSubmit = { weightValue, totalValue ->
                    viewModel.onWeightDialogSubmit(
                        weightValue.toDouble(),
                        totalValue,
                        uiState.selectedWeightItem!!
                    )
                }
            )
        }

        if (uiState.showCancelOrderDialog) {
            CustomAlertDialog(
                title = "Order Discard",
                body = "Do you want to discard/cancel this order?",
                positiveButtonText = "Yes",
                negativeButtonText = "No",
                onDismiss = {
                    viewModel.displayCancelOrderDialog(false)
                },
                positiveCallback = {
                    viewModel.onCancelOrderClick()
                }
            )
        }

        if (uiState.showOpenItemDialog) {
            OpenItemDialog(
                onDismiss = { viewModel.displayOpenItemDialog(false) },
                onSubmit = { result ->
                    viewModel.onOpenItemSubmit(result)
                }
            )
        }

        //endregion
    }
}


@Composable
fun OrderOverlay(
    paymentStatus: PaymentStatus,
    onGoBack: () -> Unit
) {
    val title = remember {
        mutableStateOf(
            when (paymentStatus) {
                PaymentStatus.VOID -> "This order has already been marked as voided."
                PaymentStatus.COMPLETED -> "Paid Order"
                PaymentStatus.PLACED -> ""
                PaymentStatus.PARTIALLY_PAID -> ""
                PaymentStatus.REFUNDED -> "Refunded Order"
                PaymentStatus.COMPLIMENTARY -> "This order has already been marked as complimentary."
            }
        )
    }

    val color = remember {
        mutableStateOf(
            when (paymentStatus) {
                PaymentStatus.VOID -> ButtonLightPinkColor
                PaymentStatus.COMPLETED -> orderCardCompletedStatusColour
                PaymentStatus.PLACED -> Color(0xFFEC6C31)
                PaymentStatus.PARTIALLY_PAID -> Color(0xFFEC6C31)
                PaymentStatus.REFUNDED -> orderCardRefundedStatusColour
                PaymentStatus.COMPLIMENTARY -> ButtonGreenColor
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .pointerInput(Unit) {
                // Consume ALL touch events so they don't pass through
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            },
    ) {
        CustomIconTextButton(
            modifier = Modifier
                .widthIn(AppDimens.padding40)
                .padding(top = AppDimens.padding16, start = AppDimens.padding16),
            text = "Back",
            textColor = Color.Black,
            icon = R.drawable.ic_back_arrow,
            iconColor = Color.Black,
            bgColor = Color.White,
            onClick = onGoBack,
        )
        CustomButton(
            modifier = Modifier
                .wrapContentWidth()
                .align(Alignment.BottomCenter)
                .padding(
                    start = AppDimens.padding16,
                    end = AppDimens.padding16,
                    bottom = AppDimens.padding8
                ),
            text = title.value,
            bgColor = color.value,
            textColor = Color.Black,
            onClick = {}
        )
    }
}


@Composable
fun PaymentOverlay(
    onGoBack: () -> Unit,
    onAcceptOrder: () -> Unit,
    onRejectOrder: () -> Unit
) {


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .pointerInput(Unit) {
                // Consume ALL touch events so they don't pass through
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            },
    ) {
        CustomIconTextButton(
            modifier = Modifier
                .widthIn(AppDimens.padding40)
                .padding(top = AppDimens.padding8, start = AppDimens.padding8),
            text = "Back",
            textColor = Color.Black,
            icon = R.drawable.ic_back_arrow,
            iconColor = Color.Black,
            bgColor = Color.White,
            onClick = onGoBack,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomEnd)
                .padding(AppDimens.padding6),
            horizontalArrangement = Arrangement.End
        ) {

            CustomButton(
                text = "REJECT",
                bgColor = orderCardContactBgColor,
                textColor = Color.Black,
                onClick = onRejectOrder,
                modifier = Modifier.wrapContentWidth()
            )
            Spacer(modifier = Modifier.width(AppDimens.padding8))
            CustomButton(
                text = "ACCEPT",
                bgColor = CheckInButtonColor,
                onClick = onAcceptOrder,
                modifier = Modifier.wrapContentWidth()
            )
        }
    }
}
