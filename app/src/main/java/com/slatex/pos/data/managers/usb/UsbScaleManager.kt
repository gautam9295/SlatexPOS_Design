package com.slatex.pos.data.managers.usb

import android.content.Context
import com.slatex.pos.core.utils.Logger
import com.starmicronics.starmgsio.ConnectionInfo
import com.starmicronics.starmgsio.Scale
import com.starmicronics.starmgsio.ScaleCallback
import com.starmicronics.starmgsio.ScaleData
import com.starmicronics.starmgsio.ScaleOutputConditionSetting
import com.starmicronics.starmgsio.ScaleSetting
import com.starmicronics.starmgsio.ScaleType
import com.starmicronics.starmgsio.StarDeviceManager
import com.starmicronics.starmgsio.StarDeviceManagerCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsbScaleManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var starDeviceManager: StarDeviceManager? = null
    private val _usbDevices = mutableListOf<ConnectionInfo>()
    val usbDevices: List<ConnectionInfo> get() = _usbDevices

    private var currentScale: Scale? = null
    private var currentScaleType: ScaleType? = null

    private val _scaleReadingFlow = MutableStateFlow<ScaleData?>(null)
    val scaleReadingFlow: StateFlow<ScaleData?> = _scaleReadingFlow

    fun initialize() {
        if (starDeviceManager == null) {
            starDeviceManager = StarDeviceManager(context, StarDeviceManager.InterfaceType.USB)
        }
    }

    fun startUsbScan(onFound: (() -> Unit)? = null) {
        _usbDevices.clear()
        starDeviceManager?.scanForScales(object : StarDeviceManagerCallback() {
            override fun onDiscoverScale(connectionInfo: ConnectionInfo) {
                if (!_usbDevices.any { it.identifier == connectionInfo.identifier }) {
                    _usbDevices.add(connectionInfo)
                    onFound?.invoke()
                }
            }
        })
    }

    fun stopScan() {
        starDeviceManager?.stopScan()
    }

    fun connectToScale(identifier: String, scaleType: ScaleType) {
        val info = ConnectionInfo.Builder()
            .setUsbInfo(identifier)
            .setBaudRate(1200)
            .build()

        val scale = starDeviceManager?.createScale(info)
        currentScale = scale
        currentScaleType = scaleType

        scale?.connect(object : ScaleCallback() {
            override fun onConnect(scale: Scale, status: Int) {
                if (status != Scale.CONNECT_SUCCESS) {
                    Logger.e(tag = "UsbScaleManager", msg = "Scale connect failed: $status")
                    currentScale = null
                }
            }

            override fun onDisconnect(scale: Scale, status: Int) {
                currentScale = null
                _scaleReadingFlow.value = null
            }

            override fun onReadScaleData(scale: Scale, scaleData: ScaleData) {
                if (scaleData.status == ScaleData.Status.ERROR || scaleData.dataType == ScaleData.DataType.INVALID) {
                    // Log and skip this invalid reading
                    Logger.w(tag = "UsbScaleManager", msg = "Invalid scale data: $scaleData")
                    return
                }
                if (scaleData.status == ScaleData.Status.STABLE){
                    _scaleReadingFlow.value = scaleData // Only emit valid data
                }
            }

            override fun onUpdateSetting(scale: Scale, scaleSetting: ScaleSetting, status: Int) {}
            override fun onUpdateOutputConditionSetting(
                scale: Scale,
                setting: ScaleOutputConditionSetting,
                status: Int
            ) {
            }
        })
//        scale?.updateOutputConditionSetting(ScaleOutputConditionSetting.ContinuousOutputAtStableTimes)
    }

    fun setZeroPointAdjustment(){
        currentScale?.updateSetting(ScaleSetting.ZeroPointAdjustment)
    }

    fun disconnectScale() {
        currentScale?.disconnect()
        currentScale = null
    }

    fun clear() {
        stopScan()
        disconnectScale()
        _usbDevices.clear()
    }
}