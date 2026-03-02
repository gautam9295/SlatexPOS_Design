package com.slatex.pos.presentation.features.dashboard.home.failed_print


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.domain.dto.print.PrintJobType
import com.slatex.pos.presentation.component.appbar.AppBarAction
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.button.OutlineIconButton
import com.slatex.pos.presentation.features.dashboard.home.failed_print.dialog.FailedPrintDialog
import com.slatex.pos.presentation.features.dashboard.home.failed_print.dto.FailedPrintAction
import com.slatex.pos.presentation.features.dashboard.home.failed_print.dto.PrintListItemDto
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.DineInTabBadgeColor
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.TakeAwayTabBadgeColor

@Composable
fun FailedPrint(
    viewModel: FailedPrintViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        CommonAppBar(
            "Failed Print", onBack = onBack, actions = listOf(
                AppBarAction.Outlined(
                    text = "Retry All",
                    bgColor = Color.White,
                    borderColor = AppDarkBlue,
                    textColor = AppDarkBlue,
                    onClick = viewModel::onRetryAllClick
                ),
                AppBarAction.Filled(
                    text = "Clear All",
                    bgColor = AppDarkBlue,
                    textColor = Color.White,
                    onClick = viewModel::onClearAllClick
                )
            )
        )


        Card(
            colors = CardDefaults.cardColors(Color.White),
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = AppDimens.padding16,
                    end = AppDimens.padding16,
                    bottom = AppDimens.padding16
                ),
            elevation = CardDefaults.cardElevation(AppDimens.elevation2)
        ) {


            Column(
                modifier = Modifier
            ) {
                Header(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppBgWhite)

                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    itemsIndexed(state.itemList, key = { _, item -> item.id }) { index, item ->
                        val backgroundColor =
                            if (index % 2 == 0) Color.White else AppBgWhite
                        ListItem(
                            modifier = Modifier.background(color = backgroundColor),
                            item = item,
                            onItemAction = FailedPrintAction(
                                onItemPrint = { id ->
                                    viewModel.printItem(id)
                                },
                                onItemClear = { id ->
                                    viewModel.clearItem(id)
                                },
                                onItemInfo = { id ->
                                    viewModel.showItemInfo(id)
                                }
                            )
                        )
                    }

                }
            }
        }
    }
    if (state.showItemInfoDialog && state.allOrderDataForInfoDialog != null) {
        FailedPrintDialog(
            allOrderData = state.allOrderDataForInfoDialog!!,
            onDismiss = viewModel::dismissItemInfoDialog
        )
    }

}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
    ) {
        TableCell("Printer", true)
        TableCell("Type", true)
        TableCell("Ticket", true)
        TableCell("Invoice", true)
        TableCell("Date & Time", true)
        TableCell("Action", true, weight = 1.3f)
    }
}

@Composable
private fun ListItem(
    modifier: Modifier = Modifier,
    item: PrintListItemDto,
    onItemAction: FailedPrintAction
) {
    Row(
        modifier = modifier.fillMaxWidth()
    ) {
        TableCell(item.printerName)
        TableCell(item.type)
        TableCell(item.ticket)
        TableCell(item.invoice)
        TableCell(item.date)
        Row(
            modifier = Modifier
                .weight(1.3f)
                .padding(horizontal = AppDimens.padding3, vertical = AppDimens.padding6),
            horizontalArrangement = Arrangement.spacedBy(
                AppDimens.padding6,
                alignment = Alignment.CenterHorizontally
            )
        ) {
            OutlineIconButton(
                icon = R.drawable.ic_printer_icon,
                iconTint = PrimaryLight,
                borderColor = PrimaryLight,
                backgroundColor = PrimaryLight.copy(alpha = 0.2f),
                onClick = { onItemAction.onItemPrint(item.id) }
            )
            if (item.type == PrintJobType.KOT.name || item.type == PrintJobType.INVOICE.name) {
                OutlineIconButton(
                    icon = R.drawable.ic_invoice2_gray,
                    iconTint = DineInTabBadgeColor,
                    borderColor = DineInTabBadgeColor,
                    backgroundColor = DineInTabBadgeColor.copy(alpha = 0.2f),
                    onClick = { onItemAction.onItemInfo(item.id) }
                )
            }
            OutlineIconButton(
                icon = R.drawable.ic_delete_icon,
                iconTint = TakeAwayTabBadgeColor,
                borderColor = TakeAwayTabBadgeColor,
                backgroundColor = TakeAwayTabBadgeColor.copy(alpha = 0.2f),
                onClick = { onItemAction.onItemClear(item.id) }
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