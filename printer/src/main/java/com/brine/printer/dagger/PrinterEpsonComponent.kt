package com.brine.printer.dagger

import com.brine.printer.PrinterEpson
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [PrinterEpsonModule::class])
interface PrinterEpsonComponent {
    fun inject(printerEpson: PrinterEpson)
}
