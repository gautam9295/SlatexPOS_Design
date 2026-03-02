package com.slatex.pos.di

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import com.slatex.pos.data.local.room.AppDatabase
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.EmployeeDao
import com.slatex.pos.data.local.room.dao.FloorDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.local.room.dao.TableDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executors
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {

    @Provides
    @Singleton
    fun provideRoomDBInstance(application: Application): AppDatabase {
        return Room.databaseBuilder(application, AppDatabase::class.java, "AppDb")
            .fallbackToDestructiveMigration()
            .allowMainThreadQueries()
            .setQueryCallback(queryCallback, Executors.newSingleThreadExecutor())
//            .addMigrations(migrationFrom1to2)
//            .addMigrations(migrationFrom2To3)
            .build()
    }

    private val queryCallback = RoomDatabase.QueryCallback { sqlQuery, bindArgs ->
        // below condition is for log the query which is performing
//        if (BuildConfig.DEBUG && sqlQuery.contains("SELECT * FROM TableDetails")) {
//            Logger.i("SQL Query:: $sqlQuery ==> Args :: $bindArgs")
//        }
    }


    @Provides
    @Singleton
    fun provideCustomerProfileDao(appDatabase: AppDatabase) = appDatabase.customerProfileDao()


    @Provides
    @Singleton
    fun transactionHistoryDao(appDatabase: AppDatabase) = appDatabase.transactionHistoryDao()


    @Provides
    @Singleton
    fun orderActionSyncHistoryDao(appDatabase: AppDatabase) =
        appDatabase.orderActionSyncHistoryDao()

    @Provides
    @Singleton
    fun orderDetailsDao(appDatabase: AppDatabase) = appDatabase.orderDetailsDao()

    @Provides
    @Singleton
    fun splitOptionPaymentDao(appDatabase: AppDatabase) = appDatabase.splitOptionPaymentDao()

    @Provides
    @Singleton
    fun provideOrderDiscountDao(appDatabase: AppDatabase) = appDatabase.orderDiscountDao()

    @Provides
    @Singleton
    fun provideOrderItemsDao(appDatabase: AppDatabase) = appDatabase.orderItemsDao()

    @Provides
    @Singleton
    fun provideOrderItemsStepDao(appDatabase: AppDatabase) = appDatabase.orderItemsStepDao()

    @Provides
    @Singleton
    fun provideOrderPaymentDetailsDao(appDatabase: AppDatabase) =
        appDatabase.orderPaymentDetailsDao()

    @Provides
    @Singleton
    fun provideOrderTaxesDao(appDatabase: AppDatabase) = appDatabase.orderTaxesDao()


    @Provides
    @Singleton
    fun provideCanvasItemDao(appDatabase: AppDatabase) = appDatabase.canvasItemDao()

    @Provides
    @Singleton
    fun provideBranchDetailDao(appDatabase: AppDatabase) = appDatabase.branchDetailDao()
    @Provides
    @Singleton
    fun provideOrderModeDao(appDatabase: AppDatabase) = appDatabase.orderModeDao()
    @Provides
    @Singleton
    fun provideEmployeeDao(appDatabase: AppDatabase) = appDatabase.employeeDao()
    @Provides
    @Singleton
    fun provideBreakInBreakOutDao(appDatabase: AppDatabase) = appDatabase.breakInBreakOutDao()
    @Provides
    @Singleton
    fun provideCheckInCheckOutDao(appDatabase: AppDatabase) = appDatabase.checkInCheckOutDao()
    @Provides
    @Singleton
    fun provideFloorDao(appDatabase: AppDatabase) = appDatabase.floorDao()
    @Provides
    @Singleton
    fun provideTableDao(appDatabase: AppDatabase) = appDatabase.tableDao()

    @Provides
    @Singleton
    fun provideOfflineOrderStoreDao(appDatabase: AppDatabase) = appDatabase.offlineOrderStoreDao()

    @Provides
    @Singleton
    fun provideOrderTypeDao(appDatabase: AppDatabase) = appDatabase.orderTypeDao()

    @Provides
    @Singleton
    fun provideMenuListDao(appDatabase: AppDatabase) = appDatabase.menuListDao()

    @Provides
    @Singleton
    fun provideMenuItemDao(appDatabase: AppDatabase) = appDatabase.menuItemDao()

    @Provides
    @Singleton
    fun provideMenuCatDao(appDatabase: AppDatabase) = appDatabase.menuCatDao()

    @Provides
    @Singleton
    fun providePrinterDetailDao(appDatabase: AppDatabase) = appDatabase.printerDetailDao()

    @Provides
    @Singleton
    fun provideCashDrawerDetailsDao(appDatabase: AppDatabase) = appDatabase.cashDrawerDetailsDao()

    @Provides
    @Singleton
    fun providePaymentDetailsDao(appDatabase: AppDatabase) = appDatabase.paymentDetailsDao()


    @Provides
    @Singleton
    fun provideBranchCateStepDao(appDatabase: AppDatabase) = appDatabase.branchCateStepDao()

    @Provides
    @Singleton
    fun provideBranchStepItemDao(appDatabase: AppDatabase) = appDatabase.branchStepItemDao()


    @Provides
    @Singleton
    fun provideBranchStepPriceItemDao(appDatabase: AppDatabase) = appDatabase.branchStepPriceItemDao()



    @Provides
    @Singleton
    fun provideBranchStepRefDao(appDatabase: AppDatabase) = appDatabase.branchStepRefDao()

    @Provides
    @Singleton
    fun provideUserDao(appDatabase: AppDatabase) = appDatabase.userDao()



    @Provides
    @Singleton
    fun provideDriverDetailDao(appDatabase: AppDatabase) = appDatabase.driverDetailDao()


    @Provides
    @Singleton
    fun provideTaxDetailsDao(appDatabase: AppDatabase) = appDatabase.taxDetailsDao()



    @Provides
    @Singleton
    fun provideDriverSettingDao(appDatabase: AppDatabase) = appDatabase.driverSettingDao()



    @Provides
    @Singleton
    fun provideGratuityDetailsDao(appDatabase: AppDatabase) = appDatabase.gratuityDetailsDao()


    @Provides
    @Singleton
    fun provideTipsListDao(appDatabase: AppDatabase) = appDatabase.tipsListDao()

    @Provides
    @Singleton
    fun provideTenderPriceDetailsDao(appDatabase: AppDatabase) = appDatabase.tenderPriceDetailsDao()


    @Provides
    @Singleton
    fun providePrintJobDao(appDatabase: AppDatabase) = appDatabase.printJobDao()

    @Provides
    @Singleton
    fun failedPrinterDetailsDao(appDatabase: AppDatabase) = appDatabase.failedPrinterDetailsDao()

    @Provides
    @Singleton
    fun provideAllOrderDataDao(appDatabase: AppDatabase) = appDatabase.allOrderDataDao()

    @Provides
    @Singleton
    fun provideOrderTransactionHistoryDao(appDatabase: AppDatabase) = appDatabase.orderTransactionHistoryDao()
}