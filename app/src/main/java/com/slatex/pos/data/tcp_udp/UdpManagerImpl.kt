package com.slatex.pos.data.tcp_udp

import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.flavor.FlavorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import java.io.IOException
import java.net.BindException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UdpManagerImpl @Inject constructor(
    private val mutex: Mutex,
    private val myPrefs: MyPrefs,
) : UdpManager {

    private val _state = MutableStateFlow(UdpState())
    override val stateFlow: StateFlow<UdpState> = _state

    private var socket: DatagramSocket? = null
    private var job: Job? = null

    private var myTimestamp = 0L
    private var electionId = 0
    private var lastHeartbeatTs = System.currentTimeMillis()
    private var lastElectionTs = 0L
    private val heartbeatTimeout = 5000L
    private val minElectionGap = 5000L

    private val electionCandidates = mutableListOf<Pair<String, Long>>()
    private var electionWindowJob: Job? = null
    private var isStarted = false

    companion object {
        //            const val PORT = 40402
        val branchId = MyPrefs()[MyPrefs.BRANCH_ID, 0]
        var PORT = 40000 + branchId + FlavorManager.getValueToAddForPort()
    }

    override suspend fun start() {
        if (isStarted) return
        stop() // ✅ call before acquiring mutex
        mutex.withLock {
            Logger.d("Starting UDP manager")
            try {
                Logger.i("Udp Port :: $PORT")
                socket = DatagramSocket(PORT).apply {
                    reuseAddress = true
                    broadcast = true
                    soTimeout = 1000
                }
                job = CoroutineScope(Dispatchers.IO).launch {
                    launch { listenerLoop() }
                    delay(5000)
                    launch { broadcasterLoop() }
                }
                isStarted = true
            } catch (e: BindException) {
                Logger.e("UDP bind failed: ${e.message}")
                isStarted = true
            }
        }
    }


    override suspend fun stop() = mutex.withLock {
        try {
            Logger.d("Stopping start UDP manager")
            socket?.close()
            job?.cancel()
            job = null
            socket = null
            electionWindowJob?.cancel()
            electionCandidates.clear()
            _state.value = UdpState(Role.CLIENT, null)
            isStarted = false
            Logger.d("Stopping end UDP manager")
        } catch (e: Exception) {
            Logger.e(tag = "Error during stop()", msg = e.toString())
        }
    }

    private suspend fun broadcasterLoop() {
        while (isActive) {
            val message: String? = when (_state.value.role) {
                Role.HOST -> buildHeartbeatMessage()
                Role.CLIENT -> {
                    val now = System.currentTimeMillis()
                    if (now - lastHeartbeatTs > heartbeatTimeout && now - lastElectionTs > minElectionGap) {
//                        Logger.w("Heartbeat timeout as CLIENT — initiating election")
                        electionId++
                        myTimestamp = now
                        lastElectionTs = now
                        startElectionWindow()
                        buildElectionMessage()
                    } else null
                }
            }

            if (message != null) {
//                Logger.d("Broadcasting message: $message")
                try {
                    if (Util.isOnline(MyApp.appContext)) {
                        DatagramSocket().use { sock ->
                            sock.broadcast = true
                            sock.send(
                                DatagramPacket(
                                    message.toByteArray(),
                                    message.length,
                                    InetAddress.getByName("255.255.255.255"),
                                    PORT
                                )
                            )
                        }
                    }
                } catch (e: IOException) {
                    Logger.e(tag = "Failed to send UDP packet", msg = e.toString())
                }
            }

            delay(2000)
        }
    }

    private suspend fun listenerLoop() {
        val buf = ByteArray(512)
        val pkt = DatagramPacket(buf, buf.size)
        while (isActive) {
            try {
                val currentSocket = socket
                if (currentSocket == null || currentSocket.isClosed) {
                    Logger.d("Socket is null or closed, exiting listener loop")
                    break
                }
                socket?.receive(pkt)
                val s = String(pkt.data, 0, pkt.length)
                val ip = pkt.address.hostAddress
//                Logger.d("Received message: $s from $ip")
                processMessage(s, ip)
            } catch (_: SocketTimeoutException) {
//                Logger.d("Socket timeout waiting for UDP packet")
            } catch (e: SocketException) {
                Logger.w("Socket exception: ${e.message}. Exiting loop.")
                break // Exit on socket errors like EBADF
            } catch (e: Exception) {
                Logger.e(tag = "Error in listener loop", msg = e.toString())
            }
        }
    }

    private fun buildElectionMessage(): String = JSONObject().apply {
        put("type", "election")
        put("ts", myTimestamp)
        put("id", electionId)
        Logger.d("Built election message with ts=$myTimestamp id=$electionId")
    }.toString()

    private fun buildHeartbeatMessage(): String = JSONObject().apply {
        val now = System.currentTimeMillis()
        put("type", "heartbeat")
        put("ts", now)
//        Logger.d("Built heartbeat message with ts=$now")
    }.toString()

    private fun processMessage(json: String, ip: String) {
        if (ip == getLocalIp()) {
//            Logger.d("Ignoring message from self: $ip")
            return
        }

//        Logger.d("Processing message from $ip: $json")
        val obj = JSONObject(json)
        val type = obj.optString("type", "election")

        when (type) {
            "heartbeat" -> {
                lastHeartbeatTs = System.currentTimeMillis()
                if (_state.value.role != Role.CLIENT || _state.value.connectedIp != ip) {
//                    Logger.i("Received heartbeat from $ip, acting as CLIENT")
                    _state.value = UdpState(Role.CLIENT, ip)
                }
            }

            "election" -> {
                val theirTs = obj.getLong("ts")
//                Logger.d("Received election ts=$theirTs from $ip, my ts=$myTimestamp")
                electionCandidates.add(ip to theirTs)
            }
        }
    }

    private fun startElectionWindow() {
        electionCandidates.clear()
        electionWindowJob?.cancel()
        electionWindowJob = CoroutineScope(Dispatchers.IO).launch {
            delay(2000)
            val all = electionCandidates + (getLocalIp() to myTimestamp)
            val winner =
                all.maxWith(compareBy<Pair<String, Long>> { it.second }.thenBy { it.first })
            if (winner.first == getLocalIp()) {
                Logger.i("I am elected HOST")
                _state.value = UdpState(Role.HOST, null)
                lastHeartbeatTs = System.currentTimeMillis()
                val message = buildHeartbeatMessage()
                try {
                    DatagramSocket().use { sock ->
                        sock.broadcast = true
                        sock.send(
                            DatagramPacket(
                                message.toByteArray(),
                                message.length,
                                InetAddress.getByName("255.255.255.255"),
                                PORT
                            )
                        )
                    }
                } catch (e: IOException) {
                    Logger.e(
                        tag = "Failed to send initial heartbeat after election",
                        msg = e.toString()
                    )
                }
            } else {
                Logger.i("Elected ${winner.first} as HOST, switching to CLIENT")
                _state.value = UdpState(Role.CLIENT, winner.first)
            }
            electionCandidates.clear()
        }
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
}
