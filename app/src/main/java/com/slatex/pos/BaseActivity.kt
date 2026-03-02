package com.slatex.pos

import android.hardware.usb.UsbDevice
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.AutoLockManager
import com.slatex.pos.data.managers.usb.OnDeviceReadyToUse
import com.slatex.pos.data.managers.usb.USBHelper
import com.slatex.pos.data.repositories.print.UsbPrinterSelectRepo
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

abstract class BaseActivity : ComponentActivity() {
    @Inject
    lateinit var myPrefs: MyPrefs

    @Inject lateinit var printerSelectRepo: UsbPrinterSelectRepo

    private val sessionScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    val printerDialogState =
        mutableStateOf<Triple<List<PrinterDetail>, String, String>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        printerSelectRepo.showNotMatchingDialog.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                lifecycleScope.launch {
                    MyApp.showAppToast(it)
                }
            }
        }
        printerSelectRepo.showDialog.observe(this) { event ->
            event.getContentIfNotHandled()?.let { triple ->
                printerDialogState.value = triple
            }
        }

        EventBusCustom.subscribe<CommonBoolEventModel>(
            tag = EventType.START_AUTO_LOCK_CHECK,
            scope = lifecycleScope
        ) { event ->
            if(event.isTrue){
                startSession()
            } else {
                AutoLockManager.cancelSession()
            }
        }
        USBHelper.initialize(this, object : OnDeviceReadyToUse {
            override fun whenDeviceHasPermission(device: UsbDevice) {
                Logger.i("Device has permission ${device.manufacturerName} __ ${device.productName}")
                if (device.manufacturerName.equals(USBHelper.EPSON_PRINTER, ignoreCase = true)) {
                    //USB Printer
                    if (device.deviceName.isNotEmpty() && device.productName != null && device.productName != "") {
                        Logger.i("Printer Found :: Model::" + device.productName + " : Address " + device.deviceName)
                        printerSelectRepo.updateUSBNativePrinter(device.deviceName, device.productName!!)
                    }
                }
            }

            override fun whenDeviceDetached(device: UsbDevice) {
                Logger.i("Device Detached ${device.manufacturerName} __ ${device.productName}")
                if (device.manufacturerName.toString()
                        .contains(USBHelper.EPSON_PRINTER) && device.deviceName.isNotEmpty() && device.productName != null && device.productName != ""
                ) {
                    Logger.i("Printer Detached :: Model::" + device.productName + " : Address " + device.deviceName)
                    printerSelectRepo.removeUsbNativeIp(device.deviceName)
                }
            }

        })
    }

    override fun onResume() {
        super.onResume()
        if (myPrefs[MyPrefs.IS_ACTIVITY_TIMEOUT_ON, false]) {
            startSession()
        }
    }

    fun startSession() {
        AutoLockManager.startUserSession(sessionScope) {
            EventBusCustom.post(
                tag = EventType.AUTO_LOCK,
                event = CommonBoolEventModel(true)
            )
        }
    }

    private fun resetSession() {
        AutoLockManager.resetUserSession(sessionScope) {
            EventBusCustom.post(
                tag = EventType.AUTO_LOCK,
                event = CommonBoolEventModel(true)
            )
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        if (myPrefs[MyPrefs.IS_ACTIVITY_TIMEOUT_ON, false]) {
            resetSession()
        }
    }
}