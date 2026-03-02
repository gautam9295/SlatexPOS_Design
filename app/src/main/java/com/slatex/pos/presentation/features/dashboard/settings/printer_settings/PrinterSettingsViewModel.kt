package com.slatex.pos.presentation.features.dashboard.settings.printer_settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterModel
import com.brine.printer.model.PrinterRegion
import com.brine.printer.model.PrinterType
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.PrinterSettingsRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.printer.PrintHelper
import com.slatex.pos.printer.PrinterCallback
import com.slatex.pos.printer.TicketBuilder
import com.slatex.pos.printer.TicketBuilder.printerType
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrinterSettingsViewModel @Inject constructor(
    private val printerSettingsRepo: PrinterSettingsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrinterUiState())
    val uiState: StateFlow<PrinterUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PrinterSettingsEvent>()
    val events = _events.asSharedFlow()

    init {
        loadPrinterList()
    }

    private fun loadPrinterList() {
        viewModelScope.launch {
            printerSettingsRepo.getAllPrinters().collectLatest { list ->
                val currentPrinter = _uiState.value.selectedPrinter
                val printer = list.firstOrNull{ it.printerId == currentPrinter?.printerId } ?: list.firstOrNull()

                val invoiceType = InvoicePrintType.fromBackend(
                    printer?.invoicePrintType
                )
                val kitchenType = KitchenPrinterType.fromBackend(
                    printer?.kotPrintType
                )

                val cashVaultType = YesNoType.fromBackend(
                    printer?.isCashdrawerPrint // <-- use correct backend field name
                )

                val orderTypes = AllowedOrderType.fromBackend(
                    printer?.allowOrderType
                )

                val orderTypeIndexes = orderTypes.map {
                    AllowedOrderType.entries.indexOf(it)
                }.toSet()

                _uiState.update {
                    it.copy(
                        printerList = list,
                        selectedPrinter = printer,
                        selectedInvoiceTypeIndex = invoiceType.ordinal,
                        selectedKitchenPrinterTypeIndex = kitchenType.ordinal,
                        selectedCashVaultIndex = cashVaultType.ordinal,
                        selectedOrderTypeIndexes = orderTypeIndexes
                    )
                }
            }
        }
    }

    fun onPrinterSelected(printer: PrinterDetail) {
        val invoiceType = InvoicePrintType.fromBackend(
            printer.invoicePrintType
        )
        val kitchenType = KitchenPrinterType.fromBackend(
            printer.kotPrintType
        )
        val cashVaultType = YesNoType.fromBackend(
            printer.isCashdrawerPrint // <-- backend field
        )

        val orderTypes = AllowedOrderType.fromBackend(
            printer.allowOrderType
        )

        val orderTypeIndexes = orderTypes.map {
            AllowedOrderType.entries.indexOf(it)
        }.toSet()

        _uiState.update {
            it.copy(
                selectedPrinter = printer,
                selectedInvoiceTypeIndex = invoiceType.ordinal,
                selectedKitchenPrinterTypeIndex = kitchenType.ordinal,
                selectedCashVaultIndex = cashVaultType.ordinal,
                selectedOrderTypeIndexes = orderTypeIndexes
            )
        }
    }

    fun onInvoiceTypeSelected(selectedIndex: Int) {
        _uiState.update {
            it.copy(
                selectedInvoiceTypeIndex = selectedIndex
            )
        }
    }

    fun onKitchenTypeSelected(selectedIndex: Int) {
        _uiState.update {
            it.copy(
                selectedKitchenPrinterTypeIndex = selectedIndex
            )
        }
    }

    fun onCashVaultSelected(selectedIndex: Int) {
        _uiState.update {
            it.copy(
                selectedCashVaultIndex = selectedIndex
            )
        }
    }


    fun onOrderTypeSelectionChanged(selectedIndexes: Set<Int>) {
        _uiState.update {
            it.copy(
                selectedOrderTypeIndexes = selectedIndexes
            )
        }
    }

    fun onSave(
        context: Context,
        printerId: Int,
        invoicePrinterType: Int,
        kotPrintType: Int,
        allowOrderType: String,
        isCashDrawerPrint: Int
    ) {
        viewModelScope.launch {
            if (isOnline(context)) {
                _uiState.update { it.copy(isLoading = true) }
                when (val result = printerSettingsRepo.updatePrinterSetting(
                    RequestParameters.updatePrinterSettingsRequest(
                        printerId = printerId,
                        invoicePrinterType = invoicePrinterType,
                        kotPrintType = kotPrintType,
                        allowOrderType = allowOrderType,
                        isCashDrawerPrint = isCashDrawerPrint
                    )
                )) {
                    is NetworkResponse.Success -> {
                        _uiState.update { it.copy(isLoading = false) }

                        printerSettingsRepo.updatePrinterDetails(
                            printerId = printerId,
                            invoicePrintType = invoicePrinterType.toString(),
                            kotPrintType = kotPrintType.toString(),
                            isCashdrawerPrint = isCashDrawerPrint.toString(),
                            allowOrderType = allowOrderType
                        )
                        sendSuccess(result.data.message)
                    }

                    is NetworkResponse.Error -> {
                        _uiState.update { it.copy(isLoading = false) }
                        sendError(result.error.message.toString())
                    }

                    else -> {}
                }
            } else {
                sendError("No Internet Connection")
            }

        }
    }


    // ---------------- EVENTS ----------------

    private fun sendEvent(event: PrinterSettingsEvent) {
        viewModelScope.launch { _events.emit(event) }
    }

    fun sendError(msg: String) {
        sendEvent(
            PrinterSettingsEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    fun sendSuccess(msg: String) {
        sendEvent(
            PrinterSettingsEvent.ShowSnackbar(
                SnackbarVisualsCustom(
                    message = msg,
                    type = SnackbarType.SUCCESS
                )
            )
        )
    }

    fun testPrintBtnClick(printerDetail: PrinterDetail) {
        viewModelScope.launch {
            printTestTicket(printerDetail.ipAddress.toString(), printerDetail) {
                if (it) {
                    sendSuccess("Print Success")
                } else {
                    sendError("Print Failed")
                }
            }
        }
    }

    private fun printTestTicket(
        ipAddress: String,
        printerDetail: PrinterDetail,
        onPrintCallBack: (Boolean) -> Unit
    ) {
        Logger.i("TestTicketData Creating...")
        TicketBuilder.buildTestTicketData(MyApp.appContext, printerDetail).let { ticketData ->
            Logger.i("TestTicketData Created...")
            viewModelScope.launch {
//                PrintHelper.clearQueue()
//                delay(1000)
                PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerDetail.printerType.printerType()}$ipAddress",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerDetail.toPrinterExtraData(true)
                        )
                    ),
                    ticketData,
                    object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            Logger.i("PrinterCallback :: $success")
                            onPrintCallBack(success)
                            if (!success) {
                                sendError(message)
                            }
                        }
                    }
                )
            }
        }
    }
}
