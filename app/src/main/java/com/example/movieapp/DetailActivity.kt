package com.example.movieapp

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import coil.load
import com.example.movieapp.viewmodel.MovieViewModel

class DetailActivity : AppCompatActivity() {

    private val viewModel: MovieViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // اتصال آیدی‌های موجود در فایل layout به کد کاتلین
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val ivPoster = findViewById<ImageView>(R.id.ivDetailPoster)
        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvYear = findViewById<TextView>(R.id.tvDetailYear)
        val tvRuntime = findViewById<TextView>(R.id.tvDetailRuntime)
        val tvRating = findViewById<TextView>(R.id.tvDetailRating)
        val tvGenre = findViewById<TextView>(R.id.tvDetailGenre)
        val tvPlot = findViewById<TextView>(R.id.tvDetailPlot)
        val tvDirector = findViewById<TextView>(R.id.tvDetailDirector)
        val tvActors = findViewById<TextView>(R.id.tvDetailActors)
        val progressBar = findViewById<ProgressBar>(R.id.detailProgressBar)

        // دریافت IMDB_ID ارسالی از MainActivity
        val imdbId = intent.getStringExtra("IMDB_ID")

        btnBack.setOnClickListener {
            finish() // بازگشت به صفحه قبل
        }

        // شروع دریافت جزئیات فیلم در صورت معتبر بودن ID
        if (imdbId != null) {
            viewModel.getMovieDetails(imdbId)
        }

        // مشاهده تغییرات داده‌های فیلم
        viewModel.movieDetails.observe(this, Observer { detail ->
            if (detail != null) {
                tvTitle.text = detail.title
                tvYear.text = detail.year
                tvRuntime.text = detail.runtime
                tvRating.text = detail.imdbRating
                tvGenre.text = detail.genre
                tvPlot.text = detail.plot
                tvDirector.text = detail.director
                tvActors.text = detail.actors

                // بارگذاری تصویر با استفاده از کتابخانه Coil
                ivPoster.load(detail.poster) {
                    crossfade(true)
                }
            }
        })

        // مدیریت نمایش ProgressBar
        viewModel.isLoading.observe(this, Observer { isLoading ->
            progressBar.visibility = if (isLoading == true) View.VISIBLE else View.GONE
        })
    }
}