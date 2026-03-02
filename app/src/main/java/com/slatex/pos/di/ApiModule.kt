package com.slatex.pos.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.slatex.pos.BuildConfig
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.NetworkResponseAdapterFactory
import com.slatex.pos.data.remote.SimpleApiLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class ApiModule {

    @Singleton
    @Provides
    fun provideRetrofit(
        myPrefs: MyPrefs,
        builder: OkHttpClient.Builder,
        gsonConverterFactory: GsonConverterFactory,
        @Named("log") httpLoggingInterceptor: Interceptor
    ): Retrofit {
        val okHttp = builder
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .method(original.method, original.body)
                    .header(
                        "security_token", myPrefs[MyPrefs.USER_TOKEN, ""]
                    )
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(httpLoggingInterceptor)
            .build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(okHttp)
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(gsonConverterFactory)
            .build()
    }

    @Singleton
    @Provides
    @Named("auth")
    fun provideAuthInterceptor(): Interceptor {
        return Interceptor { chain: Interceptor.Chain ->
            val authRequest = chain.request()
                .newBuilder()
//                .addHeader("Authorization", preferenceStorage.authToken.orEmpty())
                .build()
            return@Interceptor chain.proceed(authRequest)
        }
    }

    @Singleton
    @Provides
    fun provideOkHttpClientBuilder(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .callTimeout(2, TimeUnit.MINUTES)
            .connectTimeout(2, TimeUnit.MINUTES)
            .readTimeout(2, TimeUnit.MINUTES)
    }

    @Singleton
    @Provides
    @Named("log")
    fun provideHttpLoggingInterceptor(): Interceptor {
//        val interceptor = HttpLoggingInterceptor()
//        if (BuildConfig.DEBUG) {
//            interceptor.level = HttpLoggingInterceptor.Level.BODY
//        } else {
//            interceptor.level = HttpLoggingInterceptor.Level.NONE
//        }
//        return interceptor

        return if (BuildConfig.DEBUG) {
//            SimpleApiLogger()
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        } else {
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Singleton
    @Provides
    fun provideGsonConverter(gson: Gson): GsonConverterFactory {
        return GsonConverterFactory.create(gson)
    }

    @Singleton
    @Provides
    fun provideGson(): Gson {
        val builder = GsonBuilder()
        return builder.create()
    }
}