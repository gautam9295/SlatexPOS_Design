package com.slatex.pos.presentation.features.order.dialogs.payment_options_dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.R
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.dividers.CustomDivider
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun InvoicePrintOptionsDialog(
    title: String = "Invoice Print Options",
    paymentList: List<Int>,
    viewModel: InvoicePrintOptionsViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onPrintBySeat: () -> Unit,
    onCombine: () -> Unit,
    onPrintSelectedSeats: (List<Int>) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.setSeats(paymentList)

        viewModel.events.collect { event ->
            when (event) {
                InvoicePrintEvent.PrintBySeat -> onPrintBySeat()
                InvoicePrintEvent.Combine -> onCombine()
                is InvoicePrintEvent.PrintSelectedSeats ->
                    onPrintSelectedSeats(event.seats)
            }
        }
    }

    Dialog(onDismissRequest = {
        viewModel.clearSelection()
        onDismiss()
    }) {

        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
        ) {

            Column(modifier = Modifier.padding(AppDimens.padding8)) {

                DialogHeaderRow(
                    modifier = Modifier.padding(horizontal = AppDimens.padding16),
                    title = title,
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        viewModel.clearSelection()
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))


                var rowHeightPx by remember { mutableStateOf(0) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppBgWhite, RoundedCornerShape(AppDimens.radius8))
                        .padding(AppDimens.padding8)
                        .onGloballyPositioned { coordinates ->
                            rowHeightPx = coordinates.size.height
                        },
                    verticalAlignment = Alignment.Top
                ) {

                    /* ---------- AUTO ---------- */
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Auto", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(AppDimens.padding16))

                        CustomButton(
                            text = "Print By Seat",
                            bgColor = AppDarkBlue,
                            onClick = viewModel::onPrintBySeat,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )

                        Spacer(modifier = Modifier.height(AppDimens.padding12))

                        CustomButton(
                            text = "Combine",
                            bgColor = AppDarkBlue,
                            onClick = viewModel::onCombine,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )
                    }

                    if (rowHeightPx > 0) {
                        CustomDivider(
                            isVertical = true,
                            modifier = Modifier.height(
                                with(LocalDensity.current) { rowHeightPx.toDp() }
                            )
                        )
                    }

                    /* ---------- MANUAL ---------- */
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Manual", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(AppDimens.padding16))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                            verticalArrangement = Arrangement.spacedBy(AppDimens.padding16),
                            modifier = Modifier.wrapContentSize().padding(horizontal = AppDimens.padding12)
                        ) {
                            items(uiState.seats) { seat ->
                                SeatItem(
                                    value = seat,
                                    isSelected = uiState.selectedSeats.contains(seat),
                                    onClick = { viewModel.onSeatClick(seat) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AppDimens.padding20))

                        CustomButton(
                            text = "Print Selected Seats",
                            bgColor = AppDarkBlue,
                            onClick = viewModel::onPrintSelectedSeats,
                            modifier = Modifier.fillMaxWidth(0.9f)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun DialogHeaderRow(
    modifier: Modifier = Modifier,
    title: String,
    icon: Int,
    onIconClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier
                .size(AppDimens.iconSize16)
                .clickable { onIconClick() }
        )
    }
}

@Composable
fun SeatItem(
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelected) AppDarkBlue else Color.White,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clickable { onClick() }
            .padding(
                horizontal = AppDimens.padding12,
                vertical = AppDimens.padding10
            ),
        contentAlignment = Alignment.Center
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            Icon(
                painter = painterResource(R.drawable.ic_user),
                contentDescription = null,
                tint = if (isSelected) Color.White else Color.Black,
                modifier = Modifier.size(AppDimens.iconSize16)
            )

            Spacer(modifier = Modifier.width(AppDimens.padding8))

            Text(
                text = value.toString(),
                color = if (isSelected) Color.White else Color.Black,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

