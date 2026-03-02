package com.slatex.pos.presentation.features.auth.pin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.navigation.Screen
import com.slatex.pos.presentation.component.Keypad
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.TimeCardFlip
import com.slatex.pos.presentation.component.bottomsheet.TimeCardBottomSheet
import com.slatex.pos.presentation.component.bottomsheet.TimeCardState
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PinButtonColour
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinScreen(
    viewModel: PinViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackBarHostState = remember { SnackbarHostState() }

    // Bottom sheet controller
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current


    // ONE-TIME events from ViewModel
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PinEvent.ShowSnackbar -> {
                    snackBarHostState.showSnackbar(event.snackbarData)
                }

                is PinEvent.OpenBottomSheet -> {
                    if (event.wantToOpen) {
                        scaffoldState.bottomSheetState.expand()
                    } else {
                        scaffoldState.bottomSheetState.partialExpand()
                    }
                }

                is PinEvent.Logout -> {
                    onNavigate(Screen.Login)
                }


                PinEvent.NavigateHome -> {
                    onNavigate(Screen.Dashboard)
                }
            }
        }
    }


    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        sheetContainerColor = Color.White,
        sheetDragHandle = {},
        sheetShape = RoundedCornerShape(
            topStart = AppDimens.dialogCornerRadius,
            topEnd = AppDimens.dialogCornerRadius
        ),
        sheetContent = {
            if (state.isForTimeCard && state.empDetails != null) {
                // PASS the current timeCardState and wire callbacks to ViewModel
                TimeCardBottomSheet(
                    timeCardState = state.timeCardState,
                    empDetails = state.empDetails!!,
                    onCheckIn = {
                        viewModel.checkIn()
                    },
                    onCheckOut = {
                        viewModel.checkOut()
                    },
                    onStartBreak = {
                        viewModel.startBreak()
                    },
                    onEndBreak = {
                        viewModel.stopBreak()
                    },
                    onCloseSuccess = {
                        when (state.timeCardState) {
                            TimeCardState.CheckInSuccess,
                            TimeCardState.CheckOutSuccess,
                            TimeCardState.BreakStartSuccess,
                            TimeCardState.BreakEndSuccess,
                                -> {
                                viewModel.updateIsForTimeCard(false)
                            }

                            TimeCardState.CheckInOptions,
                            TimeCardState.CheckOutOptions,
                            TimeCardState.BreakOptions,
                            TimeCardState.BreakEndOptions,
                                -> {
                                viewModel.updateTimeCardState()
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
    ) { padding ->
        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackBarHostState
                ) { snackBarData ->
                    val vis = (snackBarData.visuals as SnackbarVisualsCustom)
                    SweetToastUtil.displayToastTypeWise(vis)
                }
            }
        ) { innerPadding ->

            if (state.isLoading) {
                LoadingView(onDismiss = {})
            }


            if (showDialog) {
                CustomAlertDialog(
                    title = "Logout",
                    body = "Are you sure you want logout?",
                    positiveButtonText = "Yes",
                    negativeButtonText = "No",
                    onDismiss = {
                        showDialog = false
                    },
                    positiveCallback = {
                        // implement logout here
                        viewModel.checkAnyEventIsPendingToProcess(context)
                    }
                )
            }
            if (state.isForTimeCard) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding50),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CustomIconButton(
                        modifier = Modifier
                            .size(AppDimens.drawerRowIconSize),
                        icon = R.drawable.ic_back_arrow,
                        iconColor = Color.Black,
                        bgColor = PinButtonColour
                    ) {
                        viewModel.updateIsForTimeCard(false)
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    CustomIconButton(
                        modifier = Modifier
                            .size(AppDimens.drawerRowIconSize),
                        icon = R.drawable.ic_logout,
                        iconColor = Color.Black,
                        bgColor = PinButtonColour
                    ) {
                        showDialog = true
                    }
                }


            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding50),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = { showDialog = true },
                        modifier = Modifier
                            .size(AppDimens.drawerRowIconSize)
                            .background(PinButtonColour, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_logout),
                            contentDescription = "Logout"
                        )
                    }
                }
            }


            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(innerPadding)
            ) {

                // LEFT SIDE – Time Card


                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {

                    TimeCardFlip(
                        state.isForTimeCard,
                        onOpenTimeCard = { fromButton ->
                            viewModel.updateIsForTimeCard(fromButton)
                        }
                    )
                }
                // RIGHT SIDE – PIN UI
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)) {
                        repeat(4) { index ->
                            val filled = index < state.pin.length
                            Box(
                                modifier = Modifier
                                    .size(AppDimens.pinBoxSize20)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) Color.Black else Color.LightGray,
                                        CircleShape
                                    )
                            )
                        }
                        if (state.pin.length == 4) {
                            viewModel.onSubmit()
                        }
                    }

                    Spacer(modifier = Modifier.height(AppDimens.padding50))

                    Keypad(
                        onNumberClick = viewModel::onNumberClick,
                        onDeleteClick = viewModel::onDeleteClick,
                        onDoneClick = viewModel::onSubmit
                    )
                }
            }
        }
    }
}
