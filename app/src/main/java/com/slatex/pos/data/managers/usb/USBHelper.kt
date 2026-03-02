package com.slatex.pos.data.managers.usb

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Handler
import android.os.Looper
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger

object USBHelper {
    const val ACTION_USB_PERMISSION = "com.slatex.pos.USB_PERMISSION"
    const val SCALE_MANUFACTURER = "STMicroelectronics"

    const val EPSON_PRINTER = "EPSON"
    val usbDevicesManufacturers = listOf<String>(SCALE_MANUFACTURER,EPSON_PRINTER)
    private var onDeviceReadyToUse: OnDeviceReadyToUse? = null

    private var usbManager: UsbManager? = null

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            intent?.let {
                when (it.action) {
                    ACTION_USB_PERMISSION -> {
                        Logger.i("USBHelper : Permission Action ")
                        synchronized(this@USBHelper) {
                            val device =
                                intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                            if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                                Logger.i("USBHelper : Device IF - ${device?.manufacturerName} Permission Granted")
                                onPermissionGranted(device)
                            } else {
                                Logger.i("USBHelper : Device ELSE - ${device?.manufacturerName} Permission Granted")
                                Logger.i("USBHelper : Device ELSE - $device Permission Granted")
                                onPermissionDenied(context, device)
                            }
                        }
                    }

                    UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        onDeviceAttached(context, device)
                    }

                    UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        onDeviceDetached(device)
                    }

                    else -> {}
                }
            }
        }
    }

    fun onDeviceAttached(mContext: Context, device: UsbDevice?) {
        device?.let {
            if (usbDevicesManufacturers.contains(it.manufacturerName)){
                if (deviceHasPermission(it)) {
                    onDeviceReadyToUse?.whenDeviceHasPermission(it)
                } else {
                    if (doesDeviceNeedPermission(it)) {
                        // Ask Permission
                        requestUsbPermission(mContext, it)
                    } else {
                        Logger.i("USBHelper Device :: ManufacturerName: ${it.manufacturerName} Does not need permission")
                    }
                }
            }
        }
    }

    fun onDeviceDetached(device: UsbDevice?) {
        device?.let {
            if (usbDevicesManufacturers.contains(it.manufacturerName)){
                onDeviceReadyToUse?.whenDeviceDetached(device)
            }
        }
    }

    fun onPermissionGranted(device: UsbDevice?) {
        device?.let {
            onDeviceReadyToUse?.whenDeviceHasPermission(device)
        }
    }

    fun onPermissionDenied(mContext: Context, device: UsbDevice?) {
        //initAllUsbDevices()
        device?.let {
            if (getConnectedDevices().contains(it)) {
                requestUsbPermission(mContext, it)
            }
        }
    }

    private fun requestUsbPermission(mContext: Context, device: UsbDevice) {
        val permissionIntent = Intent(ACTION_USB_PERMISSION)
        permissionIntent.setPackage(mContext.packageName)
        val pendingIntent =
            PendingIntent.getBroadcast(mContext, 0, permissionIntent, PendingIntent.FLAG_MUTABLE)
        Handler(Looper.getMainLooper()).post {
            usbManager?.requestPermission(device, pendingIntent)
        }
//        usbManager?.requestPermission(device, pendingIntent)

    }

    fun cleanup(mContext: Context) {
        mContext.unregisterReceiver(usbReceiver)
        onDeviceReadyToUse = null
    }

    private fun deviceHasPermission(device: UsbDevice): Boolean =
        usbManager?.hasPermission(device) == true


    private fun getConnectedDevices(): List<UsbDevice> =
        usbManager?.deviceList?.values?.toList() ?: arrayListOf()

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    fun initialize(mContext: Context, onDeviceReadyToUse: OnDeviceReadyToUse) {
        this.onDeviceReadyToUse = onDeviceReadyToUse

        usbManager = mContext.getSystemService(Context.USB_SERVICE) as UsbManager

        val filter = IntentFilter().apply {
            addAction(ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }

        if (VERSION.SDK_INT >= VERSION_CODES.O) {
            mContext.registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            mContext.registerReceiver(usbReceiver, filter)
        }
    }

    fun initAllUsbDevices() {
        for (device in getConnectedDevices()) {
            device.manufacturerName?.let {
                if (usbDevicesManufacturers.contains(it)) {
                    Logger.i("============================================")
                    Logger.i("USBHelper :: DeviceID: ${device.deviceId} ")
                    Logger.i("USBHelper :: DevicePort: ${device} ")
                    Logger.i("USBHelper :: DeviceName: ${device.deviceName} ")
                    Logger.i("USBHelper :: ManufacturerName: ${device.manufacturerName} ")
                    Logger.i("USBHelper :: ProductName: ${device.productName} ")
                    Logger.i("USBHelper :: DeviceClass: ${device.deviceClass}")
                    Logger.i("USBHelper :: DeviceSubClass: ${device.deviceSubclass}")
                    Logger.i("USBHelper :: VendorID: ${device.vendorId} ")
                    Logger.i("USBHelper :: ProductID: ${device.productId}")
                    //                Logger.i("UsbHandler :: Serial No: ${device.serialNumber.toString()}")
//                    Logger.i("USBHelper :: --${translateDeviceClass(device.deviceClass)}")
                    Logger.i("============================================")
                    if (deviceHasPermission(device)) {
                        Logger.i("USBHelper :: Device has permission")
                        onDeviceReadyToUse?.whenDeviceHasPermission(device)
                    } else {
                        Logger.i("USBHelper :: Device need permission")
                        if (doesDeviceNeedPermission(device)) {
                            // Ask Permission
                            Logger.i("USBHelper :: Going to Ask Permission.")
                            requestUsbPermission(MyApp.appContext, device)
                        } else {
                            Logger.i("USBHelper Device :: ManufacturerName: ${device.manufacturerName} Does not need permission")
                        }
                    }
                }
            }
        }
    }

    private fun doesDeviceNeedPermission(device: UsbDevice): Boolean {
        //Fixme : when do accessory work commented for restrict accessory permission
        try {
            for (i in 0 until device.interfaceCount) {
                val usbInterface: UsbInterface = device.getInterface(i)
                Logger.i("USBHelper :: Device Name : ${device.manufacturerName} == Interface class: ${usbInterface.interfaceClass}")

                when (usbInterface.interfaceClass) {
                    UsbConstants.USB_CLASS_PRINTER -> return true // Printer
                    UsbConstants.USB_CLASS_COMM -> return true // Communication devices
                    UsbConstants.USB_CLASS_VENDOR_SPEC -> return true // Vendor-specific devices
                    else -> {
                        // Handle unknown classes
                        Logger.i("USBHelper :: Unknown Interface class: ${usbInterface.interfaceClass}")
                    }
                }
            }
        } catch (e: Exception) {
            Logger.e("Error while checking device permission: ${e.message}")
        }

        // Default: if no interfaces need permission, return false
        return false
    }



}
interface OnDeviceReadyToUse {
    fun whenDeviceHasPermission(device: UsbDevice)
    fun whenDeviceDetached(device: UsbDevice)
}