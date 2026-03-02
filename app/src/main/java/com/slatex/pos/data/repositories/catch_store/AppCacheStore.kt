package com.slatex.pos.data.repositories.catch_store

import android.view.MenuItem
import com.slatex.pos.data.local.room.dao.GratuityDetailsDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.local.room.dao.TaxDetailsDao
import com.slatex.pos.di.ApplicationScope
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCacheStore @Inject constructor(
    taxDetailsDao: TaxDetailsDao,
    gratuityDetailsDao: GratuityDetailsDao,
    printerDetailDao: PrinterDetailDao,
    @ApplicationScope appScope: CoroutineScope
) {

    /* ---------------- TAX ---------------- */

    val globalTaxes: StateFlow<List<TaxDetails>> =
        taxDetailsDao.getAllTaxesFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    /* ---------------- GRATUITY ---------------- */

    val gratuities: StateFlow<List<GratuityDetails>> =
        gratuityDetailsDao.getGratuityDetailsFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    /* ---------------- PRINTERS ---------------- */

    val kotPrinters: StateFlow<List<PrinterDetail>> =
        printerDetailDao.getKotPrinterListFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    val invoicePrinters: StateFlow<List<PrinterDetail>> =
        printerDetailDao.getInvoicePrinterListFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    val cashDrawerPrinters: StateFlow<List<PrinterDetail>> =
        printerDetailDao.getCashDrawerPrinterListFlow()
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

}
