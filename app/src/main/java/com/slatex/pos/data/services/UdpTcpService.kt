package com.slatex.pos.data.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.slatex.pos.MyApp
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.tcp_udp.Role
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.data.tcp_udp.TcpState
import com.slatex.pos.data.tcp_udp.UdpManager
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import java.net.InetAddress
import javax.inject.Inject


@AndroidEntryPoint
class UdpTcpService : Service(), CoroutineScope {

    @Inject
    lateinit var myPrefs: MyPrefs
    @Inject
    lateinit var notificationHelper: NotificationHelper
    @Inject
    lateinit var udpManager: UdpManager
    @Inject
    lateinit var tcpManager: TcpManager
    @Inject
    lateinit var orderActionSyncHistoryDao: OrderActionSyncHistoryDao

    // Proper structured scope for Service
    private val serviceJob = SupervisorJob()
    override val coroutineContext = Dispatchers.IO + serviceJob

    private var tcpServerJob: Job? = null
    private var tcpClientJob: Job? = null

    override fun onCreate() {
        super.onCreate()

        val notification = notificationHelper.createNotification(
            this,
            "POS Service Running...",
            "Managing background tasks"
        )
        startForeground(1, notification)

        startReadingTestMessage()
        subscribers()

        // Start server in background
        launch {
            startTcpServer()
        }

        launch {
            tcpManager.needToResetClient
                .filterIsInstance<TcpState.NeedReset>()
                .collectLatest {
                    Logger.i("♻️ TCP reset requested")
                    stopTcp()
                    delay(1500)
                    startTcpServer()
                }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTcp()
        serviceJob.cancel() // Cancel all coroutines
//        udpManager.stop()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---------------------------------------------
    // TCP Management
    // ---------------------------------------------

    private fun stopTcp() {
        tcpServerJob?.cancel()
        tcpClientJob?.cancel()
        tcpServerJob = null
        tcpClientJob = null
        tcpManager.stopServer()
        tcpManager.stopClient()
    }

    private fun startTcpServer() {
        tcpServerJob?.cancel()
        tcpServerJob = launch {
            val started = tcpManager.startServer()
            if (!started) {
                delay(1000)
                startTcpServer() // retry
            } else {
                sendLatestEventTimeStamp()
            }
        }
    }

    private fun startTcpClient(ip: String) {
        tcpClientJob?.cancel()
        tcpClientJob = launch {
            repeat(10) { attempt ->
                val address = getInetAddressFromString(ip) ?: return@launch
                val client = tcpManager.startClient(address)

                if (client != null) {
                    Logger.i("Tcp Client Connected on attempt $attempt")
                    sendLatestEventTimeStamp()
                    return@launch
                } else {
                    delay((attempt + 1) * 2000L)
                }
            }
            Logger.e("Failed to connect as TCP client after retries")
        }
    }

    // ---------------------------------------------
    // Data Sync
    // ---------------------------------------------

    private fun sendLatestEventTimeStamp() {
        launch {
            val loginLastTimeStamp = myPrefs[MyPrefs.LAST_EVENT_TIMESTAMP, 0L]
            val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]

            val latestDbTimestamp =
                orderActionSyncHistoryDao.getLatestEventTimeStamp(terminalId)

            delay(2000)

            tcpManager.sendAskDataEvent(
                latestDbTimestamp?.takeIf { it > loginLastTimeStamp }
                    ?: loginLastTimeStamp
            )
        }
    }

    // ---------------------------------------------
    // Message Listener
    // ---------------------------------------------

    private fun startReadingTestMessage() {
        tcpManager.messages.observeForever { event ->
            event.getContentIfNotHandled()?.let { message ->
                if (message.isNotEmpty()) {
                    // Switch to Main thread only for UI
                    launch {
                        MyApp.showAppToast(message, SnackbarType.INFO)
                    }
                }
            }
        }
    }

    // ---------------------------------------------
    // EventBus Subscriber
    // ---------------------------------------------

    private fun subscribers() {
        EventBusCustom.subscribe<CommonBoolEventModel>(
            tag = EventType.WIFI_CONNECTION_EVENT,
            scope = this
        ) { event ->
            if (event.isTrue) {
                launch {
                    udpManager.stateFlow
                        .filter { it.connectedIp != null || it.role == Role.HOST }
                        .distinctUntilChanged()
                        .collect { udpState ->
                            Logger.i("🔁 New Role: ${udpState.role}")
                            stopTcp()
                            delay(1500)
                            startTcpServer()
                        }
                }
            }
        }
    }

    private fun getInetAddressFromString(ip: String): InetAddress? {
        return try {
            InetAddress.getByName(ip)
        } catch (e: Exception) {
            null
        }
    }
}

