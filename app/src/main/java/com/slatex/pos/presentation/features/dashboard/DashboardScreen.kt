package com.slatex.pos.presentation.features.dashboard

import android.R.attr.entries
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.slatex.pos.R
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.navigation.DashBoardScreenRoutes
import com.slatex.pos.navigation.Screen
import com.slatex.pos.navigation.isSelectable
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.bottomsheet.TimeCardBottomSheet
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.drawer.CustomDrawer
import com.slatex.pos.presentation.component.drawer.dto.DrawerItem
import com.slatex.pos.presentation.component.drawer.dto.DrawerUser
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.CashVaultScreen
import com.slatex.pos.presentation.features.dashboard.home.canvas_section.HomeDineInDialog
import com.slatex.pos.presentation.features.dashboard.home.failed_print.FailedPrint
import com.slatex.pos.presentation.features.dashboard.home.order_history.OrderHistoryScreen
import com.slatex.pos.presentation.features.dashboard.home.ui.HomeScreen
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrder
import com.slatex.pos.presentation.features.dashboard.new_order.NewOrderOpenedFrom
import com.slatex.pos.presentation.features.dashboard.settings.SettingScreen
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.FloorManagementScreen
import com.slatex.pos.presentation.features.dashboard.settings.ordermodesettings.OrderModeSettingsScreen
import com.slatex.pos.presentation.features.dashboard.settings.printer_settings.PrinterSettingsScreen
import com.slatex.pos.presentation.features.dashboard.settings.terminalsettings.TerminalSettingsScreen
import com.slatex.pos.presentation.features.dashboard.summary.CommonSummaryScreen
import com.slatex.pos.presentation.features.dashboard.summary.SummaryScreen
import com.slatex.pos.presentation.features.dashboard.time_card.TimeCardScreen
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppDimens.drawerCollapsedWidth
import com.slatex.pos.theme.AppDimens.drawerExpandedWidth
import com.starmicronics.starmgsio.x.f
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
    onNewOrder: (AllOrderData) -> Unit,
    onOrderItemClick: (AllOrderData) -> Unit,
    onNavigate: (Screen) -> Unit
) {
    // Collect stable state from ViewModel
    val context = LocalContext.current


    // Stable back stack for navigation
    val backStack = remember {
        mutableStateListOf<DashBoardScreenRoutes>(DashBoardScreenRoutes.Home)
    }

    val scaffoldState = rememberBottomSheetScaffoldState()
    val snackBarHostState = remember { SnackbarHostState() }
    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        dashboardViewModel.openWelcomeScreen()
        dashboardViewModel.events.collect { event ->
            when (event) {
                is DashboardEvent.ShowSnackbar -> {
                    snackBarHostState.showSnackbar(event.snackbarData)
                }

                is DashboardEvent.OpenBottomSheet -> {
                    if (event.wantToOpen) {
                        scaffoldState.bottomSheetState.expand()
                    } else {

                        scaffoldState.bottomSheetState.partialExpand()

                    }
                }

                is DashboardEvent.StartOrder -> {
                    dashboardViewModel.showNewOrderDialog(
                        event.openedFrom,
                        true,
                        event.allOrderData
                    )
                }

                is DashboardEvent.NavigateMenu -> {
                    onOrderItemClick(event.allOrderData)
                }

                is DashboardEvent.Logout -> {
                    onNavigate(Screen.Pin)
                }
            }
        }
    }
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        sheetContainerColor = Color.White,
        sheetDragHandle = {},
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState
            ) { snackBarData ->
                val vis = (snackBarData.visuals as SnackbarVisualsCustom)
                SweetToastUtil.displayToastTypeWise(vis)
            }
        },
        sheetShape = RoundedCornerShape(
            topStart = AppDimens.dialogCornerRadius,
            topEnd = AppDimens.dialogCornerRadius
        ),
        sheetContent = {
            if (!state.showTimeCardDialog && state.empDetails != null) {
                // PASS the current timeCardState and wire callbacks to ViewModel
                TimeCardBottomSheet(
                    timeCardState = state.timeCardState,
                    empDetails = state.empDetails!!,
                    onCheckIn = {
                        dashboardViewModel.checkIn()
                    },
                    onCheckOut = {
                        dashboardViewModel.checkOut()
                    },
                    onStartBreak = {
                        dashboardViewModel.startBreak()
                    },
                    onEndBreak = {
                        dashboardViewModel.stopBreak()
                    },
                    onCloseSuccess = {
                        when (state.timeCardState) {
                            TimeCardState.CheckInSuccess,
                            TimeCardState.CheckOutSuccess,
                            TimeCardState.BreakStartSuccess,
                            TimeCardState.BreakEndSuccess,
                                -> {
                                dashboardViewModel.showTimeCardDialog(false)
                            }

                            TimeCardState.CheckInOptions,
                            TimeCardState.CheckOutOptions,
                            TimeCardState.BreakOptions,
                            TimeCardState.BreakEndOptions,
                                -> {
                                dashboardViewModel.updateTimeCardState()
                            }

                            else -> {}
                        }

                        scope.launch {
                            scaffoldState.bottomSheetState.partialExpand() // collapse to 0.dp
                        }
                    }
                )
            }
        }
    ) {
        Box(Modifier.fillMaxSize()) {

            // --- MAIN NAVIGATION CONTENT (does NOT depend on drawer state) ---

            if (state.isLoading) {
                LoadingView(onDismiss = {})
            }
            DashboardNav(
                backStack,
                onOrderItemClick = dashboardViewModel::onOrderItemClick,
                onNewOrderClick = dashboardViewModel::newOrderClick,
                onTableClicked = dashboardViewModel::tableClick,
                onOrderHistoryItemClick = dashboardViewModel::onOrderHistoryItemClick
            )
            // --- DRAWER & BACKGROUND ---
            DashboardDrawer(
                sidebarTop = state.sidebarTop,
                sidebarBottom = state.sidebarBottom,
                userInfo = state.userInfoTemp,
                backStack = backStack,
                onSync = { dashboardViewModel.syncTerminal(context) },
                onNoSale = { dashboardViewModel.openPhysicalCashDrawer() },
                onLogout = { dashboardViewModel.showLogoutDialog(true) }
            )

            if (state.showTimeCardDialog) {
                FingerprintPinDialog(
                    dashboardViewModel = dashboardViewModel,
                    modifier = Modifier,
                    onClose = { dashboardViewModel.showTimeCardDialog(false) }
                )
            }
            if (state.showNewOrderDialog) {
                NewOrder(
                    openedFrom = state.newOrderOpenedFrom,
                    allOrderData = state.allOrderData,
                    onClose = {
                        dashboardViewModel.showNewOrderDialog(state.newOrderOpenedFrom, false, null)
                    },
                    onNewOrder = {
//                        dashboardViewModel.showNewOrderDialog(false, null)
//                        onNewOrder(it)
                        if (it.orderType == OrderType.DINE_IN.type && (it.tableId ?: 0) <= 0) {
                            dashboardViewModel.showNewOrderDialog(
                                state.newOrderOpenedFrom,
                                false,
                                null
                            )
                            dashboardViewModel.displayHomeDineInDialog(
                                showHomeDineInDialog = true,
                                allOrderData = it
                            )
                        } else {
                            dashboardViewModel.showNewOrderDialog(
                                state.newOrderOpenedFrom,
                                false,
                                null
                            )
                            onNewOrder(it)
                        }
                    }
                )
            }
            if (state.showHomeDineInDialog && state.allOrderData != null) {
                HomeDineInDialog(
                    state.allOrderData!!,
                    onClose = {
                        dashboardViewModel.displayHomeDineInDialog(false, null)
                    },
                    onTableClicked = { allOrderData ->
                        dashboardViewModel.displayHomeDineInDialog(
                            showHomeDineInDialog = false,
                            allOrderData = null
                        )
                        onNewOrder(allOrderData)
                    }
                )
            }

            if (state.showLogoutDialog) {
                CustomAlertDialog(
                    title = "Logout",
                    body = "Are you sure you want logout?",
                    positiveButtonText = "Yes",
                    negativeButtonText = "No",
                    onDismiss = {
                        dashboardViewModel.showLogoutDialog(false)
                    },
                    positiveCallback = {
                        // implement logout here
                        dashboardViewModel.logout()
                    }
                )
            }

            if (state.showCashVaultAlertDialog) {
                CustomAlertDialog(
                    title = "End Session First",
                    body = "Please close the cash vault before starting a new order or reopening it",
                    positiveButtonText = "Yes",
                    negativeButtonText = "No",
                    onDismiss = {
                        dashboardViewModel.displayCashVaultDialog(false)
                    },
                    positiveCallback = {
                        // implement logout here
                        dashboardViewModel.displayCashVaultDialog(false)
                        backStack.apply {
                            clear()
                            add(DashBoardScreenRoutes.CashVault)
                        }
                    }
                )
            }

            if (state.showCheckInOutAlertDialog || state.showBreakInOutAlertDialog) {
                CustomAlertDialog(
                    title = "Time Card",
                    body = if (state.showCheckInOutAlertDialog) "you need to check in first before taking any orders." else "you need to break out first before taking any orders",
                    positiveButtonText = "Yes",
                    negativeButtonText = "No",
                    onDismiss = {
                        if (state.showCheckInOutAlertDialog) dashboardViewModel.displayCheckInOutAlertDialog(
                            false
                        ) else dashboardViewModel.displayBreakInOutAlertDialog(false)
                    },
                    positiveCallback = {
                        // implement logout here
                        if (state.showCheckInOutAlertDialog) dashboardViewModel.displayCheckInOutAlertDialog(
                            false
                        ) else dashboardViewModel.displayBreakInOutAlertDialog(false)
                        backStack.apply {
                            clear()
                            add(DashBoardScreenRoutes.TimeCard)
                        }
                    }
                )
            }


        }
    }
}

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
private fun DashboardNav(
    backStack: SnapshotStateList<DashBoardScreenRoutes>,
    onOrderItemClick: (AllOrderData) -> Unit,
    onTableClicked: (CanvasItem, AllOrderData?) -> Unit,
    onNewOrderClick: () -> Unit,
    onOrderHistoryItemClick: (AllOrderData) -> Unit,
) {
    // entryProvider is remembered so it is stable across recompositions
    val entries = remember {
        entryProvider {
            entry(DashBoardScreenRoutes.Home) {
                HomeScreen(
                    onNewOrderClick = onNewOrderClick,
                    onNavigateDashboard = {
                        when (it) {
                            DashBoardScreenRoutes.OrderHistory, DashBoardScreenRoutes.FailedPrint -> {
                                backStack += it
                            }

                            else -> {
                                backStack.clear()
                                backStack.add(it)
                            }
                        }
                    },
                    onOrderItemClick = onOrderItemClick,
                    onTableClicked = onTableClicked,
                )
            }

            entry<DashBoardScreenRoutes.OrderHistory> {
                OrderHistoryScreen(
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    },
                    onOrderHistoryItemClick = onOrderHistoryItemClick,
                )
            }
            entry<DashBoardScreenRoutes.FailedPrint> {
                FailedPrint(onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                })
            }
            entry(DashBoardScreenRoutes.TimeCard) {
                TimeCardScreen()
            }
            entry(DashBoardScreenRoutes.CashVault) {
                CashVaultScreen()
            }
            entry(DashBoardScreenRoutes.NoSale) { Text("Gift Card") }
            entry(DashBoardScreenRoutes.Summary) {
                SummaryScreen(
                    onBranchSummaryClick = {
                        backStack += DashBoardScreenRoutes.CommonSummary(isFromBranch = true)
                    },
                    onTerminalSummaryClick = {
                        backStack += DashBoardScreenRoutes.CommonSummary(isFromBranch = false)
                    }
                )
            }

            // Branch Summary Screen — receives argument
            entry<DashBoardScreenRoutes.CommonSummary> { entry ->
                CommonSummaryScreen(
                    isFromBranch = entry.isFromBranch,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    }
                )
            }

            entry(DashBoardScreenRoutes.Settings) {
                SettingScreen(
                    onTerminalSettingClick = {
                        backStack += DashBoardScreenRoutes.TerminalSetting
                    },
                    onPrinterSettingClick = {
                        backStack += DashBoardScreenRoutes.PrinterSetting
                    },
                    onFloorManagementClick = {
                        backStack += DashBoardScreenRoutes.FloorManagementSetting
                    },
                    onOrderModeSettingClick = {
                        backStack += DashBoardScreenRoutes.OrderModeSetting
                    }
                )
            }


            // Branch Summary Screen — receives argument
            entry<DashBoardScreenRoutes.TerminalSetting> {
                TerminalSettingsScreen(onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                })
            }
            entry<DashBoardScreenRoutes.OrderModeSetting> {
                OrderModeSettingsScreen(onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                })
            }
            entry<DashBoardScreenRoutes.PrinterSetting> {
                PrinterSettingsScreen(onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                })
            }
            entry<DashBoardScreenRoutes.FloorManagementSetting> {
                FloorManagementScreen(onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                })
            }


            entry(DashBoardScreenRoutes.GiftCard) { Text("Gift Card") }
            entry(DashBoardScreenRoutes.OnlineOrderSync) { Text("Online Order Sync") }
            entry(DashBoardScreenRoutes.Sync) { Text("Sync") }
        }
    }
    NavDisplay(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = drawerCollapsedWidth),
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entries,
        transitionSpec = {
            EnterTransition.None togetherWith ExitTransition.None
        },
        popTransitionSpec = {
            EnterTransition.None togetherWith ExitTransition.None
        },
        predictivePopTransitionSpec = {
            EnterTransition.None togetherWith ExitTransition.None
        },
    )
}


