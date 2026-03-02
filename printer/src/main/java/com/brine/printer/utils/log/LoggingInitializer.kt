package com.brine.printer.utils.log

import timber.log.Timber

// In your module
object LoggingInitializer {
    fun init(isDebug :Boolean) {
        if (isDebug) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
