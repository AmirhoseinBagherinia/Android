package com.example.movieapp.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.model.Movie
import com.example.movieapp.model.MovieDetail
import com.example.movieapp.shared_component.api.RetrofitClient
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> get() = _movies

    // لایو دیتای اختصاصی برای لود آنلاین ژانرهای سه‌گانه در بخش اکسپلور
    private val _horrorMovies = MutableLiveData<List<Movie>>()
    val horrorMovies: LiveData<List<Movie>> get() = _horrorMovies

    private val _sciFiMovies = MutableLiveData<List<Movie>>()
    val sciFiMovies: LiveData<List<Movie>> get() = _sciFiMovies

    private val _dramaMovies = MutableLiveData<List<Movie>>()
    val dramaMovies: LiveData<List<Movie>> get() = _dramaMovies

    private val _movieDetails = MutableLiveData<MovieDetail>()
    val movieDetails: LiveData<MovieDetail> get() = _movieDetails

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    // جستجوی کلی فیلم‌ها برای بخش Random Picks به همراه سیستم لاگ دقیق شما
    fun searchMovies(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.searchService.searchMovies(
                    search = query,
                    type = "movie",
                    page = 1
                )

                // چاپ پاسخ سرور در Logcat جهت خطایابی کدهای شما
                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("DEBUG_MOVIE", "Response Body: $body") // بررسی خروجی

                    if (body?.response == "True" && body.search != null) {
                        _movies.value = body.search!!
                    } else {
                        Log.d("DEBUG_MOVIE", "API returned: ${body?.response}")
                        _movies.value = emptyList()
                    }
                } else {
                    Log.e("DEBUG_MOVIE", "Error Code: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("DEBUG_MOVIE", "Exception: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // دریافت آنلاین و تصادفی فیلم‌های ژانر وحشت (Horror)
    fun fetchHorrorMovies() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.searchService.searchMovies(
                    search = "evil", // کلمه کلیدی متناسب با ژانر وحشت
                    type = "movie",
                    page = 1
                )
                if (response.isSuccessful && response.body()?.response == "True") {
                    val list = response.body()?.search ?: emptyList()
                    // شافل کردن لیست برای تصادفی شدن خروجی‌ها و گرفتن ۳ فیلم اول
                    _horrorMovies.value = list.shuffled().take(3)
                } else {
                    _horrorMovies.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_MOVIE", "Error Horror: ${e.message}")
                _horrorMovies.value = emptyList()
            }
        }
    }

    // دریافت آنلاین و تصادفی فیلم‌های ژانر علمی‌تخیلی (Sci-Fi)
    fun fetchSciFiMovies() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.searchService.searchMovies(
                    search = "space", // کلمه کلیدی متناسب با ژانر علمی‌تخیلی
                    type = "movie",
                    page = 1
                )
                if (response.isSuccessful && response.body()?.response == "True") {
                    val list = response.body()?.search ?: emptyList()
                    _sciFiMovies.value = list.shuffled().take(3)
                } else {
                    _sciFiMovies.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_MOVIE", "Error Sci-Fi: ${e.message}")
                _sciFiMovies.value = emptyList()
            }
        }
    }

    // دریافت آنلاین و تصادفی فیلم‌های ژانر درام (Drama)
    fun fetchDramaMovies() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.searchService.searchMovies(
                    search = "love", // کلمه کلیدی متناسب با ژانر درام
                    type = "movie",
                    page = 1
                )
                if (response.isSuccessful && response.body()?.response == "True") {
                    val list = response.body()?.search ?: emptyList()
                    _dramaMovies.value = list.shuffled().take(3)
                } else {
                    _dramaMovies.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_MOVIE", "Error Drama: ${e.message}")
                _dramaMovies.value = emptyList()
            }
        }
    }

    // دریافت اطلاعات تفصیلی فیلم طبق تنظیمات PDF
    fun getMovieDetails(imdbId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.lookupService.getMovieById(
                    id = imdbId,
                    plot = "full"
                )

                if (response.isSuccessful) {
                    _movieDetails.value = response.body()
                }
            } catch (e: Exception) {
                Log.e("MovieViewModel", "Error fetching details: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}