package com.brine.printer.dagger

import android.content.Context
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterModel
import com.brine.printer.model.PrinterRegion
import com.brine.printer.utils.EposPrinter
import com.brine.printer.writer.PrinterWriter
import com.brine.printer.writer.PrinterWriterListener
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
class PrinterEpsonModule(
    private val eposPrinter: EposPrinter? = null,
    private val printerData: PrinterData? = null,
    private val printerWriterListener: PrinterWriterListener,
    private val context: Context
) {

    @Provides
    @Singleton
    fun providesPrinterEpson(): EposPrinter = eposPrinter
        ?: if (printerData != null) {
            EposPrinter(
                printerData.printerModel.eposModel,
                printerData.printerRegion.eposRegion,
                context
            )
        } else {
            EposPrinter(
                PrinterModel.PRINTER_TM_M10.eposModel,
                PrinterRegion.PRINTER_ANK.eposRegion,
                context
            )
        }

    @Provides
    @Singleton
    fun providesPrinterWriter(eposPrinter: EposPrinter): PrinterWriter =
        PrinterWriter(eposPrinter, printerWriterListener)

    @Provides
    @Singleton
    fun providesCoroutineScope(): CoroutineScope = CoroutineScope(Dispatchers.IO)
}
