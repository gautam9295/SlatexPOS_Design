package com.slatex.pos.di

import android.app.Application
import com.slatex.pos.data.local_notification.MyAndroidNotificationManagerImpl
import com.slatex.pos.data.local_notification.MyNotificationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NotificationModule {
    @Provides
    @Singleton
    fun provideMyNotificationManager(app: Application): MyNotificationManager {
        return MyAndroidNotificationManagerImpl(app)
    }
}