package com.example.movieapp.shared_component.api

import com.example.movieapp.model.OmdbSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SearchAPIService {
    @GET("/")
    suspend fun searchMovies(
        @Query("s") search: String,
        @Query("type") type: String,
        @Query("page") page: Int,
        @Query("apikey") apiKey: String = API.omdbApiKey
    ): Response<OmdbSearchResponse>
}