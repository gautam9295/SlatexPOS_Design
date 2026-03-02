package com.slatex.pos

import android.content.Context
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.socket.NetworkStateReceiver
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import com.slatex.pos.navigation.NavigationRoot
import com.slatex.pos.navigation.Screen
import com.slatex.pos.theme.DeviceConfiguration
import com.slatex.pos.theme.LocalScaleFactor
import com.slatex.pos.theme.SlatexPosTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity(), NetworkStateReceiver.NetworkStateReceiverListener {


    private lateinit var networkStateReceiver: NetworkStateReceiver

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startNetworkBroadcastReceiver(this)
        enableImmersiveMode()
        setContent {

            val windowSizeClass = calculateWindowSizeClass(activity = this)

            val scale = remember(windowSizeClass) {
                when (DeviceConfiguration.fromWindowSizeClass(windowSizeClass)) {
                    DeviceConfiguration.MOBILE_PORTRAIT -> 0.65f
                    DeviceConfiguration.MOBILE_LANDSCAPE -> 0.6f
                    DeviceConfiguration.TABLET_PORTRAIT -> 1.0f
                    DeviceConfiguration.TABLET_LANDSCAPE -> 1.0f
                    DeviceConfiguration.DESKTOP -> 1.0f
                    else -> 1.0f
                }
            }

            Logger.i("MainActivity scale: $scale")
            CompositionLocalProvider(LocalScaleFactor provides scale) {
                SlatexPosTheme(darkTheme = false) {
                    AppRoot(
                        printerDialogState = printerDialogState.value,
                        onPrinterSelected = { printer, address, modelName ->

                            if (printer.printerType == 3 &&
                                modelName.contains(
                                    printer.modelName.toString(),
                                    ignoreCase = true
                                )
                            ) {
                                printerSelectRepo.updateUSBNativeFlag(
                                    address,
                                    printer.printerId ?: 0
                                )
                            }

                            printerDialogState.value = null // dismiss
                        },
                        onDismissPrinterDialog = {
                            printerDialogState.value = null
                        }
                    )
                }
            }
        }
    }
    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controller = WindowCompat.getInsetsController(window, window.decorView)

        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableImmersiveMode()
        }
    }

    override fun onPause() {
        unregisterNetworkBroadcastReceiver(this)
        super.onPause()
    }

    override fun onResume() {
        registerNetworkBroadcastReceiver(this)
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.i("MainActivity Going To Destroy...")
    }

    override fun networkAvailable() {
        EventBusCustom.post(
            tag = EventType.WIFI_CONNECTION_EVENT,
            event = CommonBoolEventModel(true)
        )
        Logger.i("MainActivity ==> Internet Connection Available")
    }

    override fun networkUnavailable() {
        EventBusCustom.post(
            tag = EventType.WIFI_CONNECTION_EVENT,
            event = CommonBoolEventModel(false)
        )
        Logger.i("MainActivity ==> No Internet Connection")
    }

    private fun startNetworkBroadcastReceiver(context: Context) {
        networkStateReceiver = NetworkStateReceiver().apply {
            addListener(this@MainActivity)
        }
        registerNetworkBroadcastReceiver(context)
    }

    private fun registerNetworkBroadcastReceiver(currentContext: Context) {
        currentContext.registerReceiver(
            networkStateReceiver,
            IntentFilter(android.net.ConnectivityManager.CONNECTIVITY_ACTION)
        )
    }

    private fun unregisterNetworkBroadcastReceiver(currentContext: Context) {
        currentContext.unregisterReceiver(networkStateReceiver)
    }
}
