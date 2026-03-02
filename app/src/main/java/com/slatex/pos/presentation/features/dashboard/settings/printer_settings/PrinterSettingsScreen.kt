package com.slatex.pos.presentation.features.dashboard.settings.printer_settings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.MultiSelectSegmentedSwitch
import com.slatex.pos.presentation.component.SegmentedSwitch
import com.slatex.pos.presentation.component.appbar.AppBarAction
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.orderCardContactTextColor

@Composable
fun PrinterSettingsScreen(
    onBack: () -> Unit,
    viewModel: PrinterSettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }


    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is PrinterSettingsEvent.ShowSnackbar) {
                snackBarHostState.showSnackbar(event.snackbarData)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBgWhite)) {
        CommonAppBar(
            title = "Printer Settings",
            onBack = onBack,
            actions = listOf(
                AppBarAction.Filled(
                    text = "Save",
                    bgColor = AppDarkBlue,
                    textColor = Color.White,
                    onClick = {
                        val invoiceBackend = if (uiState.selectedPrinter?.isAcceptInvoice == "1") {
                            PrinterSettingsMapper.invoiceTypeBackend(
                                uiState.selectedInvoiceTypeIndex
                            )
                        } else {
                            "0"
                        }

                        val kitchenBackend = if (uiState.selectedPrinter?.isAcceptKot == "1") {
                            PrinterSettingsMapper.kitchenTypeBackend(
                                uiState.selectedKitchenPrinterTypeIndex
                            )
                        } else {
                            "0"
                        }

                        val cashVaultBackend =
                            PrinterSettingsMapper.cashVaultBackend(
                                uiState.selectedCashVaultIndex
                            )

                        val orderTypeBackend =
                            PrinterSettingsMapper.allowedOrderTypeBackend(
                                uiState.selectedOrderTypeIndexes
                            )
                        val printerId = uiState.selectedPrinter!!.printerId ?: 0

                        viewModel.onSave(
                            context = context,
                            printerId = printerId,
                            invoicePrinterType = invoiceBackend.toInt(),
                            kotPrintType = kitchenBackend.toInt(),
                            allowOrderType = orderTypeBackend,
                            isCashDrawerPrint = cashVaultBackend.toInt()
                        )
                    }

                )
            )
        )

        SnackbarHost(hostState = snackBarHostState) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }

        if (uiState.isLoading) {
            LoadingView(onDismiss = {})
        }

        // region Printer List
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding24),
        ) {
            items(items = uiState.printerList) { item ->
                PrinterItem(
                    title = item.printerName ?: "",
                    icon = R.drawable.ic_printer_icon,
                    isSelected = item == uiState.selectedPrinter,
                    onClick = {
                        viewModel.onPrinterSelected(item)
                    }
                )
            }
        }
        // end region

        // region info card
        PrinterInfoCard(
            selectedPrinter = uiState.selectedPrinter,
            onButtonClick = viewModel::testPrintBtnClick

        )
        // region end


        // region invoice Printer Row
        if (uiState.selectedPrinter != null && uiState.selectedPrinter?.isAcceptInvoice == "1") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.padding24),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Invoice Printer",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                SegmentedSwitch(
                    optionsList = uiState.invoiceTypes,
                    selectedIndex = uiState.selectedInvoiceTypeIndex,
                    onOptionSelected = { index ->
                        viewModel.onInvoiceTypeSelected(index)
                    }
                )
            }
        }

        // end region

        // region Kitchen Printer Row
        if (uiState.selectedPrinter != null && uiState.selectedPrinter?.isAcceptKot == "1") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.padding24, vertical = AppDimens.padding12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kitchen Printer",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                SegmentedSwitch(
                    optionsList = uiState.kitchenPrinterTypes,
                    selectedIndex = uiState.selectedKitchenPrinterTypeIndex,
                    onOptionSelected = { index ->
                        viewModel.onKitchenTypeSelected(index)
                    }
                )
            }
        }
        // end region


        // region cash vault
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding24),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cash Vault Enable",
                style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                modifier = Modifier.weight(1f)
            )

            SegmentedSwitch(
                optionsList = uiState.cashVaultOptions,
                selectedIndex = uiState.selectedCashVaultIndex,
                onOptionSelected = { index ->
                    viewModel.onCashVaultSelected(index)
                }
            )
        }
        // end region

        // region order type
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding24, vertical = AppDimens.padding12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Allowed Order Type",
                style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                modifier = Modifier.weight(1f)
            )

            MultiSelectSegmentedSwitch(
                optionsList = uiState.orderTypeOptions,
                selectedIndexes = uiState.selectedOrderTypeIndexes,
                onOptionSelected = { updatedSet ->
                    viewModel.onOrderTypeSelectionChanged(updatedSet)
                }
            )
        }
        // end region

    }
}


