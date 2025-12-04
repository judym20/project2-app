package com.example.project2app.net

import com.example.project2app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ColorSeasonClient {

    // Use values from BuildConfig (loaded from secrets.properties)
    private const val HOST = BuildConfig.COLOR_API_HOST
    private const val BASE_URL = BuildConfig.COLOR_BASE_URL
    private const val API_KEY = BuildConfig.COLOR_API_KEY

    // Retrofit service (singleton)
    val api: ColorSeasonApi by lazy { createApi() }

    private fun createApi(): ColorSeasonApi {

        // Interceptor adds RapidAPI headers
        val headerInterceptor = Interceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .addHeader("X-RapidAPI-Key", API_KEY)
                .addHeader("X-RapidAPI-Host", HOST)
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }

        // Logging
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        return retrofit.create(ColorSeasonApi::class.java)
    }
}