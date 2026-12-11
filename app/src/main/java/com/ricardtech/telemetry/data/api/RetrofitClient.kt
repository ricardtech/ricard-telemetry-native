package com.ricardtech.telemetry.data.api

import android.content.Context
import com.ricardtech.telemetry.data.prefs.SessionCookieJar
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(context: Context) {
    val cookieJar = SessionCookieJar(context.applicationContext)

    private val okHttp = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    @Volatile
    private var currentUrl: String = ""

    @Volatile
    private var cachedApi: AptabaseApi? = null

    fun api(baseUrl: String): AptabaseApi {
        val normalized = baseUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
        val existing = cachedApi
        if (existing != null && currentUrl == normalized) return existing

        return synchronized(this) {
            val recheck = cachedApi
            if (recheck != null && currentUrl == normalized) {
                recheck
            } else {
                val created = Retrofit.Builder()
                    .baseUrl(normalized)
                    .client(okHttp)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(AptabaseApi::class.java)
                currentUrl = normalized
                cachedApi = created
                created
            }
        }
    }
}
