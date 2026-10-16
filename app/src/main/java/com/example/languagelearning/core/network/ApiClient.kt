package com.example.languagelearning.core.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// One Retrofit instance per base URL; every *Api interface is created from it.
fun createRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
    .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
    .client(OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
        // A silent retry could replay a consumed refresh token.
        .retryOnConnectionFailure(false).build())
    .addConverterFactory(GsonConverterFactory.create())
    .build()
