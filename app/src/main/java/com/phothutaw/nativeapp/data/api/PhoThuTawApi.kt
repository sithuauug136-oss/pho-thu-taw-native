package com.phothutaw.nativeapp.data.api

import com.phothutaw.nativeapp.data.model.Api555Response
import com.phothutaw.nativeapp.data.model.LoginRequest
import com.phothutaw.nativeapp.data.model.LoginResponse
import com.phothutaw.nativeapp.data.model.MeResponse
import com.phothutaw.nativeapp.data.model.PushRequest
import com.phothutaw.nativeapp.data.model.PushResponse
import com.phothutaw.nativeapp.data.model.RemoteConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

interface PhoThuTawApi {
    @GET("api555")
    suspend fun getMatches(): Api555Response

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/config")
    suspend fun getConfig(): RemoteConfig

    @GET("api/me")
    suspend fun me(@Header("Authorization") authHeader: String): MeResponse

    @POST("api/push")
    suspend fun push(
        @Header("Authorization") authHeader: String,
        @Body request: PushRequest
    ): PushResponse
}

object PhoThuTawApiProvider {
    private const val CONNECT_TIMEOUT_SECONDS = 10L
    private const val READ_TIMEOUT_SECONDS = 60L
    private const val WRITE_TIMEOUT_SECONDS = 60L

    private var INSTANCE: PhoThuTawApi? = null

    fun getApi(): PhoThuTawApi {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: buildApi().also { INSTANCE = it }
        }
    }

    private fun buildApi(): PhoThuTawApi {
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)

        if (true) { // test build: always BASIC logging (BuildConfig generation off)
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BASIC
            clientBuilder.addInterceptor(logging)
        }

        val client = clientBuilder.build()

        val json = Json {
            ignoreUnknownKeys = true
            allowSpecialFloatingPointValues = true
            coerceInputValues = true
        }

        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(PhoThuTawApi::class.java)
    }
}