package com.slatex.pos.presentation.features.dashboard.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.navigation.DashBoardScreenRoutes
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.layout.RoundedBottomBox
import com.slatex.pos.presentation.component.tablayout.FlowTabLayout
import com.slatex.pos.presentation.component.tablayout.dto.TabItem
import com.slatex.pos.presentation.features.dashboard.home.HomeEvent
import com.slatex.pos.presentation.features.dashboard.home.HomeViewModel
import com.slatex.pos.presentation.features.dashboard.home.OrderAcceptRejectEvent
import com.slatex.pos.presentation.features.dashboard.home.OrderUiModel
import com.slatex.pos.presentation.features.dashboard.home.canvas_section.HomeDineInSection
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppRed


@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateDashboard: (DashBoardScreenRoutes) -> Unit,
    onNewOrderClick: () -> Unit,
    onOrderItemClick: (AllOrderData) -> Unit,
    onTableClicked: (CanvasItem, AllOrderData?) -> Unit,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val orderList by viewModel.orderList.collectAsStateWithLifecycle()
    val context = LocalContext.current

    /* ---------- Events ---------- */

    LaunchedEffect(Unit) {
        viewModel.homeEvents.collect { event ->
            when (event) {
                is HomeEvent.TableClick ->
                    onTableClicked(event.canvasItem, event.allOrderData)
            }
        }
    }

    /* ---------- Content ---------- */

    HomeScreenContent(
        tabs = uiState.tabs,
        selectedTab = uiState.selectedTab,
        orderList = orderList,
        searchQuery = uiState.searchQuery,
        selectedStatus = uiState.selectedStatus,
        statusColorMap = uiState.statusColorMap,
        showFilterMenu = uiState.showFilterMenu,
        onTabSelected = viewModel::selectTab,
        onSearchChanged = viewModel::onSearchChange,
        onStatusClick = { viewModel.showFilterMenu(true) },
        onDismissRequest = { viewModel.showFilterMenu(false) },
        onMenuItemClick = viewModel::applyStatus,
        onNewOrderClick = onNewOrderClick,
        onOrderHistoryClick = {
            onNavigateDashboard(DashBoardScreenRoutes.OrderHistory)
        },
        onPrintClick = {
            onNavigateDashboard(DashBoardScreenRoutes.FailedPrint)
        },
        onOrderItemClick = onOrderItemClick,
        onTableClicked = viewModel::onTableClicked,
        onOrderAcceptRejectEvent = viewModel::orderAcceptRejectEvent
    )

    /* ---------- Dialogs ---------- */

    if (uiState.showAcceptOrderAlertDialog && uiState.allOrderData != null) {
        CustomAlertDialog(
            title = "Are you sure?",
            body = "You want to accept this order?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            onDismiss = {
                viewModel.displayAcceptDialog(false, null)
            },
            positiveCallback = {
                viewModel.handleAcceptOrder(uiState.allOrderData!!)
            }
        )
    }

    if (uiState.showRejectOrderAlertDialog && uiState.allOrderData != null) {
        CustomAlertDialog(
            title = "Are you sure?",
            body = "You want to reject this order?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            onDismiss = {
                viewModel.displayAcceptDialog(false, null)
            },
            positiveCallback = {
                viewModel.handleRejectOrder(
                    uiState.allOrderData!!,
                    context
                )
            }
        )
    }
}


@Composable
fun HomeScreenContent(
    tabs: List<TabItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    orderList: List<OrderUiModel>,
    searchQuery: String,
    selectedStatus: String,
    statusColorMap: Map<String, Color>,
    showFilterMenu: Boolean,
    onStatusClick: () -> Unit,
    onDismissRequest: () -> Unit,
    onMenuItemClick: (String) -> Unit,
    onSearchChanged: (String) -> Unit,
    onNewOrderClick: () -> Unit,
    onOrderHistoryClick: () -> Unit,
    onPrintClick: () -> Unit,
    onOrderItemClick: (AllOrderData) -> Unit,
    onTableClicked: (CanvasItem) -> Unit,
    onOrderAcceptRejectEvent: (OrderAcceptRejectEvent) -> Unit,
) {
    Scaffold(
        modifier = Modifier.background(AppBgWhite)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).background(AppBgWhite)) {
            Row(
                modifier = Modifier
                    .padding(horizontal = AppDimens.padding16)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomButton(
                    modifier = Modifier.weight(1.5f),
                    text = "Print",
                    bgColor = AppRed,
                    onClick = onPrintClick
                )

                Spacer(modifier = Modifier.size(AppDimens.padding16))

                RoundedBottomBox(modifier = Modifier.weight(7f)) {
                    FlowTabLayout(
                        modifier = Modifier.wrapContentWidth(),
                        tabs = tabs,
                        selectedTab = selectedTab,
                        onTabSelected = onTabSelected
                    )
                }

                Spacer(modifier = Modifier.size(AppDimens.padding16))

                CustomButton(
                    modifier = Modifier.weight(1.5f),
                    text = "New Order",
                    bgColor = AppDarkBlue,
                    onClick = onNewOrderClick
                )
            }
            if (selectedTab == 0) {
                HomeDineInSection(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppDimens.padding16),
                    isFromDialog = false,
                    onBack = {},
                    onTableClicked = onTableClicked,
                )
            } else {
                Card(
                    colors = CardDefaults.cardColors(Color.White),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppDimens.padding16),
                    elevation = CardDefaults.cardElevation(AppDimens.elevation4)
                ) {


                    Column(
                        modifier = Modifier.padding(
                            start = AppDimens.padding8,
                            end = AppDimens.padding8,
                            top = AppDimens.padding8
                        )
                    ) {

                        SearchBarRow(
                            searchQuery = searchQuery,
                            selectedStatus = selectedStatus,
                            statusColorMap = statusColorMap,
                            showFilterMenu = showFilterMenu,
                            onSearchChange = onSearchChanged,
                            onMenuItemClick = onMenuItemClick,
                            onHistoryClick = onOrderHistoryClick,
                            onStatusClick = onStatusClick,
                            onDismissRequest = onDismissRequest
                        )

                        Spacer(modifier = Modifier.height(AppDimens.padding8))
                        OrdersGrid(
                            orderList,
                            onItemClick = onOrderItemClick,
                            onOrderAcceptRejectEvent = onOrderAcceptRejectEvent
                        )
                    }


                }
            }

        }
    }
}
