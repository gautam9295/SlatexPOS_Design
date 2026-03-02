package com.slatex.pos.di

import android.annotation.SuppressLint
import com.slatex.pos.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.engineio.client.transports.Polling
import io.socket.engineio.client.transports.PollingXHR
import io.socket.engineio.client.transports.WebSocket
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
class SocketModule {

    @Singleton
    @Provides
    fun provideSocket(options: IO.Options): Socket {
        return IO.socket(BuildConfig.SOCKET_URL, options)
    }

    @Singleton
    @Provides
    fun provideIOOptions(
        @Named("socket") builder: OkHttpClient.Builder,
        @Named("socket_log") httpLoggingInterceptor: Interceptor
    ): IO.Options {
        val okHttp = builder.addInterceptor(httpLoggingInterceptor).build()

        IO.setDefaultOkHttpWebSocketFactory(okHttp)
        IO.setDefaultOkHttpCallFactory(okHttp)
        val options = IO.Options()
        options.reconnection = true
//        options.reconnectionDelay = 3000
//        options.timeout = 10000
//        options.reconnectionDelayMax = 5000
        options.transports = arrayOf(WebSocket.NAME, Polling.NAME, PollingXHR.NAME)
        return options
    }

    @Singleton
    @Provides
    @Named("socket_log")
    fun provideHttpLoggingInterceptor(): Interceptor {
        val interceptor = HttpLoggingInterceptor()
        if (BuildConfig.DEBUG) {
            interceptor.level = HttpLoggingInterceptor.Level.BODY
        } else {
            interceptor.level = HttpLoggingInterceptor.Level.NONE
        }
        return interceptor
    }

    @Singleton
    @Provides
    @Named("socket")
    fun provideOkHttpClientBuilder(): OkHttpClient.Builder {

        // Create a trust manager that does not validate certificate chains
        val trustAllCerts = arrayOf<TrustManager>(
            @SuppressLint("CustomX509TrustManager")
            object : X509TrustManager {
                @SuppressLint("TrustAllX509TrustManager")
                @Throws(CertificateException::class)
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
                }

                @SuppressLint("TrustAllX509TrustManager")
                @Throws(CertificateException::class)
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
                }

                override fun getAcceptedIssuers(): Array<X509Certificate> {
                    return arrayOf()
                }
            }
        )

        // Install the all-trusting trust manager
        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, SecureRandom())

        // Create an ssl socket factory with our all-trusting manager
        val sslSocketFactory = sslContext.socketFactory

        val builder = OkHttpClient.Builder()
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        if (BuildConfig.DEBUG)
            builder.addInterceptor(logging)

        return builder
            .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .callTimeout(1, TimeUnit.MINUTES)
            .connectTimeout(1, TimeUnit.MINUTES)
            .readTimeout(1, TimeUnit.MINUTES)
    }

    @Provides
    @Named("fileName")
    fun provideFileName(): String {
        return "AppPreferences"
    }
}