@Composable
private fun DashboardDrawer(
    sidebarTop: List<DrawerItem>,
    sidebarBottom: List<DrawerItem>,
    userInfo: UserInfoTemp,
    backStack: SnapshotStateList<DashBoardScreenRoutes>,
    onSync: () -> Unit,
    onNoSale: () -> Unit,
    onLogout: () -> Unit,
) {
    // Drawer state is local to this composable
    var drawerExpanded by remember { mutableStateOf(false) }

    // for inner routes the last main route is the main route so we need to keep it
    val currentRoute = when (val last = backStack.last()) {
        is DashBoardScreenRoutes.CommonSummary -> DashBoardScreenRoutes.Summary
        is DashBoardScreenRoutes.TerminalSetting -> DashBoardScreenRoutes.Settings
        is DashBoardScreenRoutes.FloorManagementSetting -> DashBoardScreenRoutes.Settings
        is DashBoardScreenRoutes.PrinterSetting -> DashBoardScreenRoutes.Settings
        is DashBoardScreenRoutes.OrderModeSetting -> DashBoardScreenRoutes.Settings
        is DashBoardScreenRoutes.OrderHistory -> DashBoardScreenRoutes.Home
        is DashBoardScreenRoutes.FailedPrint -> DashBoardScreenRoutes.Home
        else -> last
    }

    // BACKGROUND DIM (only recomposes on drawerExpanded change)
    AnimatedVisibility(
        visible = drawerExpanded,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable { drawerExpanded = false }
        )
    }

    // CUSTOM DRAWER
    CustomDrawer(
        expandedWidth = drawerExpandedWidth,
        collapsedWidth = drawerCollapsedWidth,
        itemsTop = sidebarTop,
        itemsBottom = sidebarBottom,
        user = DrawerUser(
            name = userInfo.userName,
            role = "Terminal - ${userInfo.terminalId}",
            icon = R.drawable.ic_home,
            logoutIcon = R.drawable.ic_sidebar_logout
        ),
        selectedKey = currentRoute,
        onItemClick = { route ->
            if (route.isSelectable() && backStack.last() != route) {
                backStack.clear()
                backStack += route
            } else if (!route.isSelectable()) {
                if (route == DashBoardScreenRoutes.Sync) onSync()
                if (route == DashBoardScreenRoutes.NoSale) onNoSale()
            }
            drawerExpanded = false
        },
        onLogoutClick = onLogout,
        onToggle = { drawerExpanded = it },
        forceExpanded = drawerExpanded
    )
}




