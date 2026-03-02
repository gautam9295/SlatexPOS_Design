package com.slatex.pos.data.services.common

import android.content.Context
import android.content.Intent
import com.slatex.pos.data.services.DataForegroundService
import com.slatex.pos.data.services.DeleteOrdersService
import com.slatex.pos.data.services.LocalSocketProcessingService
import com.slatex.pos.data.services.PrintingService
import com.slatex.pos.data.services.SocketService
import com.slatex.pos.data.services.UdpTcpService
import kotlin.jvm.java

object ServiceManager {

    // List of all services to start
    private val servicesToStart = listOf(
        DataForegroundService::class.java,
        LocalSocketProcessingService::class.java,
        PrintingService::class.java,
        UdpTcpService::class.java,
        DeleteOrdersService::class.java,
        SocketService::class.java,
//        UdpTcpService::class.java,
//        AnalyticsService::class.java,
//        SyncService::class.java
    )

    fun startAll(context: Context) {
        servicesToStart.forEach { serviceClass ->
            val intent = Intent(context, serviceClass)
            // Foreground service must use startForegroundService
            if (serviceClass == DataForegroundService::class.java) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    fun stopAll(context: Context) {
        servicesToStart.forEach { serviceClass ->
            val intent = Intent(context, serviceClass)
            context.stopService(intent)
        }
    }
}
