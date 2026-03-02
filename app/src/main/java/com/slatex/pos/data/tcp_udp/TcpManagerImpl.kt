package com.slatex.pos.data.tcp_udp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.domain.data.nsd.AskingForDataRequestModel
import com.slatex.pos.domain.data.nsd.BaseMessageModel
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.customer_facing.PaxPaymentResponseModel
import com.slatex.pos.domain.dto.response.local_sync.OrderActionSyncModel
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.PaxPaymentResponseEvent
import com.slatex.pos.domain.util.Event
import com.slatex.pos.flavor.FlavorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TcpManagerImpl @Inject constructor(
    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
    private val allOrderDataDao: AllOrderDataDao,
    private val myPrefs: MyPrefs,
) : TcpManager {
    companion object {
        val branchId = Util.generateTerminalNumber(MyPrefs()[MyPrefs.BRANCH_ID, 0],MyPrefs()[MyPrefs.TERMINAL_ID, 0])
        var PORT = 50000 + branchId + FlavorManager.getValueToAddForPort()
    }

    private val tag = "TcpManagerImpl"
    override var isServer: Boolean? = null
    private var connectedSocket: Socket? = null

    private var serverSocket: ServerSocket? = null
    private val clientSockets = ConcurrentHashMap<Socket, ClientHandler>()
    private var isServerRunning = false
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var currentHostAddress: InetAddress? = null
    private val socketLock = Any()

    private val _messages = MutableLiveData<Event<String>>()
    override val messages: LiveData<Event<String>> = _messages

    private val _needToResetClient = MutableStateFlow<TcpState>(TcpState.Idle)
    override val needToResetClient: StateFlow<TcpState> = _needToResetClient

    private val _status = MutableLiveData("Initializing...")
    override val status: LiveData<String> = _status
    private val eventProcessingMutex = Mutex()

    private class ClientHandler(
        val socket: Socket,
        val writer: BufferedWriter,
        var readJob: Job? = null,
        var isHost: Boolean = false
    )

    init {
        coroutineScope.launch {
            while (isActive) {
                delay(10000)
                if (isServer == true && clientSockets.isEmpty()) {
//                    Logger.w("Server has no clients — still alive?")
                }
                if (isServer == false && (connectedSocket?.isClosed != false || connectedSocket?.isConnected == false)) {
//                    Logger.w("Client socket likely dead — reconnect?")
                    _needToResetClient.emit(TcpState.NeedReset)
                }
            }
        }
    }


    override fun startServer(): Boolean {
        synchronized(socketLock) {
            if (isServerRunning) return false

            isServerRunning = true
            coroutineScope.launch {
                try {
                    Logger.i("Tcp Port :: $PORT")
                    serverSocket = ServerSocket().apply {
                        reuseAddress = true
                        bind(InetSocketAddress(PORT))
                    }

                    Logger.d("TcpManagerImpl :: Server started")

                    while (isServerRunning) {
                        try {
                            val clientSocket = serverSocket?.accept() ?: continue
                            clientSocket.apply {
                                keepAlive = true
                                tcpNoDelay = true
                                soTimeout = 5000
                            }

                            val writer =
                                BufferedWriter(OutputStreamWriter(clientSocket.getOutputStream()))
                            val clientHandler = ClientHandler(clientSocket, writer)

                            synchronized(socketLock) {
                                clientSockets[clientSocket] = clientHandler
                                currentHostAddress = InetAddress.getLocalHost()
                            }

//                            Logger.d("TcpManagerImpl :: Client connected: ${clientSocket.inetAddress}")
                            clientHandler.readJob = handleClient(clientHandler, ::handleMessage)

                        } catch (_: SocketTimeoutException) {
                        } catch (e: IOException) {
                            if (isServerRunning) Logger.e("TcpManagerImpl :: Accept error: ${e.message}")
                        }
                    }
                } catch (e: IOException) {
//                    Logger.e("TcpManagerImpl :: Server error: ${e.message}")
                    stopServer()
                } finally {
                    Logger.d("TcpManagerImpl :: Server stopped")
                }
            }
            isServer = true
            return true
        }
    }

    private fun handleClient(
        clientHandler: ClientHandler,
        onMessageReceived: (String, InetAddress) -> Unit
    ): Job = coroutineScope.launch {
        try {
            val reader = BufferedReader(InputStreamReader(clientHandler.socket.getInputStream()))
            var line: String?

            while (isActive && !clientHandler.socket.isClosed) {
                try {
                    line = reader.readLine() ?: break
                    val model: BaseMessageModel =
                        Gson().fromJson(line, object : TypeToken<BaseMessageModel>() {}.type)
//                    Logger.i("Host Get message ::: ${clientHandler.socket.inetAddress}____$line")
                    onMessageReceived(line, clientHandler.socket.inetAddress)

                    if (isServer == true && shouldBroadcast(model.type) /*model.type == MessageType.MESSAGE.type*/) {
                        broadcast(model, clientHandler.socket)
                    }
                } catch (e: SocketTimeoutException) {
//                    Logger.e("TcpManagerImpl :: Read error: ${e.message}")
                } catch (e: IOException) {
//                    Logger.e("TcpManagerImpl :: Read error: ${e.message}")
                    break
                } catch (e: JsonSyntaxException) {
//                    Logger.e("TcpManagerImpl :: Malformed JSON: $e")
                }
            }
        } catch (e: Exception) {
//            Logger.e("TcpManagerImpl :: Client handling error: ${e.message}")
        } finally {
            removeClient(clientHandler.socket)
        }
    }

    override fun startClient(
        address: InetAddress
    ): Socket? = runBlocking {
        delay(500)
        try {
            val socket = withContext(Dispatchers.IO) {
                Socket().apply {
                    connect(InetSocketAddress(address, PORT), 5000)
                    reuseAddress = true
                    keepAlive = true
                    tcpNoDelay = true
                    soTimeout = 5000
                }
            }

            val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream()))

            synchronized(socketLock) {
                val clientHandler = ClientHandler(socket, writer)
                clientSockets[socket] = clientHandler
                currentHostAddress = address

                clientHandler.readJob = coroutineScope.launch(Dispatchers.IO) {
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                    var line: String?
                    try {
                        while (isActive && !socket.isClosed) {
                            try {
                                line = reader.readLine() ?: break
//                                Logger.i("Host Get message ::: ${clientHandler.socket.inetAddress}____$line")
                                handleMessage(line, socket.inetAddress)
                            } catch (_: SocketTimeoutException) {
                            } catch (e: IOException) {
//                                Logger.e("TcpManagerImpl :: Server read error: ${e.message}")
                                break
                            }
                        }
                    } finally {
                        removeClient(socket)
                    }
                }
            }
            isServer = false
            connectedSocket = socket
            socket
        } catch (e: IOException) {
//            Logger.e("TcpManagerImpl :: Client connection error: ${e.message}")
            null
        }
    }

    private fun broadcast(baseMessageModel: BaseMessageModel, sender: Socket) {
        coroutineScope.launch {
            val message = Gson().toJson(baseMessageModel)
            synchronized(socketLock) {
                clientSockets.forEach { (socket, handler) ->
                    if (socket != sender && !socket.isClosed) {
                        try {
                            handler.writer.write(message)
                            handler.writer.newLine()
                            handler.writer.flush()
                        } catch (e: IOException) {
                            Logger.e("TcpManagerImpl :: Broadcast error: ${e.message}")
                            removeClient(socket)
                        }
                    }
                }
            }
        }
    }

    suspend fun send(
        message: String,
        socket: Socket? = null,
        doNotSendEventTo: String? = null
    ): Boolean =
        withContext(Dispatchers.IO) {
            synchronized(socketLock) {
                if (socket != null) {
                    val handler = clientSockets[socket]
                    if (handler != null && !socket.isClosed) {
                        try {
                            handler.writer.write("$message\n")
                            handler.writer.flush()
                            return@withContext true
                        } catch (e: IOException) {
                            removeClient(socket)
                        }
                    }
                    return@withContext false
                }

                var successCount = 0
                clientSockets.forEach { (sock, handler) ->
                    if (!sock.isClosed && sock.inetAddress.hostAddress != doNotSendEventTo) {
                        try {
                            handler.writer.write("$message\n")
                            handler.writer.flush()
                            successCount++
                        } catch (e: IOException) {
                            Logger.e("TcpManagerImpl :: Send error: ${e.message}")
                            removeClient(sock)
                        }
                    }
                }

                return@withContext successCount > 0
            }
        }

    override fun stopServer() {
        synchronized(socketLock) {
            clientSockets.keys.toList().forEach(::removeClient)
            clientSockets.clear()
            isServerRunning = false
            try {
                serverSocket?.close()
                serverSocket = null
            } catch (e: IOException) {
                Logger.e("TcpManagerImpl :: Server close error: ${e.message}")
            }
            isServer = null
            connectedSocket = null
            Logger.i("TcpManagerImpl :: Server Stop")
        }
    }

    override fun stopClient() {
        synchronized(socketLock) {
            clientSockets.keys.toList().forEach(::removeClient)
            clientSockets.clear()
            isServer = null
            connectedSocket = null
            Logger.i("TcpManagerImpl :: Client Stop")
        }
    }

    private fun removeClient(socket: Socket) {
        synchronized(socketLock) {
            val handler = clientSockets.remove(socket)
            handler?.readJob?.cancel()
            try {
                socket.close()
                handler?.writer?.close()
            } catch (e: IOException) {
                Logger.e("TcpManagerImpl :: Close error: ${e.message}")
            }
        }
    }

    override fun getClients(): List<Socket> {
        synchronized(socketLock) {
            return clientSockets.keys.filter { !it.isClosed }
        }
    }

    override suspend fun getHostAddress(): InetAddress? = withContext(Dispatchers.IO) {
        synchronized(socketLock) {
            if (serverSocket != null && !serverSocket!!.isClosed)
                return@withContext InetAddress.getLocalHost()
            return@withContext currentHostAddress
        }
    }

    override fun isHostReachable(host: InetAddress): Boolean {
        return try {
            Socket().use { it.connect(InetSocketAddress(host, PORT), 1000); true }
        } catch (_: IOException) {
            false
        }
    }

    private fun handleMessage(message: String, sender: InetAddress) {
        try {
            Gson().fromJson(message, BaseMessageModel::class.java).let { baseMessage ->
                when (baseMessage.type) {
                    MessageType.MESSAGE.type -> {
                        Logger.i("Received Data MESSAGE :: $sender: ${baseMessage.data}")
                        appendMessage("$sender: ${baseMessage.data}")
                    }

                    MessageType.NEW_INVOICE_ID.type -> {
                        Logger.i("Received Data NEW_INVOICE_ID :: ${baseMessage.data}")
                        val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
                        val model =
                            Gson().fromJson(baseMessage.data, OrderActionSyncModel::class.java)
                        if (baseMessage.data.isNotEmpty() && model.terminalId != terminalId) {
                            allOrderDataDao.updateInvoiceNumber(model.orderValue, model.sessionId)
                        } else {

                        }
                    }

                    MessageType.LOCAL_EVENT.type -> coroutineScope.launch {
                        Logger.i("Received Data LOCAL_EVENT :: ${baseMessage.data}")
                        val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
                        val model =
                            Gson().fromJson(baseMessage.data, OrderActionSyncModel::class.java)
                        if (baseMessage.data.isNotEmpty() && model.terminalId != terminalId) {
                            try {
                                val model = Gson().fromJson(
                                    baseMessage.data,
                                    OrderActionSyncModel::class.java
                                )

                                orderActionSyncHistoryDao.insertOrderAction(model) // Host processes/saves it locally
                                Logger.d(tag, "HOST: LOCAL_EVENT from $sender processed and saved.")

                                // ***** NEW: Relay/Broadcast this event to other clients *****
                                if (isServer == true) { // Ensure this code runs on the host
                                    Logger.i("$tag :: HOST: Relaying LOCAL_EVENT (originally from $sender) to other clients. Data: ${baseMessage.data}")

                                    // Use the host's sendEvent method to broadcast.
                                    // This ensures consistent message formatting and uses the host's broadcast capability.
                                    val success = sendEvent(
                                        messageData = baseMessage.data, // The original data from the client event
                                        messageType = MessageType.LOCAL_EVENT,// The original type
                                        doNotSendEventTo = sender.hostAddress
                                    )
                                    if (success) {
                                        Logger.i("$tag :: HOST: Successfully relayed LOCAL_EVENT to other clients.")
                                    } else {
                                        Logger.e("$tag :: HOST: Failed to relay LOCAL_EVENT to other clients.")
                                    }
                                }
                            } catch (e: Exception) {
                                Logger.e("$tag :: HOST: Error processing or relaying LOCAL_EVENT from $sender: ${e.message}")
                            }
                        }
                    }

                    MessageType.ASK_FOR_EVENTS.type -> coroutineScope.launch {
                        if (baseMessage.askingForDataRequestModel != null /*&& isServer == true*/) {
                            Logger.i("Received Data ASK_FOR_EVENTS:: ${baseMessage.askingForDataRequestModel}")
                            val eventsToSend =
                                orderActionSyncHistoryDao.getLatestEventsBySessionAfter(baseMessage.askingForDataRequestModel.timeStamp)
                            val data = Gson().toJson(eventsToSend)
                            sendEvent(
                                data,
                                MessageType.RECEIVE_EXISTING_EVENTS,
                                baseMessage.askingForDataRequestModel
                            )
                        }
                    }

                    MessageType.RECEIVE_EXISTING_EVENTS.type -> coroutineScope.launch {
                        eventProcessingMutex.withLock {
                            if (baseMessage.data.isNotEmpty() && baseMessage.askingForDataRequestModel?.askingEventsDeviceIp == getLocalIp()) {
                                Logger.i("Received Data RECEIVE_EXISTING_EVENTS:: ${baseMessage.data}")
                                val gson = Gson()
                                val type = object : TypeToken<List<OrderActionSyncModel>>() {}.type
                                val models: List<OrderActionSyncModel> =
                                    gson.fromJson(baseMessage.data, type)

                                models.forEach {
                                    it.isSync = "0"
                                    it.isAsked = 1
                                }

                                if (models.isNotEmpty()) {
                                    orderActionSyncHistoryDao.insertOrderMultipleActions(models)
                                }
                            }
                        }
                    }

                    MessageType.PAX_PAYMENT_RESPONSE.type -> coroutineScope.launch {
                        Logger.i("Received Data PAX_PAYMENT_RESPONSE :: ${baseMessage.data}")
                        try {
                            val model = Gson().fromJson(
                                baseMessage.data,
                                PaxPaymentResponseModel::class.java
                            )
                            delay(2000)
                            EventBusCustom.post(
                                tag = EventType.PAX_PAYMENT_EVENT,
                                event = PaxPaymentResponseEvent(data = model)
                            )
                        } catch (e: Exception) {
                            Logger.e("PAX_PAYMENT_RESPONSE parsing error: ${e.message}")
                        }
                    }

                    /*MessageType.RECEIVE_EXISTING_EVENTS.type -> coroutineScope.launch {
                        if (baseMessage.data.isNotEmpty() && baseMessage.askingForDataRequestModel?.askingEventsDeviceIp == getLocalIp()) {
                            Logger.i("Received Data RECEIVE_EXISTING_EVENTS:: ${baseMessage.data}")
                            val gson = Gson()
                            val type = object : TypeToken<List<OrderActionSyncModel>>() {}.type
                            val models: List<OrderActionSyncModel> =
                                gson.fromJson(baseMessage.data, type)
                            models.forEach {
                                it.isSync = "0"
                                it.isAsked = 1
                            }
                            if (models.isNotEmpty()) {
                                orderActionSyncHistoryDao.insertOrderMultipleActions(models)
                            }
                        }
                    }*/

                    else -> {}
                }
            }
        } catch (e: Exception) {
            Logger.e("$tag :: Message parsing error: ${e.message}")
        }
    }

    private fun appendMessage(msg: String) {
        _messages.postValue(Event(msg))
    }

    private fun getLocalIp(): String = try {
        NetworkInterface.getNetworkInterfaces()
            .toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }?.hostAddress ?: "0.0.0.0"
    } catch (e: Exception) {
        Logger.e(tag = "Failed to get local IP", msg = e.toString())
        "0.0.0.0"
    }

    override suspend fun sendEvent(
        messageData: String,
        messageType: MessageType,
        askingForDataRequestModel: AskingForDataRequestModel?,
        doNotSendEventTo: String?
    ): Boolean {
        return withContext(Dispatchers.IO) {
//            return@withContext false
            val message = Gson().toJson(
                BaseMessageModel(
                    messageType.type,
                    messageData,
                    askingForDataRequestModel = askingForDataRequestModel
                )
            )
            if (isServer == true) {
                send(message, doNotSendEventTo = doNotSendEventTo).let { success ->
                    if (success) {
//                    appendMessage("Me(Host): $msg")
                        Logger.i("Send Event :: Me(Host):: $messageData")
                        return@withContext true
                    } else {
                        Logger.e("Send Event Failed :: Me(Host):: $messageData")
                        return@withContext false
                    }
                }
            } else if (isServer == false && connectedSocket != null) {
                send(message, connectedSocket!!).let { success ->
                    if (success) {
//                    appendMessage("Me(Client): $msg")
                        Logger.i("Send Event :: Me(Client)::: $messageData")
                        return@withContext true
                    } else {
                        Logger.e("Send Event Failed :: Me(Client):: $messageData")
                        return@withContext false
                    }
                }
            } else {
                Logger.e("No connection. Re-attempting...")
                return@withContext false
            }
        }
    }

    override suspend fun sendAskDataEvent(timeStamp: Long): Boolean {
        val askingForDataRequestModel = AskingForDataRequestModel(
            timeStamp = timeStamp,
            askingEventsDeviceIp = getLocalIp()
        )
        return sendEvent(
            messageData = "",
            messageType = MessageType.ASK_FOR_EVENTS,
            askingForDataRequestModel = askingForDataRequestModel
        )
    }


    override fun sendMessage(msg: String) {
        coroutineScope.launch {
            val messageData =
                if (isServer == true) "Host: $msg" else if (isServer == false) "Client: $msg" else "-----"
            val message = Gson().toJson(BaseMessageModel(MessageType.MESSAGE.type, messageData))

            if (isServer == true) {
                send(message).let { success ->
                    if (success) appendMessage("Me(Host): $msg") else Logger.i("Send failed")
                }
            } else if (isServer == false && connectedSocket != null) {
                send(message, connectedSocket!!).let { success ->
                    if (success) appendMessage("Me(Client): $msg") else {
                        Logger.i("Send failed")
                    }
                }
            } else {
                Logger.i("No connection. Re-attempting...")
            }
        }
    }

    private fun shouldBroadcast(type: String): Boolean {
        return when (type) {
            MessageType.MESSAGE.type,
            MessageType.SEND_DATA_TO_CUSTOMER_FACING.type,
            MessageType.CHANGE_CUSTOMER_FACING_SCREEN.type -> true

            else -> false
        }
    }

}
