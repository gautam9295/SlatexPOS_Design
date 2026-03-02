package com.slatex.pos.domain.data.nsd

import java.net.InetAddress

data class ClientSocketData(
    val hostAddress: String,
    val clientAddress: InetAddress,

    val id: Int
)
