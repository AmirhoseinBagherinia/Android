package com.example.movieapp.shared_component.api

import com.example.movieapp.model.MovieDetail
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface LookupAPIService {
    @GET("/")
    suspend fun getMovieById(
        @Query("i") id: String,
        @Query("plot") plot: String,
        @Query("apikey") apiKey: String = API.omdbApiKey
    ): Response<MovieDetail>
}