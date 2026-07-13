package com.example.movieapp.shared_component.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl(API.Companion.Constants.baseURL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val searchService: SearchAPIService = retrofit.create(SearchAPIService::class.java)
    val lookupService: LookupAPIService = retrofit.create(LookupAPIService::class.java)
}