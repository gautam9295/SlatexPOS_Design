package com.slatex.pos.data.tcp_udp

sealed class TcpState {
    object Idle : TcpState()
    object NeedReset : TcpState()
    data class Error(val reason: String) : TcpState()
}


