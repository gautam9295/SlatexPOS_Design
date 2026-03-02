package com.slatex.pos.presentation.features.order.payment.seat.dialog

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.gson.Gson
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.RoundCheckboxWithText
import com.slatex.pos.presentation.component.appbar.AppBarAction
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.features.auth.login.LoginEvent
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun SplitBySeatDialog(
    initialItem: List<SplitOptionPayments>,
    allOrderData: AllOrderData,
    onDismiss: () -> Unit,
    onDone: (List<SplitOptionPayments>,List<OrderItemsItem>) -> Unit,
    viewModel: SplitBySeatDialogViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.initialize(allOrderData, initialItem)
        viewModel.events.collect { event ->
            when (event) {
                is SplitBySeatDialogEvent.Submit -> {
                    onDone(event.paymentOptionList,event.updatedItems)
                }
            }
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(AppBgWhite)
        ) {

            CommonAppBar(
                title = "Split by Seat",
                onBack = onDismiss,
                actions = listOf(
                    AppBarAction.Filled(
                        text = "Done",
                        bgColor = AppDarkBlue,
                        textColor = Color.White,
                        onClick = {
                            viewModel.onSubmitClick()
                        }
                    )
                )
            )

            SeatCardsRow(
                seatItems = uiState.seatItems,
                selectedSeat = uiState.selectedSeat,
                selectedItemIds = uiState.selectedItemIds,
                onSelectionChange = { seat, ids ->
                    viewModel.updateSelection(seat, ids)
                },
                onMoveSelectedToSeat = { targetSeat ->
                    viewModel.moveSelectedItemsToSeat(targetSeat)
                }
            )
        }
    }
}


@Composable
private fun SeatCardsRow(
    seatItems: Map<Int, List<SeatItemUi>>,
    selectedSeat: Int?,
    selectedItemIds: Set<String>,
    onSelectionChange: (Int?, Set<String>) -> Unit,
    onMoveSelectedToSeat: (Int) -> Unit,
) {

    val seats = seatItems.keys.sorted()
    val nextSeat = (seats.maxOrNull() ?: 0) + 1

    LazyRow(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.padding16),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)
    ) {

        items(seats) { seatNo ->
            SplitSeatCard(
                seatNo = seatNo,
                items = seatItems[seatNo].orEmpty(),
                selectedSeat = selectedSeat,
                selectedItemIds = selectedItemIds,
                onSelectionChange = onSelectionChange,
                onMoveHere = { onMoveSelectedToSeat(seatNo) }
            )
        }

        item {
            AddNewSeatCard(
                hasSelection = selectedSeat != null,
                onClick = { onMoveSelectedToSeat(nextSeat) }
            )
        }
    }
}

@Composable
private fun SplitSeatCard(
    seatNo: Int,
    items: List<SeatItemUi>,
    selectedSeat: Int?,
    selectedItemIds: Set<String>,
    onSelectionChange: (Int?, Set<String>) -> Unit,
    onMoveHere: () -> Unit,
) {

    Card(
        modifier = Modifier
            .width(AppDimens.commonChipCardWidth250)
            .fillMaxHeight()
            .padding(bottom = AppDimens.padding10),
        shape = RoundedCornerShape(AppDimens.radius8)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(AppDimens.padding10)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            AppDarkBlue,
                            RoundedCornerShape(AppDimens.radius8)
                        )
                        .fillMaxWidth()
                        .padding(horizontal = AppDimens.padding12, vertical = AppDimens.padding16)
                ) {
                    Text(
                        "Seat $seatNo",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(AppDimens.padding8))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
                ) {

                    items(items) { seatItem ->

                        val checked =
                            selectedSeat == seatNo &&
                                    seatItem.id in selectedItemIds

                        Row(
                            Modifier
                                .background(
                                    AppBgWhite,
                                    RoundedCornerShape(AppDimens.radius8)
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RoundCheckboxWithText(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppDimens.padding16),
                                text = seatItem.item.name.toText(),
                                textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.Black),
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        val newIds =
                                            if (selectedSeat == seatNo)
                                                selectedItemIds + seatItem.id
                                            else setOf(seatItem.id)

                                        onSelectionChange(seatNo, newIds)

                                    } else {
                                        val newIds = selectedItemIds - seatItem.id

                                        onSelectionChange(
                                            if (newIds.isEmpty()) null else seatNo,
                                            newIds
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (selectedSeat != null && selectedSeat != seatNo) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(color = Color.Black.copy(alpha = 0.2f))
                        .clickable { onMoveHere() }, Alignment.Center
                ) {
                    CustomButton(
                        text = "Move Here",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppDimens.padding24),
                        onClick = onMoveHere

                    )
                }
            }
        }
    }
}

@Composable
private fun AddNewSeatCard(
    hasSelection: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(AppDimens.commonChipCardWidth250)
            .fillMaxHeight()
            .padding(bottom = AppDimens.padding10)
            .let { if (hasSelection) it.clickable { onClick() } else it },
        shape = RoundedCornerShape(AppDimens.radius8)
    ) {

        Box(Modifier.fillMaxSize(), Alignment.Center) {

            CustomButton(
                text = "Add New",
                enabled = hasSelection,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.padding24),
                onClick = onClick

            )
        }
    }
}
