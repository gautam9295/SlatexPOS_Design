package com.slatex.pos.data.local_notification

interface MyNotificationManager {
    fun notify(myNotification: MyNotification, title: String ,message:String)
    fun createChannel(channel: MyNotificationChannel)
}

sealed class MyNotification(val notificationId: Int, val channel: MyNotificationChannel) {
    data object OrderNotification : MyNotification(2, MyNotificationChannel.OrderNotification)
}

enum class MyNotificationChannel(val id: String, val channelName: String) {
    OrderNotification("order_notification", "Order Notification")
}