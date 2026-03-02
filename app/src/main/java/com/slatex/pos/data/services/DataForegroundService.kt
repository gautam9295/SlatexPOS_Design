package com.slatex.pos.data.services

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.lifecycle.lifecycleScope
import com.slatex.pos.MyApp
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.service.DataForegroundServiceRepo
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@AndroidEntryPoint
class DataForegroundService : Service() {

    @Inject
    lateinit var notificationHelper: NotificationHelper
    @Inject
    lateinit var myPrefs: MyPrefs
    @Inject
    lateinit var dataForegroundServiceRepo: DataForegroundServiceRepo

    // ---- Service Coroutine Scope ----
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    // ---- Jobs ----
    private var syncOrdersJob: Job? = null
    private var futureOrderJob: Job? = null
    private var cashDrawerJob: Job? = null
    private var pendingFutureToAcceptJob: Job? = null
    private var resyncOrdersFromMainServerJob: Job? = null

    // ---- Mutex to prevent overlapping sync ----
    private val syncMutex = Mutex()

    override fun onCreate() {
        super.onCreate()

        val notification = notificationHelper.createNotification(
            this,
            "POS Service Running...",
            "Managing background tasks"
        )
        serviceScope.launch {
            EventBusCustom.subscribe<CommonBoolEventModel>(
                tag = EventType.WIFI_CONNECTION_EVENT,
                scope = serviceScope
            ) { event ->
                if (event.isTrue) {
                    stopSyncOrdersJob()
                    startSyncOrdersJob()
                } else {
                    stopSyncOrdersJob()
                }
            }
        }

        startForeground(1, notification)
        startSyncOrdersJob()
        startCashDrawerJob()
        startFutureOrderJob()
//        startResyncOrdersFromMainServerJob()
        // startPendingFutureToAcceptJob() // enable if needed
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAllJobs()
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    // --------------------------------------------------
    // 🔁 Main Sync Job (REPLACES Handler + Runnable)
    // Every 10 seconds
    // --------------------------------------------------
    private fun startSyncOrdersJob() {
        if (syncOrdersJob?.isActive == true) return

        syncOrdersJob = dataForegroundServiceRepo
            .startObservingOfflineOrders(serviceScope)

        Logger.i("Flow Sync Job STARTED")
        /* syncOrdersJob = serviceScope.launch {
             while (isActive) {
                 syncMutex.withLock {
                     if (isOnline(this@DataForegroundService)) {
                         dataForegroundServiceRepo.getOfflineOrder()
 //                        dataForegroundServiceRepo.getAllOrderGenerateTicketInvoice()
                     }
                 }
                 delay(10_000L)
             }
         }*/
    }

    private fun stopSyncOrdersJob() {
        Logger.i("Flow Sync Job STOPPED")
        syncOrdersJob?.cancel()
        syncOrdersJob = null
    }

    // --------------------------------------------------
    // 💵 Cash Drawer Job (Every 5 sec)
    // --------------------------------------------------
    private fun startCashDrawerJob() {
        if (cashDrawerJob?.isActive == true) return

        cashDrawerJob = serviceScope.launch {
            while (isActive) {
                if (myPrefs[MyPrefs.C_EMPLOYEE_ID, 0] != 0) {
                    val (needToCloseCashDrawer, needToAutoClockOut) = dataForegroundServiceRepo.needToCloseCashDrawerAndAutoClockOut()
                    if (needToCloseCashDrawer) {
                        myPrefs[MyPrefs.TIME_TO_CLOSE_CASH_DRAWER] = true
                    }
                    if (needToAutoClockOut) {
                        val isAllTimeCardEventSynced = dataForegroundServiceRepo.checkAnyTimeCardEventIsPendingToProcess()
                        if(isAllTimeCardEventSynced){
                            myPrefs[MyPrefs.TIME_TO_RESET_CLOCK_IN_OUT] = true
                            dataForegroundServiceRepo.autoClockOut()
                        }
                    }
                }
                delay(5_000L)
            }
        }
    }

    private fun stopCashDrawerJob() {
        cashDrawerJob?.cancel()
        cashDrawerJob = null
    }

    // --------------------------------------------------
    // 📅 Future Order Job (Every 5 sec)
    // --------------------------------------------------
    private fun startFutureOrderJob() {
        if (futureOrderJob?.isActive == true) return

        futureOrderJob = serviceScope.launch {
            while (isActive) {
                dataForegroundServiceRepo.startCheckingFutureOrder()
                delay(5_000L)
            }
        }
    }

    private fun stopFutureOrderJob() {
        futureOrderJob?.cancel()
        futureOrderJob = null
    }

    // --------------------------------------------------
    // 🔁 ReSync From Main Server (Every 60 sec)
    // --------------------------------------------------
    private fun startResyncOrdersFromMainServerJob() {
        if (resyncOrdersFromMainServerJob?.isActive == true) return

        resyncOrdersFromMainServerJob = serviceScope.launch {
            while (isActive) {
                delay(60_000L)
                if (isOnline(applicationContext)) {
                    dataForegroundServiceRepo.reSyncEventList()
                }
            }
        }
    }

    private fun stopResyncOrdersFromMainServerJob() {
        resyncOrdersFromMainServerJob?.cancel()
        resyncOrdersFromMainServerJob = null
    }

    // --------------------------------------------------
    // 🧹 Pending Future Orders (Optional)
    // --------------------------------------------------
    private fun startPendingFutureToAcceptJob() {
        if (pendingFutureToAcceptJob?.isActive == true) return
        pendingFutureToAcceptJob =
            dataForegroundServiceRepo.startObservingPendingOrdersWithRepeat()
    }

    private fun stopPendingFutureToAcceptJob() {
        pendingFutureToAcceptJob?.cancel()
        pendingFutureToAcceptJob = null
    }

    // --------------------------------------------------
    // 🛑 Stop Everything
    // --------------------------------------------------
    private fun stopAllJobs() {
        stopSyncOrdersJob()
        stopCashDrawerJob()
        stopFutureOrderJob()
        stopPendingFutureToAcceptJob()
        stopResyncOrdersFromMainServerJob()
    }
}
