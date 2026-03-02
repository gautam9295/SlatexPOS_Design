package com.slatex.pos.printer

import android.content.Context
import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterManaged
import com.brine.printer.model.ScopeTag
import com.brine.printer.model.devicemanager.DeviceManagerJobResult
import com.brine.printer.model.error.PrinterException
import com.brine.printer.model.status.PrinterStatus
import com.brine.printer.model.ticket.TicketData
import com.brine.printer.multiprinter.DeviceManager
import com.brine.printer.multiprinter.DeviceManagerConnectListener
import com.brine.printer.multiprinter.DeviceManagerImpl
import com.brine.printer.multiprinter.DeviceManagerInitListener
import com.brine.printer.multiprinter.DeviceManagerListener
import com.brine.printer.multiprinter.DeviceManagerPrintListener
import com.brine.printer.multiprinter.DeviceManagerStatusListener
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

object PrintHelper : DeviceManagerListener,
    DeviceManagerConnectListener,
    DeviceManagerPrintListener,
    DeviceManagerInitListener,
    DeviceManagerStatusListener {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val deviceManager: DeviceManager = DeviceManagerImpl.getInstance()
    private var callback: PrinterCallback? = null
    private var connectionMode: ConnectionMode = ConnectionMode.AUTO
    private var jobMutex = Mutex()
    private var resultDeferred: CompletableDeferred<Unit>? = null

    init {
        deviceManager.setListeners(
            deviceManagerInitListener = this,
            deviceManagerConnectListener = this,
            deviceManagerPrintListener = this,
            deviceManagerStatusListener = this,
            deviceManagerListener = this
        )
    }

    fun setConnectionMode(mode: ConnectionMode) {
        connectionMode = mode
    }

    fun startPrint(
//        context: Context,
        printerDataList: List<PrinterData>,
        ticketData: TicketData,
        callback: PrinterCallback
    ) {
        scope.launch {
            jobMutex.withLock {
                this@PrintHelper.callback = callback
                resultDeferred = CompletableDeferred()

                if (printerDataList.isEmpty()) {
                    tryCompleteCallback(false, "No printer found")
                    return@withLock
                }

                try {
                    Logger.i("Starting print job in $connectionMode mode...")

                    if (connectionMode == ConnectionMode.MANUAL) {
                        deviceManager.initializePrinter(printerDataList, MyApp.appContext)
                        deviceManager.connectPrinter()
                        deviceManager.printData(ticketData)
                    } else {
                        Logger.i("initializePrinter :: First time")
                        deviceManager.initializePrinter(printerDataList, MyApp.appContext)
                        deviceManager.printDataOnDemand(ticketData, 5, 5)
                    }

                    // Wait for result with timeout (adjust as needed)
                    withTimeoutOrNull(11_000) {
                        resultDeferred?.await()
                    } ?: tryCompleteCallback(false, "Failed to communicate with the devices within the specified time.")

                } catch (e: Exception) {
                    tryCompleteCallback(false, "Unexpected error during print: ${e.message}")
                }
            }
        }
    }

    private fun tryCompleteCallback(success: Boolean, message: String) {
        if (resultDeferred?.isCompleted == false) {
            resultDeferred?.complete(Unit)
            callback?.onResult(success, message)
        }
    }

    override fun onPrintResult(listOfJobsResult: List<DeviceManagerJobResult>) {
        Logger.i("onPrintResult : ${listOfJobsResult.first().isSuccessful}")
        val failed = listOfJobsResult.any { !it.isSuccessful }
        val message = listOfJobsResult.joinToString("\n") {
            "${it.printerData.printerExtraData?.printerName} → ${
                if (it.isSuccessful) "Success"
                else "Fail: ${it.printerException?.message ?: it.deviceManagerException?.error}"
            }"
        }

        tryCompleteCallback(!failed, message)
    }

    override fun onConnectResult(listOfJobsResult: List<DeviceManagerJobResult>) {
        for (jobResult in listOfJobsResult) {
            if (jobResult.isSuccessful) {
                Logger.d("PrintHelper :: successfully connected ${jobResult.printerData.printerAddress}")
            } else {
                Logger.e("PrintHelper :: onConnectFailure error message ${jobResult.printerData.printerAddress} : ${jobResult.printerException?.message}")
            }
        }
        // Not calling callback directly here to avoid duplicate result
        deviceManager.clearJobsResultHistoryList()
    }

    override fun onDisconnectResult(listOfJobsResult: List<DeviceManagerJobResult>) {
        // Optional: Handle if needed
    }

    override fun onDeviceManagerErrorForAJobResult(
        deviceManagerJobResult: DeviceManagerJobResult,
        isLastReturnOfJob: Boolean
    ) {
        if (isLastReturnOfJob) {
            tryCompleteCallback(false, "Error: ${deviceManagerJobResult.deviceManagerException?.error}")
        }
    }

    override fun onInitPrinterFailure(printerData: PrinterData, printerException: PrinterException) {
        tryCompleteCallback(false, "Init failed for ${printerData.printerAddress}: ${printerException.message}")
    }

    override fun onListOfPrintersEmpty(scope: ScopeTag) {
        tryCompleteCallback(false, "No printers found in scope: ${scope.name}")
    }

    override fun onListOfPrinterManagedReceived(list: List<PrinterManaged>) {
        if (list.isEmpty()) {
            Logger.i("No managed printers.")
        } else {
            Logger.i("Managed printers:\n${list.joinToString("\n") { it.printerData.printerAddress ?: "N/A" }}")
        }
    }

    override fun onStatusUpdate(printerData: PrinterData, status: String) {
        Logger.i("Status update from ${printerData.printerAddress}: $status")
    }

    override fun onStatusReceived(printerData: PrinterData, printerStatus: PrinterStatus) {
        Logger.i("Status received for ${printerData.printerAddress}:\n$printerStatus")
    }

    fun clearQueue() {
        deviceManager.cancelAllJobsAndUnlock()
        deviceManager.clearJobsResultHistoryList()
    }
}

interface PrinterCallback {
    fun onResult(success: Boolean, message: String)
}