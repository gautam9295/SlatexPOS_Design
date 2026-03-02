package com.slatex.pos.flavor


import com.slatex.pos.BuildConfig
import com.slatex.pos.R


object FlavorManager {
    fun getSplashLogoResId(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.ic_launcher_slatex_foreground
            FlavorTypesEnum.LIVE.type -> R.drawable.ic_launcher_slatex_foreground
            else -> R.drawable.ic_launcher_slatex_foreground
        }
    }

    fun getLoginLogoResId(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.login_logo
            FlavorTypesEnum.LIVE.type -> R.drawable.login_logo
            else -> R.drawable.login_logo
        }
    }

    fun getSplashBackgroundColor(): Int {
        // Determine the appropriate background color based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.color.black
            FlavorTypesEnum.LIVE.type -> R.color.black
            else -> R.color.black
        }
    }

    fun getAppIcon(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.mipmap.ic_launcher
            FlavorTypesEnum.LIVE.type -> R.mipmap.ic_launcher
            else -> R.drawable.ic_launcher_background
        }
    }

    fun getNotificationIcon(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.mipmap.ic_launcher_slatex
            FlavorTypesEnum.LIVE.type -> R.mipmap.ic_launcher_slatex
            else -> R.mipmap.ic_launcher_slatex
        }
    }

    fun getChangePinTimeCardImage(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.login_logo
            FlavorTypesEnum.LIVE.type -> R.drawable.login_logo
            else -> R.drawable.login_logo
        }
    }

    fun getValueToAddForPort() : Int {
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.LIVE.type -> 0
            else -> 1000
        }
    }

    fun getChangePinDeleteImage(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.ic_num_delete2
            FlavorTypesEnum.LIVE.type -> R.drawable.ic_num_delete2
            else -> R.drawable.ic_num_delete2
        }
    }


    fun getChangePinDoneImage(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.ic_done
            FlavorTypesEnum.LIVE.type -> R.drawable.ic_done
            else -> R.drawable.ic_done
        }
    }


    fun getFingerPrintImage(): Int {
        // Determine the appropriate logo resource ID based on the build flavor
        return when (BuildConfig.FLAVOR) {
            FlavorTypesEnum.TESTING.type -> R.drawable.finger_print_image
            FlavorTypesEnum.LIVE.type -> R.drawable.finger_print_image
            else -> R.drawable.finger_print_image
        }
    }
}