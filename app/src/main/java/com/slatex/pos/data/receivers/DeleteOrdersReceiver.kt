package com.slatex.pos.data.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.services.DeleteOrdersService

class DeleteOrdersReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Logger.d("DeleteOrdersReceiver ==> Alarm triggered, starting DeleteOrdersService")
//        context.startService(Intent(context, DeleteOrdersService::class.java))
        val serviceIntent = Intent(context, DeleteOrdersService::class.java)
        context.startForegroundService(serviceIntent)
    }
}