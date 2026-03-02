package com.slatex.pos.data.tcp_udp



data class UdpState(
    val role: Role = Role.CLIENT,
    val connectedIp: String? = null
)

