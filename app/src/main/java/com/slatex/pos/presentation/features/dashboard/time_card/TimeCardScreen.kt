package com.slatex.pos.presentation.features.dashboard.time_card

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.calculateTotalBreakTime
import com.slatex.pos.core.utils.DateUtil.calculateTotalTime
import com.slatex.pos.core.utils.DateUtil.toFormattedDate
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.layout.RoundedBottomBox
import com.slatex.pos.presentation.features.dashboard.inner_pin_view.InnerPinScreen
import com.slatex.pos.theme.AllTabBgColor
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.CheckInButtonColor
import com.slatex.pos.theme.CheckOutButtonColor
import com.slatex.pos.theme.EndBreakButtonColor
import com.slatex.pos.theme.RefundedFilterColor
import com.slatex.pos.theme.StartBreakButtonColor

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun TimeCardScreen(viewModel: TimeCardViewModel = hiltViewModel()) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Force the PIN gate every time this screen becomes visible.
    // NavDisplay keeps ViewModel + saveable state across tab switches, so without this
    // the previous "pin success" state may be restored when returning to Time Card.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.displayPinView(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (uiState.isPinViewVisible) {
        InnerPinScreen(title = "Time Card", onPinSuccess = viewModel::onPinSuccess)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBgWhite)
        ) {
            // -------- DETAILS COLUMN --------

            RoundedBottomBox(
                modifier = Modifier
                    .padding(horizontal = AppDimens.padding16)
                    .fillMaxWidth(0.7f)
                    .align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding16),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10)
                ) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        text = uiState.checkInCheckOut?.clockInTime?.toFormattedDate()
                            ?: DateUtil.currentDateTime().toFormattedDate(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.width(AppDimens.padding8))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = AllTabBgColor,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(AppDimens.padding8),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = uiState.empDetails?.empName ?: "-",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            )
                        )
                        Text(
                            text = "ID:${(uiState.empDetails?.employeeId ?: "-")}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    if (uiState.checkInCheckOut != null) {
                        Column(
                            modifier = Modifier
                                .background(
                                    color = AppBgWhite,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(AppDimens.padding8),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (uiState.checkInCheckOut == null) "-" else uiState.checkInCheckOut
                                    ?.clockInTime
                                    ?.toFormattedDate(outputFormat = DateUtil.TIME_FORMAT)
                                    ?: "-",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "CHECK-IN",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CheckInButtonColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        Column(
                            modifier = Modifier
                                .background(
                                    color = AppBgWhite,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(AppDimens.padding8),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (!uiState.isClockIn) "00:00:00" else calculateTotalBreakTime(
                                    uiState.breakInBreakOutList
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "BREAK HRS",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = RefundedFilterColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }


                        Column(
                            modifier = Modifier
                                .background(
                                    color = AppBgWhite,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(AppDimens.padding8),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = uiState.totalHrs,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "TOTAL HRS.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

            }


            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppDimens.padding16),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(AppDimens.elevation4)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppDimens.padding16, vertical = AppDimens.padding8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.checkInCheckOut != null) {
                        CustomIconTextButton(
                            modifier = Modifier
                                .widthIn(min = AppDimens.padding50)
                                .padding(horizontal = AppDimens.padding8),
                            text = "Print",
                            icon = R.drawable.ic_printer_icon,
                            bgColor = Color.White,
                            iconColor = Color.Black,
                            textColor = Color.Black,
                            border = BorderStroke(1.dp, Color.LightGray),
                            onClick = viewModel::onPrintClick
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))

                    if (!uiState.isClockIn) {
                        CustomIconTextButton(
                            modifier = Modifier.widthIn(min = AppDimens.padding50),
                            text = "Check In",
                            icon = R.drawable.ic_checkin_img,
                            bgColor = CheckInButtonColor,
                            onClick = {
                                viewModel.clockIn()
                            },
                        )
                    } else {
                        if (uiState.isBreakIn) {
                            CustomIconTextButton(
                                modifier = Modifier.widthIn(min = AppDimens.padding50),
                                text = "End Break",
                                icon = R.drawable.ic_start_break_img,
                                bgColor = EndBreakButtonColor,
                                onClick = {
                                    viewModel.breakOut()
                                },
                            )
                        } else {
                            CustomIconTextButton(
                                modifier = Modifier.widthIn(min = AppDimens.padding50),
                                text = "Start Break",
                                icon = R.drawable.ic_start_break_img,
                                bgColor = StartBreakButtonColor,
                                onClick = {
                                    viewModel.breakIn()
                                },
                            )
                        }


                        Spacer(modifier = Modifier.width(AppDimens.padding8))

                        if (!uiState.isBreakIn) {
                            CustomIconTextButton(
                                modifier = Modifier.widthIn(min = AppDimens.padding50),
                                text = "Check Out",
                                icon = R.drawable.ic_checkout_img,
                                bgColor = CheckOutButtonColor,
                                onClick = {
                                    viewModel.clockOut()
                                },
                            )
                        }
                    }


                }


                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppDimens.padding8)
                ) {
                    if (uiState.checkInCheckOut != null) {
                        // header item
                        TimeCardListItem(
                            modifier = Modifier.fillMaxWidth(),
                            bg = AppBgWhite,
                            isHeader = true,
                            checkIn = "Check In",
                            breakIn = "Start Break",
                            breakOut = "End Break",
                            checkOut = "Check Out",
                            total = "Total Hrs"
                        )
                        Spacer(modifier = Modifier.padding(vertical = AppDimens.padding3))
                        // dummy row
                        TimeCardListItem(
                            modifier = Modifier.fillMaxWidth(),
                            bg = Color.White,
                            checkIn = uiState.checkInCheckOut
                                ?.clockInTime
                                ?.toFormattedDate(outputFormat = DateUtil.TIME_FORMAT)
                                ?: "-",
                            breakIn = "-",
                            breakOut = "-",
                            checkOut = "-",
                            total = "-"
                        )
                        Spacer(modifier = Modifier.padding(vertical = AppDimens.padding3))

                        // -------- LIST --------
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(
                                items = uiState.breakInBreakOutList,
                                key = { index, item ->
                                    // optional but recommended if list updates
                                    "${item.localBreakInBreakoutId}"
                                }
                            ) { index, breakItem ->

                                val rowBackground =
                                    if (index % 2 == 0) AppBgWhite else Color.White

                                TimeCardListItem(
                                    modifier = Modifier.fillMaxWidth(),
                                    bg = rowBackground,
                                    checkIn = "-",
                                    breakIn = breakItem.breakStartTime
                                        .takeIf { it != "0" }
                                        ?.toFormattedDate(outputFormat = DateUtil.TIME_FORMAT)
                                        ?: "-",
                                    breakOut = breakItem.breakEndTime
                                        .takeIf { it != "0" }
                                        ?.toFormattedDate(outputFormat = DateUtil.TIME_FORMAT)
                                        ?: "-",
                                    total = if (
                                        breakItem.breakEndTime.isNullOrEmpty() ||
                                        breakItem.breakEndTime == "0"
                                    ) {
                                        "-"
                                    } else {
                                        calculateTotalTime(
                                            breakItem.breakStartTime!!,
                                            breakItem.breakEndTime!!
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimeCardListItem(
    modifier: Modifier = Modifier,
    isHeader: Boolean = false,
    bg: Color,
    checkIn: String = "-",
    breakIn: String = "-",
    breakOut: String = "-",
    checkOut: String = "-",
    total: String = "-",
) {
    Row(
        modifier = Modifier
            .background(bg)
            .padding(vertical = AppDimens.padding12),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = checkIn,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = breakIn,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = breakOut,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = checkOut,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = total,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (total != "-" && !isHeader) Color.Red else Color.Black,
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f),
        )
    }
}