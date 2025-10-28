
package com.example.fastapiemployees.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // IMPORTANT: end with a trailing slash for Retrofit
    private const val BASE_URL = "http://10.0.2.2:8000/"

    val http by lazy {
        okhttp3.OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
