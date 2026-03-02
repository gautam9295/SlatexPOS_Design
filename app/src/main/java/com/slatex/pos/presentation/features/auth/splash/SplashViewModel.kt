package com.slatex.pos.presentation.features.auth.splash

import androidx.lifecycle.ViewModel
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Util
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.usb.USBHelper
import com.slatex.pos.data.services.common.ServiceManager
import com.slatex.pos.data.tcp_udp.TcpManagerImpl
import com.slatex.pos.data.tcp_udp.UdpManagerImpl
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val myPrefs: MyPrefs
) : ViewModel() {

    fun handleNavigationFromSplash(): Screen {
        val token = myPrefs[MyPrefs.USER_TOKEN, ""]
        val empName = myPrefs[MyPrefs.C_EMPLOYEE_NAME, ""]
        val branchId = myPrefs[MyPrefs.BRANCH_ID, 0]
        return if (token.isNotEmpty()) {
            initCommunication(branchId)
            when {
                empName.isNotEmpty() -> Screen.Dashboard
                else -> Screen.Pin
            }
        } else {
            Screen.Login
        }
    }

    private fun initCommunication(branchId: Int) {
        USBHelper.initAllUsbDevices()
        val terminalId = myPrefs[MyPrefs.TERMINAL_ID,0]
        val joinedId = Util.generateTerminalNumber(branchId,terminalId)
        val envCode = FlavorManager.getValueToAddForPort()
        TcpManagerImpl.PORT = 50000 + joinedId + envCode
        UdpManagerImpl.PORT = 40000 + joinedId + envCode
        ServiceManager.startAll(MyApp.appContext)
    }
}