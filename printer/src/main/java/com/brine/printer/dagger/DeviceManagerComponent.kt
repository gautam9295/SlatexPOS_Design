package com.brine.printer.dagger

import com.brine.printer.multiprinter.DeviceManagerImpl
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [DeviceManagerModule::class])
interface DeviceManagerComponent {
    fun inject(deviceManagerImpl: DeviceManagerImpl)
}
