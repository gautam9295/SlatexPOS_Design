package com.slatex.pos.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.BranchCateStepDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BranchStepItemDao
import com.slatex.pos.data.local.room.dao.BranchStepPriceItemDao
import com.slatex.pos.data.local.room.dao.BranchStepRefDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.local.room.dao.CashDrawerDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.CustomerProfileDao
import com.slatex.pos.data.local.room.dao.DriverDetailDao
import com.slatex.pos.data.local.room.dao.DriverSettingDao
import com.slatex.pos.data.local.room.dao.EmployeeDao
import com.slatex.pos.data.local.room.dao.FailedPrinterDao
import com.slatex.pos.data.local.room.dao.FloorDao
import com.slatex.pos.data.local.room.dao.GratuityDetailsDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderDiscountDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.OrderItemsStepDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.local.room.dao.OrderPaymentDetailsDao
import com.slatex.pos.data.local.room.dao.OrderTaxesDao
import com.slatex.pos.data.local.room.dao.OrderTransactionHistoryDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.local.room.dao.PaymentDetailsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.local.room.dao.SplitOptionPaymentDao
import com.slatex.pos.data.local.room.dao.TableDao
import com.slatex.pos.data.local.room.dao.TaxDetailsDao
import com.slatex.pos.data.local.room.dao.TenderPriceDetailsDao
import com.slatex.pos.data.local.room.dao.TipsListDao
import com.slatex.pos.data.local.room.dao.TransactionHistoryDao
import com.slatex.pos.data.local.room.dao.UserDao
import com.slatex.pos.domain.dto.print.FailedPrinterModel
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.local_sync.OrderActionSyncModel
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.order.OrderTransaction
import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.BranchCateStep
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.BranchStepRef
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.CategoryListItem
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.CustomerProfileItem
import com.slatex.pos.domain.dto.response.sync.DriverDetail
import com.slatex.pos.domain.dto.response.sync.DriverSetting
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.MenuListItem
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail
import com.slatex.pos.domain.dto.response.sync.TipsList
import com.slatex.pos.domain.dto.response.sync.UserDetails
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import com.slatex.pos.domain.order.models.AllOrderData


@Database(
    entities = [
        CanvasItem::class,
        CustomerProfileItem::class,
        OrderActionSyncModel::class,
        OrderDetailsItem::class,
        OrderDiscountItem::class,
        OrderItemsItem::class,
        OrderItemsStepItem::class,
        OrderPaymentDetailsItem::class,
        OrderTransactionHistory::class,
        OrderTaxesItem::class,
        OrderTransaction::class,
        SplitOptionPayments::class,
        BranchDetail::class,
        OrderMode::class,
        EmpList::class,
        BreakInBreakOut::class,
        CheckInCheckOut::class,
        FloorList::class,
        TableList::class,
        OfflineOrderStore::class,
        OrderTypeList::class,
        MenuListItem::class,
        ItemListItem::class,
        CategoryListItem::class,
        PaymentDetails::class,
        PrinterDetail::class,
        CashDrawerDetails::class,
        CashDrawerHistory::class,
        BranchCateStep::class,
        BranchStepItem::class,
        BranchStepPriceItem::class,
        BranchStepRef::class,
        UserDetails::class,
        DriverDetail::class,
        TaxDetails::class,
        DriverSetting::class,
        GratuityDetails::class,
        TipsList::class,
        TenderPriceDetail::class,
        PrintJobEntity::class,
        FailedPrinterModel::class,
        AllOrderData::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerProfileDao(): CustomerProfileDao
    abstract fun transactionHistoryDao(): TransactionHistoryDao
    abstract fun orderActionSyncHistoryDao(): OrderActionSyncHistoryDao
    abstract fun orderDetailsDao(): OrderDetailsDao
    abstract fun splitOptionPaymentDao(): SplitOptionPaymentDao
    abstract fun orderDiscountDao(): OrderDiscountDao
    abstract fun orderItemsDao(): OrderItemsDao
    abstract fun orderItemsStepDao(): OrderItemsStepDao
    abstract fun orderPaymentDetailsDao(): OrderPaymentDetailsDao
    abstract fun orderTaxesDao(): OrderTaxesDao
    abstract fun canvasItemDao(): CanvasItemDao
    abstract fun branchDetailDao(): BranchDetailDao
    abstract fun orderModeDao(): OrderModeDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun breakInBreakOutDao(): BreakInBreakOutDao
    abstract fun checkInCheckOutDao(): CheckInCheckOutDao
    abstract fun floorDao(): FloorDao
    abstract fun tableDao(): TableDao
    abstract fun offlineOrderStoreDao(): OfflineOrderStoreDao
    abstract fun orderTypeDao(): OrderTypeDao
    abstract fun menuListDao(): MenuListDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun menuCatDao(): MenuCatDao
    abstract fun printerDetailDao(): PrinterDetailDao
    abstract fun cashDrawerDetailsDao(): CashDrawerDao
    abstract fun paymentDetailsDao(): PaymentDetailsDao

    abstract fun branchCateStepDao(): BranchCateStepDao
    abstract fun branchStepItemDao(): BranchStepItemDao
    abstract fun branchStepPriceItemDao(): BranchStepPriceItemDao
    abstract fun branchStepRefDao(): BranchStepRefDao
    abstract fun userDao(): UserDao
    abstract fun driverDetailDao(): DriverDetailDao
    abstract fun taxDetailsDao(): TaxDetailsDao
    abstract fun driverSettingDao(): DriverSettingDao
    abstract fun gratuityDetailsDao(): GratuityDetailsDao
    abstract fun tipsListDao(): TipsListDao

    abstract fun tenderPriceDetailsDao(): TenderPriceDetailsDao

    abstract fun printJobDao(): PrintJobDao
    abstract fun failedPrinterDetailsDao(): FailedPrinterDao
    abstract fun allOrderDataDao(): AllOrderDataDao

    abstract fun orderTransactionHistoryDao(): OrderTransactionHistoryDao

}