package com.slatex.pos.di

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.data.tcp_udp.TcpManagerImpl
import com.slatex.pos.data.tcp_udp.UdpManager
import com.slatex.pos.data.tcp_udp.UdpManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.sync.Mutex
import retrofit2.Retrofit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope

@InstallIn(SingletonComponent::class)
@Module
class AppModule {

    @Provides
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    //    @Provides
//    fun getHttpClient(httpClient: KtorHttpClient): HttpClient = httpClient.getHttpClient()
    @Singleton
    @Provides
    fun provideAuthService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    /*@Singleton
    @Provides
    fun provideApiService(httpClient: HttpClient, myPrefs: MyPrefs): ApiService =
        ApiServiceImpl(httpClient, myPrefs)*/


    @Provides
    @Singleton
    fun provideMutex() = Mutex()

    @Provides
    @Singleton
    fun provideUdpManager(mutex: Mutex, myPrefs: MyPrefs): UdpManager =
        UdpManagerImpl(mutex, myPrefs)

//    @Provides
//    @Singleton
//    fun provideUsbScaleManager(@ApplicationContext context: Context): UsbScaleManager =
//        UsbScaleManager(context)

    @Provides
    @Singleton
    fun provideTcpManager(
        orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
        allOrderDetailsDao: AllOrderDataDao,
        myPrefs: MyPrefs
    ): TcpManager =
        TcpManagerImpl(orderActionSyncHistoryDao, allOrderDetailsDao, myPrefs)
}