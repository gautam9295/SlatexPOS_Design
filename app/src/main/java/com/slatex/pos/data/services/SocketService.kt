package com.slatex.pos.data.services

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.os.SystemClock
import com.slatex.pos.MyApp
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.service.SocketRepository
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import dagger.hilt.android.AndroidEntryPoint
import io.socket.client.Socket
import io.socket.client.Socket.EVENT_CONNECT
import io.socket.client.Socket.EVENT_CONNECT_ERROR
import io.socket.client.Socket.EVENT_DISCONNECT
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import kotlin.collections.get

@AndroidEntryPoint
class SocketService : Service() {

    companion object {
        private val TAG = SocketService::class.java.simpleName

        private const val CONNECT_TO_ROOM = "connectToRoom"
        private const val NEW_ORDER = "newOrder"
        private const val NEW_TERMINAL_ASSIGN_FOR_WEB_ORDER = "assign_terminal_for_weborder"
        private const val ORDER_EVENT_RECEIVED = "ORDER_EVENT_RECEIVED"
        private const val RESPONSE_PENDING_ORDER_EVENT = "RESPONSE_PENDING_ORDER_EVENT"
        private const val SYNC_EVENT_POS = "sync_event_pos"
    }

    private val myPrefs = MyPrefs()

    @Inject lateinit var socket: Socket
    @Inject lateinit var socketRepository: SocketRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    // 🔥 Background service scope (NO MAIN THREAD)
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Default)

    private var kotPrinterList: List<PrinterDetail> = emptyList()
    private var invoicePrinterList: List<PrinterDetail> = emptyList()
    private var branchDetail: BranchDetail? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_USER_PRESENT) {
                Logger.i("User unlocked — checking socket")
                serviceScope.launch {
                    if (!socket.connected()) {
                        Logger.i("Reconnecting socket after unlock")
                        socket.connect()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        Logger.i("$TAG :: onCreate")

        startForeground(
            1,
            notificationHelper.createNotification(
                this,
                "POS Service Running...",
                "Managing background tasks"
            )
        )

        registerReceiver(receiver, IntentFilter(Intent.ACTION_USER_PRESENT))

        setupSocketListeners()
        collectMasterData()

        serviceScope.launch {
            if (!socket.connected()) {
                Logger.i("Initial socket connection...")
                socket.connect()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.i("$TAG :: onStartCommand")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Logger.i("$TAG :: onDestroy")

        unregisterReceiver(receiver)
        stopSocketService()

        // 🔥 Cancel all coroutines to avoid leaks
        serviceJob.cancel()

        super.onDestroy()
    }

    private fun collectMasterData() {
        // KOT Printers
        serviceScope.launch(Dispatchers.IO) {
            socketRepository.getKotPrinterList()
                .catch { emit(emptyList()) }
                .collect { kotPrinterList = it }
        }

        // Invoice Printers
        serviceScope.launch(Dispatchers.IO) {
            socketRepository.getInvoicePrinterList()
                .catch { emit(emptyList()) }
                .collect { invoicePrinterList = it }
        }

        // Branch Detail
        serviceScope.launch(Dispatchers.IO) {
            socketRepository.getBranchDetail()
                .catch { }
                .collect { branchDetail = it }
        }
    }

    private fun setupSocketListeners() {
        serviceScope.launch {
            socket.on(EVENT_CONNECT) {
                serviceScope.launch(Dispatchers.IO) { handleConnect() }
            }

            socket.on(EVENT_DISCONNECT) {
                Logger.w("$TAG :: EVENT_DISCONNECT")
            }

            socket.on(EVENT_CONNECT_ERROR) { args ->
                Logger.e("$TAG :: EVENT_CONNECT_ERROR :: ${args.contentToString()}")
            }

            socket.on(SYNC_EVENT_POS) { args ->
                Logger.d("Received SYNC_EVENT_POS: ${args.contentToString()}")
                serviceScope.launch(Dispatchers.IO) { handleSyncEvent(args) }
            }

            socket.on(NEW_ORDER) { args ->
                Logger.d("Received NEW_ORDER: ${args.contentToString()}")
                serviceScope.launch(Dispatchers.IO) { handleNewOrder(args) }
            }

            socket.on(NEW_TERMINAL_ASSIGN_FOR_WEB_ORDER) { args ->
                Logger.d("Received NEW_TERMINAL_ASSIGN_FOR_WEB_ORDER: ${args.contentToString()}")
                serviceScope.launch(Dispatchers.IO) {
                    handleTerminalAssign(args)
                }
            }

            socket.on(ORDER_EVENT_RECEIVED) { args ->
                Logger.d("Received ORDER_EVENT_RECEIVED: ${args.contentToString()}")
                serviceScope.launch(Dispatchers.IO) {
                    handleOrderEventReceived(args)
                }
            }
            socket.on(RESPONSE_PENDING_ORDER_EVENT){ args ->
                Logger.d("Received RESPONSE_PENDING_ORDER_EVENT: ${args.contentToString()}")
                serviceScope.launch(Dispatchers.IO) {
                    handlePendingOrderEventReceived(args)
                }
            }
        }
    }

    // -------------------- HANDLERS (BACKGROUND) --------------------

    private fun handleConnect() {
        Logger.i("$TAG :: EVENT_CONNECT (bg)")

        val branchId = myPrefs[MyPrefs.BRANCH_ID, 0]
        if (branchId <= 0) return

        socketRepository.addSocketCommonEmitParams()?.let { connectJSONObject ->
            Logger.i("Connect To Room Json ==> $connectJSONObject")
//        val room = "branch_$branchId"
            socket.emit(CONNECT_TO_ROOM, connectJSONObject)
        }
    }

    private suspend fun handleNewOrder(args: Array<Any>) {
        try {
            val jsonObject = args[0] as JSONObject
            Logger.i("🆕 NEW_ORDER (bg): $jsonObject")

            withContext(Dispatchers.Main) {
                MyApp.notificationSound.play()
            }

            socketRepository.insertOrder(
                jsonObject,
                branchDetail,
                kotPrinterList,
                invoicePrinterList
            )
        } catch (e: Exception) {
            Logger.e("❌ Error parsing NEW_ORDER: $e")
        }
    }

    private suspend fun handleSyncEvent(args: Array<Any>) {
        val payload = args[0] as JSONObject
        Logger.i("🔄 SYNC_EVENT_POS (bg): $payload")

        val eventId = payload.optInt("m_event_sync_list_id")
        socketRepository.eventWiseSyncTerminal(eventId)
    }

    private suspend fun handleTerminalAssign(args: Array<Any>) {
        try {
            val jsonObject = args[0] as JSONObject
            socketRepository.newTerminalAssignForWebOrder(jsonObject)
        } catch (e: Exception) {
            Logger.e("❌ Terminal assign parse error: $e")
        }
    }

    private suspend fun handleOrderEventReceived(args: Array<Any>) {
        try {
            val jsonObject = args[0] as JSONObject
            socketRepository.newEventReceive(jsonObject)
        } catch (e: Exception) {
            Logger.e("❌ Order event parse error: $e")
        }
    }

    private suspend fun handlePendingOrderEventReceived(args: Array<Any>) {
        try {
            val jsonObject = args[0] as JSONObject
            socketRepository.handPendingOrderEvents(jsonObject)
        } catch (e: Exception) {
            Logger.e("❌ Pending Order event parse error: $e")
        }
    }


    private fun stopSocketService() {
        serviceScope.launch {
            try {
                socket.disconnect()
                socket.off()
                socket.close()
            } catch (e: Exception) {
                Logger.e("stopSocketService error: $e")
            }
        }
        stopSelf()
    }

    @SuppressLint("UnspecifiedImmutableFlag")
    override fun onTaskRemoved(rootIntent: Intent?) {
        Logger.e("⚠️ onTaskRemoved — scheduling restart")

        val restartIntent = Intent(applicationContext, this::class.java)
        val pendingIntent = PendingIntent.getService(
            applicationContext,
            1,
            restartIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val alarmService = getSystemService(ALARM_SERVICE) as AlarmManager
        alarmService.set(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + 1000,
            pendingIntent
        )

        stopSocketService()
        super.onTaskRemoved(rootIntent)
    }
}