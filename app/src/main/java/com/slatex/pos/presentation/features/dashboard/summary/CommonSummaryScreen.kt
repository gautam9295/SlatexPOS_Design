package com.slatex.pos.presentation.features.dashboard.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.presentation.component.CalendarButton
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import androidx.compose.material3.Icon
import com.slatex.pos.theme.AppBgWhite


@Composable
fun CommonSummaryScreen(
    viewModel: CommonSummaryViewModel = hiltViewModel(),
    isFromBranch: Boolean,
    onBack: () -> Unit
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val selectedGroup = uiState.groups.getOrNull(uiState.selectedTabIndex)

    LaunchedEffect(uiState.selectedDate) {
        viewModel.onDateSelected(context, uiState.selectedDate, isFromBranch)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is CommonSummaryEvent.ShowSnackbar) {
                snackBarHostState.showSnackbar(event.snackbarData)
            }
        }
    }



    Box(modifier = Modifier.fillMaxSize().background(AppBgWhite)) {

        SnackbarHost(hostState = snackBarHostState) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }

        Column {
            if (uiState.isLoading) {
                LoadingView(onDismiss = {})
            }
            /** Top Bar **/
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimens.padding24),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomIconButton(
                    modifier = Modifier.size(AppDimens.iconSize40),
                    icon = R.drawable.ic_back_arrow,
                    iconSize = AppDimens.iconSize16,
                    iconColor = Color.White,
                    bgColor = AppDarkBlue,
                    onClick = onBack
                )

                Text(
                    text = if (isFromBranch) "Branch Summary" else "Terminal Summary",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = AppDimens.padding24)
                )

                Spacer(modifier = Modifier.weight(1f))
                CustomIconTextButton(
                    modifier = Modifier.widthIn(min = AppDimens.padding50).padding(horizontal = AppDimens.padding8),
                    text = "Print",
                    icon = R.drawable.ic_printer_icon,
                    bgColor = Color.White,
                    iconColor = Color.Black,
                    textColor = Color.Black,
                    border = BorderStroke(1.dp, Color.LightGray), // 👈 passed here
                    onClick = { viewModel.onPrintClick() }
                )
                CalendarButton(
                    selectedDate = uiState.selectedDate,
                    onDateSelected = {
                        viewModel.onDateSelected(context, it, isFromBranch)
                    }
                )
            }

            /** Tabs **/
            if (uiState.groups.isNotEmpty()) {

                LazyRow(
                    modifier = Modifier.padding(horizontal = AppDimens.padding16),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                ) {
                    itemsIndexed(
                        items = uiState.groups,
                        key = { _, group ->
                            group.title
                        }) { index, group ->
                        TabCard(
                            title = group.title,
                            selected = index == uiState.selectedTabIndex,
                            onClick = { viewModel.onTabSelected(index) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(AppDimens.padding12))

                selectedGroup?.let { group ->

                    val isCashVault = group.title.equals("CashVault Summary", ignoreCase = true)
                    val isOrderTypeSummary =
                        group.title.equals("Order Type Summary", ignoreCase = true)


                    if (isCashVault) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(
                                    horizontal = AppDimens.padding16,
                                    vertical = AppDimens.padding8
                                ),
                            verticalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                        ) {
                            val entries = uiState.cashVaultEntries
                            items(entries.size) { index ->
                                CashVaultMultiCard(entries[index])
                            }
                        }
                    } else if (isOrderTypeSummary) {

                        val entries = uiState.orderTypeSummaryEntries

                        if (entries.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(
                                        horizontal = AppDimens.padding16,
                                        vertical = AppDimens.padding8
                                    )
                            ) {
                                OrderTypeSummaryMainCard(entries)
                            }
                        } else {
                            EmptyState()
                        }
                    } else {


                        val rows = group.items.chunked(4)

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(
                                    horizontal = AppDimens.padding16,
                                    vertical = AppDimens.padding8
                                ),
                            verticalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                        ) {
                            items(rows.size) { rowIndex ->

                                val rowItems = rows[rowIndex]

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                                ) {

                                    // Actual cards
                                    items(rowItems.size) { index ->
                                        val kv = rowItems[index]
                                        SummaryCard(
                                            key = kv.key,
                                            value = kv.value
                                        )
                                    }

                                    // Fill empty slots to keep 4 cards per row
                                    if (rowItems.size < 4) {
                                        items(4 - rowItems.size) {
                                            Spacer(
                                                modifier = Modifier.size(
                                                    AppDimens.commonChipCardWidth200,
                                                    AppDimens.commonChipCardHeight100
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }


                    }
                } ?: EmptyState()
            } else {
                EmptyState()
            }
        }


        if (uiState.showPrintDialog) {
            PrintSummaryDialog(
                groups = uiState.groups,
                cashVaultEntries = uiState.cashVaultEntries,
                orderTypeEntries = uiState.orderTypeSummaryEntries,
                selectedTabs = uiState.selectedPrintTabs,
                onToggle = viewModel::onPrintTabToggle,
                onDismiss = viewModel::onDismissPrintDialog,
                onPrint = {viewModel.onConfirmPrint(summaryTitle =  if (isFromBranch) "Branch Summary" else "Terminal Summary")}
            )
        }


    }
}

@Composable
private fun SummaryCard(
    key: String,
    value: String
) {
    Column(
        modifier = Modifier
            .size(
                width = AppDimens.commonChipCardWidth200,
                height = AppDimens.commonChipCardHeight100
            )
            .border(1.dp, Color.LightGray, RoundedCornerShape(AppDimens.radius8))
            .background(Color.White, RoundedCornerShape(AppDimens.radius8))
            .padding(AppDimens.padding16),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(AppDimens.padding8))

        Text(
            text = key,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TabCard(
    title: String,
    selected: Boolean,
    hasRoleAccess: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val isInteractable = enabled && hasRoleAccess

    val backgroundColor = when {
        !enabled && selected -> AppDarkBlue
        !enabled -> Color.LightGray
        selected -> AppDarkBlue
        else -> Color.White
    }

    val borderColor = when {
        selected -> AppDarkBlue
        !enabled -> Color.Gray
        else -> Color.LightGray
    }

    val textColor = when {
        !enabled -> Color.White
        selected -> Color.White
        else -> Color.Black
    }

    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clickable(
                enabled = enabled, // 🔒 disables selection change
                onClick = onClick
            )
    ) {

        // ---- CONTENT (with padding) ----
        Box(
            modifier = Modifier
                .padding(
                    vertical = AppDimens.padding12,
                    horizontal = AppDimens.padding24
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // ---- 🔒 LOCK OVERLAY ----
        if (!hasRoleAccess) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color = Color.Black.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(AppDimens.radius8)
                    ),
                contentAlignment = Alignment.Center
            ) {}
        }
    }
}



@Composable
private fun EmptyState(
    message: String = "No data available"
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(message)
    }
}
