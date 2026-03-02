package com.slatex.pos.data.tcp_udp

import androidx.lifecycle.LiveData
import com.slatex.pos.domain.data.nsd.AskingForDataRequestModel
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.util.Event
import kotlinx.coroutines.flow.StateFlow
import java.net.InetAddress
import java.net.Socket

interface TcpManager {
    fun startServer(): Boolean

    fun stopServer()

    fun startClient(address: InetAddress): Socket?

    fun stopClient()

    fun sendMessage(msg: String)

    fun getClients(): List<Socket>

    suspend fun getHostAddress(): InetAddress?

    fun isHostReachable(host: InetAddress): Boolean

    var isServer : Boolean?

    val messages: LiveData<Event<String>>

    val status: LiveData<String>

    val needToResetClient : StateFlow<TcpState>

    suspend fun sendAskDataEvent(timeStamp: Long) : Boolean

    suspend fun sendEvent(
        messageData: String,
        messageType: MessageType,
        askingForDataRequestModel: AskingForDataRequestModel? = null,
        doNotSendEventTo: String? = null
    ): Boolean


}
