package com.slatex.pos.data.repositories.print

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.domain.dto.print.AssignUsbPrinter
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.util.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.all
import kotlin.collections.filter
import kotlin.collections.groupingBy
import kotlin.collections.isNotEmpty
import kotlin.jvm.java

@Singleton
class UsbPrinterSelectRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private var printerDao: PrinterDetailDao
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _showDialog = MutableLiveData<Event<Triple<List<PrinterDetail>, String, String>>>()
    var showDialog: LiveData<Event<Triple<List<PrinterDetail>, String, String>>> = _showDialog

    private val _showNotMatchingDialog = MutableLiveData<Event<String>>()
    var showNotMatchingDialog: LiveData<Event<String>> = _showNotMatchingDialog

    fun updateUSBNativePrinter(address: String, modelName: String) {
        // Implement USB native printer update logic here
        scope.launch(Dispatchers.IO) {
            try {
                val mPrinterList: ArrayList<PrinterDetail> =
                    getAllEPSONUSBPrinters() ?: kotlin.collections.ArrayList()
                if (mPrinterList.isNotEmpty()) {

                    // Step 1: Find names that have type "USB Native" and more than one occurrence
                    val namesWithMultipleTypeUsbNative = mPrinterList
                        .filter { it.printerType == 3 && modelName.contains(it.modelName.toString(),ignoreCase = true) }
                        .groupBy { it.modelName.toString().lowercase() }
                        .filter { it.value.size > 1 }
                        .keys

                    // Step 2: Filter items that have type "USB Native" and names in the identified set
                    val result = mPrinterList.filter {
                        it.printerType == 3 && it.modelName.toString()
                            .lowercase() in namesWithMultipleTypeUsbNative
                    }
                    // Print results
                    result.forEach { item -> Logger.i("Name: ${item.modelName}, Type: ${item.printerType}") }
                    if (result.isNotEmpty()) {
                        _showDialog.postValue(Event(Triple(result, address, modelName)))
                    } else {
                        val assignPrinterList = myPrefs.getList(MyPrefs.ASSIGN_USB_PRINTER, AssignUsbPrinter::class.java).orEmpty()
                        for (i in mPrinterList.indices) {
                            val tempModelName = mPrinterList[i].modelName.toString()
                            val isMatch = tempModelName.contains(
                                modelName,
                                ignoreCase = true
                            ) || modelName.contains(tempModelName, ignoreCase = true)

                            if (mPrinterList[i].printerType == 3 && isMatch) {
                                Logger.i("Going to Update ")
                                mPrinterList[i].printerId?.let { id ->
                                    if (assignPrinterList.none { it.printerId == id }) {
                                        myPrefs.putList(
                                            MyPrefs.ASSIGN_USB_PRINTER,
                                            assignPrinterList + AssignUsbPrinter(id, address)
                                        )
                                    }
                                }
                                updateUSBNativeFlag(address, mPrinterList[i].printerId ?: 0)
                            } else {
                                Logger.i("Going to Not Update 2")
                            }
                        }
                        if (mPrinterList.all {
                                it.printerType == 3 && !modelName.contains(it.modelName.toString(),ignoreCase = true)
                            }) {
                            _showNotMatchingDialog.postValue(Event("$modelName does not available in your printer list."))
                        }
                    }
                }
            } catch (e: Exception) {
                Logger.e("USB Native Printer: " + e.localizedMessage)
                e.localizedMessage
            }
        }
    }

    private fun getAllEPSONUSBPrinters(): ArrayList<PrinterDetail>? {
        return printerDao.getEPSONUSBPrinters() as? ArrayList<PrinterDetail>
    }

    fun updateUSBNativeFlag(ipAddress: String, printerBranchId: Int) {
        scope.launch(Dispatchers.IO) {
            //Clear and Add IpAddress
            printerDao.updateUSBNativeClear(3, printerBranchId)
            printerDao.updateUSBNativeWithId(ipAddress, 3, printerBranchId)
        }
    }

    private fun clearUSBNativeFlag(printerBranchId: Int) {
        scope.launch(Dispatchers.IO) {
            val assignPrinterList = myPrefs.getList(MyPrefs.ASSIGN_USB_PRINTER, AssignUsbPrinter::class.java).orEmpty()
            val updatedList = assignPrinterList.toMutableList().apply {
                removeAll { it.printerId == printerBranchId }
            }
            myPrefs.putList(MyPrefs.ASSIGN_USB_PRINTER, updatedList)
            printerDao.updateUSBNativeClear(3, printerBranchId)
        }
    }

    fun isUSBPrinterAvailable(): Boolean {
        return printerDao.getEPSONUSBPrintersCount() > 0
    }

    fun hasDuplicateNames(items: List<PrinterDetail>): Boolean {
        return items.groupingBy { it.modelName.toString().lowercase() }
            .eachCount()
            .any { it.value > 1 }
    }

    private fun hasDuplicateNamesOfUSBNative(items: List<PrinterDetail>): Boolean {
        return items.filter {
            it.printerType == 3
        }
            .groupingBy { it.modelName.toString().lowercase() }
            .eachCount()
            .any { it.value > 1 }
    }

    fun removeUsbNativeIp(ipAddress: String) {
        val printerToRemoveIp = printerDao.getPrintByIpAddress(ipAddress)
        printerToRemoveIp?.let {
            if (it.printerId != null && it.printerId > 0) {
                clearUSBNativeFlag(it.printerId)
            }
        }
    }
}