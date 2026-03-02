package com.slatex.pos.presentation.features.dashboard.cash_vault.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.SegmentedSwitch
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.presentation.component.textfield.CustomTextField
import com.slatex.pos.presentation.features.dashboard.cash_vault.CashVaultViewModel
import com.slatex.pos.presentation.features.dashboard.cash_vault.dto.CashOptions
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.demonetisation.DemonetisationGrid
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary.CashVaultSummaryGrid
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.transaction.TransactionListSection
import com.slatex.pos.presentation.features.dashboard.inner_pin_view.InnerPinScreen
import com.slatex.pos.presentation.features.dashboard.summary.TabCard
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.orderCardContactTextColor
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun CashVaultScreen(
    viewModel: CashVaultViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val demonetisationState by viewModel.demonetisationState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            if (event is CashVaultEvent.ShowSnackbar) {
                snackBarHostState.showSnackbar(event.snackbarData)
            }
        }
    }
    if (uiState.isPinViewVisible) {
        InnerPinScreen(title = "Cash Vault", onPinSuccess = viewModel::onPinSuccess)
    } else {
        Column(
            modifier = Modifier.fillMaxSize().background(AppBgWhite)
        ) {
            SnackbarHost(hostState = snackBarHostState) {
                SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
            }
            //AppBar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimens.padding24),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = Color.White, shape = RoundedCornerShape(
                                AppDimens.radius8
                            )
                        )
                        .padding(AppDimens.padding16),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding24)
                ) {
                    VerticalTitleValue(
                        modifier = Modifier,
                        title = "Cash Vault",
                        value = "Terminal: ${uiState.terminalId}"
                    )
                    VerticalTitleValue(
                        modifier = Modifier,
                        title = uiState.empDetails?.empName ?: "-",
                        value = "ID:${uiState.empDetails?.employeeId}"
                    )
                    VerticalTitleValue(
                        modifier = Modifier,
                        title = "Open Time",
                        value = uiState.cashDrawerDetails.firstOrNull()?.localDateTime?.utcToLocal()
                            ?: "-"
                    )
                }
                CustomIconTextButton(
                    modifier = Modifier.padding(horizontal = AppDimens.padding8),
                    text = "Cashier",
                    icon = R.drawable.ic_printer_icon,
                    bgColor = Color.White,
                    iconColor = Color.Black,
                    textColor = Color.Black,
                    border = BorderStroke(1.dp, Color.LightGray), // 👈 passed here
                    onClick = {
                        viewModel.onPrintCashierData()
                    }
                )
                CustomIconTextButton(
                    modifier = Modifier.padding(horizontal = AppDimens.padding8),
                    text = "Cash Vault",
                    icon = R.drawable.ic_printer_icon,
                    bgColor = Color.White,
                    iconColor = Color.Black,
                    textColor = Color.Black,
                    border = BorderStroke(1.dp, Color.LightGray), // 👈 passed here
                    onClick = {
                        viewModel.onPrintCashDrawerData()
                    }
                )
            }

            //Cash Options List
            LazyRow(
                modifier = Modifier.padding(horizontal = AppDimens.padding16),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
            ) {
                items(
                    items = uiState.cashOptionsList,
                    key = {
                        it.id
                    }
                ) { item ->
                    TabCard(
                        title = item.displayName,
                        enabled = uiState.openedCashDrawerDetail != null,
                        selected = uiState.selectedCashOption?.id == item.id,
                        onClick = {
                            if (uiState.openedCashDrawerDetail != null) {
                                viewModel.onCashOptionClick(item)
                            }
                        }
                    )
                }
            }



            if (uiState.openedCashDrawerDetail != null && uiState.selectedCashOption == CashOptions.START_SESSION) {
                //Summary

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppDimens.padding16, vertical = AppDimens.padding24),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SegmentedSwitch(
                        optionsList = listOf("Summary", "Transaction"),
                        selectedIndex = uiState.selectedTab,
                        onOptionSelected = { index ->
                            viewModel.onTabSelected(index)
                        }
                    )
                    if (uiState.selectedTab == 0) {
                        CashVaultSummaryGrid(
                            items = uiState.summaryItems
                        )
                    } else {
                        TransactionListSection(
                            modifier = Modifier.fillMaxSize().padding(top = AppDimens.padding16),
                            openingBalance = uiState.dummyOpeningBalanceTransactionHistory,
                            historyList = uiState.historyList
                        )
                    }

                }


            } else {
                //Demonetisation
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppDimens.padding16, vertical = AppDimens.padding24),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (uiState.selectedCashOption != null && uiState.selectedCashOption == CashOptions.END_SESSION) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = AppDimens.padding24,
                                            start = AppDimens.padding8,
                                            end = AppDimens.padding8,
                                        ),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {

                                    Text(
                                        text = "Closing Balance",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = orderCardContactTextColor,
                                            textAlign = TextAlign.Start
                                        )
                                    )

                                    Text(
                                        text = uiState.totalBalance.toPriceString(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            textAlign = TextAlign.End
                                        )
                                    )
                                }

                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = AppDimens.padding24,
                                        horizontal = AppDimens.padding8
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = if (uiState.selectedCashOption != null)
                                        returnTextBasedOnCashOption(uiState.selectedCashOption!!)
                                    else "",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = orderCardContactTextColor,
                                        textAlign = TextAlign.Start
                                    ),
                                    modifier = Modifier.weight(1f),

                                    )
                                val defaultValue = uiState.denominationTotalAmount.toPriceString()
                                NumpadWithAnchor(
                                    modifier = Modifier.weight(1f),
                                    showPopup = uiState.showNumpadPopup,
                                    isDouble = true,
                                    livePreview = true,
                                    maxLength = 10,
                                    anchor = { onPlaced ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onGloballyPositioned(onPlaced)
                                                .clickable {
                                                    viewModel.resetDemonetisationSelection()
                                                    viewModel.showNumpadPopup(true)
                                                }
                                        ) {
                                            CustomTextField(
                                                modifier = Modifier.fillMaxWidth(),
                                                value = defaultValue,
                                                onValueChange = { viewModel.onAmountChanged(it) },
                                                readOnly = true,
                                                enabled = false,
                                            )
                                        }
                                    },
                                    defaultValue = defaultValue,
                                    onDone = { value, needToDismiss ->
                                        viewModel.onAmountChanged(value)
                                        if (needToDismiss) {
                                            viewModel.showNumpadPopup(false)
                                        }
                                    },
                                    onDismiss = {
                                        viewModel.showNumpadPopup(false)
                                    }
                                )
                            }

                            if (uiState.selectedCashOption != null && uiState.selectedCashOption == CashOptions.END_SESSION) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            bottom = AppDimens.padding24,
                                            start = AppDimens.padding8,
                                            end = AppDimens.padding8,
                                        ),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {

                                    Text(
                                        text = "Difference",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = orderCardContactTextColor,
                                            textAlign = TextAlign.Start
                                        )
                                    )

                                    Text(
                                        text = (uiState.denominationTotalAmount - uiState.totalBalance).toPriceString(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            textAlign = TextAlign.End
                                        )
                                    )
                                }

                            }


                            CustomIconTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppDimens.padding8),
                                leadingIcon = R.drawable.ic_notes,
                                value = uiState.description,
                                placeholder = "Description",
                                minLines = 3,
                                maxLines = 3,
                                singleLine = false,
                                onValueChange = { value ->
                                    viewModel.onDescriptionChanged(value)
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = AppDimens.padding16,
                                        horizontal = AppDimens.padding8
                                    ),
                                horizontalArrangement = Arrangement.End
                            ) {
                                CustomButton(
                                    text = "Save",
                                    bgColor = AppDarkBlue,
                                    onClick = {
                                        viewModel.onSave()
                                    },
                                    modifier = Modifier.wrapContentWidth(),
                                )
                            }
                        }


                    }

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                    ) {
                        DemonetisationGrid(
                            modifier = Modifier.fillMaxSize(),
                            state = demonetisationState,
                            onValueChanged = { total ->
                                viewModel.updateDemonetisationTotal(total)
                            }
                        )
                    }
                }
            }


        }
    }

}

fun returnTextBasedOnCashOption(cashOptions: CashOptions): String {
    return when (cashOptions) {
        CashOptions.START_SESSION -> "Opening Balance"
        CashOptions.CASH_IN -> "Cash In"
        CashOptions.CASH_OUT -> "Cash Out"
        CashOptions.CASH_DROP -> "Cash Drop"
        CashOptions.END_SESSION -> "Count Amount"
    }

}

@Composable
fun VerticalTitleValue(
    modifier: Modifier = Modifier, title: String, value: String
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}