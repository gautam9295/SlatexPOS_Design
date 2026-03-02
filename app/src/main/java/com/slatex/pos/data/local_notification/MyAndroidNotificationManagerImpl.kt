package com.slatex.pos.data.local_notification

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import androidx.annotation.RequiresApi
import com.slatex.pos.flavor.FlavorManager


class MyAndroidNotificationManagerImpl(
    private val context: Application
) : MyNotificationManager {

    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun notify(myNotification: MyNotification, title: String ,message:String) {

        val resultIntent = Intent(context, Class.forName("com.slatex.pos.MainActivity"))
        val resultPendingIntent = PendingIntent.getActivity(
            context,
            0,
            resultIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = when (myNotification) {
            is MyNotification.OrderNotification -> {
                Notification.Builder(context, myNotification.channel.id)
                    .setTicker("Driver")
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(resultPendingIntent)
                    .setOngoing(false)
                    .setAutoCancel(true)
                    .setSmallIcon(Icon.createWithResource(context, FlavorManager.getNotificationIcon()))
                    .build()
            }
        }

        notificationManager.notify(myNotification.notificationId, notification)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun createChannel(channel: MyNotificationChannel) {
        val notificationChannel = NotificationChannel(channel.id, channel.channelName, NotificationManager.IMPORTANCE_DEFAULT)
        notificationManager.createNotificationChannel(notificationChannel)
    }
}