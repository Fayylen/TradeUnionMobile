package com.transneft.app.core.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.transneft.app.BuildConfig
import com.transneft.app.core.network.AuthInterceptor
import com.transneft.app.core.network.TokenAuthenticator
import com.transneft.app.feature.auth.data.remote.AuthApi
import com.transneft.app.feature.auth.data.repository.AuthRepositoryImpl
import com.transneft.app.feature.auth.domain.repository.AuthRepository
import com.transneft.app.feature.home.data.remote.HomeApi
import com.transneft.app.feature.home.data.repository.HomeContentRepositoryImpl
import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Provides
    @Singleton
    fun provideHostHeaderInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("Host", BuildConfig.API_HOST_HEADER)
            .header("Connection", "close")
            .build()
        chain.proceed(request)
    }

    private fun createResponseSanitizingInterceptor(): Interceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        val body = response.body ?: return@Interceptor response
        val mediaType = body.contentType()
        val raw = body.string()
        val sanitized = raw.trimStart { it == '\uFEFF' || it.isWhitespace() }
        response.newBuilder()
            .body(sanitized.toResponseBody(mediaType?.toString()?.toMediaTypeOrNull()))
            .build()
    }

    @Provides
    @Singleton
    @BaseClient
    fun provideBaseOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        hostHeaderInterceptor: Interceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectionPool(ConnectionPool(0, 1, TimeUnit.SECONDS))
            .addInterceptor(hostHeaderInterceptor)
            .addInterceptor(createResponseSanitizingInterceptor())
            .addInterceptor(loggingInterceptor)
            .build()

    @Provides
    @Singleton
    @AuthClient
    fun provideAuthOkHttpClient(
        @BaseClient baseOkHttpClient: OkHttpClient,
        authInterceptor: AuthInterceptor,
    ): OkHttpClient =
        baseOkHttpClient.newBuilder()
            .addInterceptor(authInterceptor)
            .build()

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(
        gson: Gson,
        @AuthClient authOkHttpClient: OkHttpClient,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(authOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @BaseClient baseOkHttpClient: OkHttpClient,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient =
        baseOkHttpClient.newBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

    @Provides
    @Singleton
    @MainRetrofit
    fun provideRetrofit(
        gson: Gson,
        okHttpClient: OkHttpClient,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(@AuthRetrofit authRetrofit: Retrofit): AuthApi =
        authRetrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideHomeApi(@MainRetrofit retrofit: Retrofit): HomeApi =
        retrofit.create(HomeApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        repositoryImpl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHomeContentRepository(
        repositoryImpl: HomeContentRepositoryImpl,
    ): HomeContentRepository
}
