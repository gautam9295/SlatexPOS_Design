package com.slatex.pos

import android.app.Application
import android.media.Ringtone
import android.media.RingtoneManager
import com.google.firebase.FirebaseApp
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local_notification.MyNotificationChannel
import com.slatex.pos.data.local_notification.MyNotificationManager
import com.slatex.pos.data.managers.usb.UsbScaleManager
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApp : Application() {

    @Inject
    lateinit var myNotificationManager: MyNotificationManager

    @Inject
    lateinit var myPrefs: MyPrefs

    @Inject
    lateinit var usbScaleManager: UsbScaleManager

    companion object {
        lateinit var appContext: MyApp
            private set
        suspend fun showAppToast(msg: String, snackBarType: SnackbarType = SnackbarType.ERROR) {
            AppSnackBarController.show(msg, snackBarType)
        }

        private val notificationSoundUri =
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        lateinit var notificationSound: Ringtone
    }

    override fun onCreate() {
        super.onCreate()
        appContext = this
        notificationSound = RingtoneManager.getRingtone(appContext, notificationSoundUri)
        FirebaseApp.initializeApp(this)
        myNotificationManager.createChannel(MyNotificationChannel.OrderNotification)


        usbScaleManager.initialize()
        usbScaleManager.startUsbScan()
    }
}
