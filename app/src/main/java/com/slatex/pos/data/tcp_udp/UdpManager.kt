package com.slatex.pos.data.tcp_udp

import kotlinx.coroutines.flow.StateFlow

interface UdpManager {
    val stateFlow: StateFlow<UdpState>
    suspend fun start()
    suspend fun stop()
}

enum class Role { HOST, CLIENT }