@Composable
fun PrinterItem(
    title: String,
    icon: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(AppDimens.drawerRowIconSize)
            .fillMaxWidth()
            .background(
                color = if (isSelected) AppDarkBlue else Color.White,
                shape = MaterialTheme.shapes.small
            )
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding16)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = AppDimens.padding3)
                    .size(AppDimens.iconSize20),
                tint = if (isSelected) Color.White else Color.Black
            )
            Spacer(modifier = Modifier.width(AppDimens.padding6))
            Text(
                text = title,
                color = if (isSelected) Color.White else Color.Black,
                style = MaterialTheme.typography.bodyMedium
            )
        }

    }
}

@Composable
fun PrinterInfoCard(
    selectedPrinter: PrinterDetail?,
    onButtonClick: (PrinterDetail) -> Unit
) {
    if (selectedPrinter == null) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.padding24, vertical = AppDimens.padding12)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .padding(AppDimens.padding16),
        verticalAlignment = Alignment.CenterVertically
    ) {

        /* -------------------- 80% CONTENT -------------------- */
        Row(
            modifier = Modifier.weight(4f),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding24)
        ) {

            /* -------- Column 1 (3 items) -------- */
            Column(
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding8),
                modifier = Modifier.weight(1f)
            ) {
                PrinterInfoRow("Name", selectedPrinter.printerName ?: "-")
                PrinterInfoRow("Connection", selectedPrinter.printerTypeName ?: "-")
                PrinterInfoRow("IP Address", selectedPrinter.ipAddress ?: "-")
            }

            /* -------- Column 2 (3 items) -------- */
            Column(
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding8),
                modifier = Modifier.weight(1f)
            ) {

                PrinterInfoRow(
                    "Invoice",
                    returnInvoiceTextBasedOnInvoicePrintType(
                        selectedPrinter.isAcceptInvoice ?: "",
                        selectedPrinter.invoicePrintType ?: ""
                    )
                )
                PrinterInfoRow("Model", selectedPrinter.modelName ?: "-")
                PrinterInfoRow("Ref. Name", selectedPrinter.printerRefName ?: "-")
            }

            /* -------- Column 3 (2 items) -------- */
            Column(
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding8),
                modifier = Modifier.weight(1f)
            ) {
                PrinterInfoRow(
                    "Kitchen",
                    returnKitchenTextBasedOnInvoicePrintType(
                        selectedPrinter.isAcceptKot ?: "",
                        selectedPrinter.kotPrintType ?: ""
                    )
                )
                PrinterInfoRow(
                    "Order Type",
                    getOrderTypeText(selectedPrinter.allowOrderType)

                )
            }
        }

        Spacer(modifier = Modifier.width(AppDimens.padding16))

        /* -------------------- 20% BUTTON -------------------- */
        CustomButton(
            modifier = Modifier
                .weight(1f),
            text = "Test Print",
            bgColor = AppDarkBlue
        ) {
            onButtonClick(selectedPrinter)
        }
    }
}

@Composable
fun PrinterInfoRow(
    key: String,
    value: String
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$key - ",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.Gray
            ),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.Black,
                fontWeight = FontWeight.Bold
            ),
        )
    }
}

// region helper function for info row
fun returnInvoiceTextBasedOnInvoicePrintType(
    isAcceptInvoice: String,
    invoicePrintType: String
): String {
    return if (isAcceptInvoice == "1") {
        when (invoicePrintType) {
            "1" -> "Yes"
            "2" -> "Default"
            "3" -> "Auto"
            else -> "No"
        }
    } else {
        "No"
    }
}

fun returnKitchenTextBasedOnInvoicePrintType(
    isAcceptKot: String,
    kotPrintType: String
): String {
    return if (isAcceptKot == "1") {
        when (kotPrintType) {
            "1" -> "Yes"
            "2" -> "Default"
            "3" -> "Auto"
            else -> "No"
        }
    } else {
        "No"
    }
}

fun getOrderTypeText(allowOrderType: String?): String {
    if (allowOrderType.isNullOrBlank()) return "-"

    val mapping = mapOf(
        "0" to "Dine In",
        "1" to "Take Away",
        "2" to "Delivery"
    )

    val result = allowOrderType
        .split(",")
        .mapNotNull { mapping[it.trim()] }
        .joinToString(", ")

    return if (result.isBlank()) "-" else result
}
//endregion
