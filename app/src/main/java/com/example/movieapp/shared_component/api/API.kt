package com.example.movieapp.shared_component.api

class API {
    companion object {
        const val omdbApiKey = "eaf5de96" // کلید API شما

        object Constants {
            const val baseURL = "https://www.omdbapi.com/"
            const val connectionTime: Long = 60
        }
    }
}