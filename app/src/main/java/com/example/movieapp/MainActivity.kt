package com.example.movieapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.movieapp.adapter.MovieAdapter
import com.example.movieapp.adapter.GenreMovieAdapter
import com.example.movieapp.viewmodel.MovieViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val viewModel: MovieViewModel by viewModels()
    private lateinit var featuredAdapter: MovieAdapter

    // آداپتورهای اختصاصی برای ستون‌های ژانر اکسپلور
    private lateinit var horrorAdapter: GenreMovieAdapter
    private lateinit var sciFiAdapter: GenreMovieAdapter
    private lateinit var dramaAdapter: GenreMovieAdapter

    // متغیرهای مربوط به مدیریت تاخیر در جستجوی زنده (Debounce)
    private val searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    // ۱. آرایه‌ای از فیلم‌های شاهکار و محبوب دنیا با امتیاز تضمین‌شده‌ی بالای ۷.۰ جهت انتخاب تصادفی فیلم ویژه هدر
    private val highRatedFeaturedMovies = listOf(
        "tt1375666", // Inception (8.8)
        "tt0468569", // The Dark Knight (9.0)
        "tt0814314", // Interstellar (8.7)
        "tt0133093", // The Matrix (8.7)
        "tt0172495", // Gladiator (8.5)
        "tt0120689", // The Green Mile (8.6)
        "tt0499549", // Avatar (7.9)
        "tt0482571", // The Prestige (8.5)
        "tt0110357", // The Lion King (8.5)
        "tt0264464", // Catch Me If You Can (8.1)
        "tt1130884", // Shutter Island (8.2)
        "tt0361748", // Inglourious Basterds (8.3)
        "tt2884152", // Whiplash (8.5)
        "tt0120382"  // The Truman Show (8.2)
    )

    // ۲. کلمات کلیدی متنوع برای دریافت فیلم‌های کاملاً تصادفی در بخش Random Picks
    private val randomSearchKeywords = listOf(
        "star", "dark", "world", "black", "blue", "night",
        "man", "dead", "game", "last", "lost", "space",
        "dream", "king", "legend", "shadow", "fire", "ice"
    )

    // متغیر نگهدارنده کلمه کلیدی تصادفی انتخاب شده در این نشست (Session)
    private lateinit var currentDefaultKeyword: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // انتخاب کلمه کلیدی تصادفی برای بارگذاری پیش‌فرض در شروع برنامه
        currentDefaultKeyword = randomSearchKeywords.random()

        val etSearch = findViewById<EditText>(R.id.etSearch)
        val rvFeatured = findViewById<RecyclerView>(R.id.rvMovies)

        // رفرنس‌دهی به سه ستون موازی ژانرها در لایوت
        val rvHorror = findViewById<RecyclerView>(R.id.rvHorror)
        val rvSciFi = findViewById<RecyclerView>(R.id.rvSciFi)
        val rvDrama = findViewById<RecyclerView>(R.id.rvDrama)

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        val ivFeaturedPoster = findViewById<ImageView>(R.id.ivFeaturedPoster)
        val tvFeaturedTitle = findViewById<TextView>(R.id.tvFeaturedTitle)
        val tvFeaturedInfo = findViewById<TextView>(R.id.tvFeaturedInfo)

        // انتخاب یک فیلم تصادفی با امتیاز بالای ۷ از لیست جهت نمایش در هدر اصلی
        val randomFeaturedId = highRatedFeaturedMovies.random()

        // ۳. هماهنگ کردن لیسنر کلیک هدر با فیلم تصادفی انتخاب‌شده
        ivFeaturedPoster.setOnClickListener {
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("IMDB_ID", randomFeaturedId)
            startActivity(intent)
        }

        // ۴. دریافت زنده و پویای جزئیات فیلم ویژه هدر از سرور OMDb
        viewModel.getMovieDetails(randomFeaturedId)
        viewModel.movieDetails.observe(this, Observer { detail ->
            if (detail != null) {
                tvFeaturedTitle.text = detail.title
                tvFeaturedInfo.text = "${detail.year}  |  ${detail.runtime}  |  ${detail.imdbRating} IMDb"
                ivFeaturedPoster.load(detail.poster) {
                    crossfade(true)
                    placeholder(android.R.color.darker_gray)
                }
            }
        })

        // ۵. تنظیم آداپتور افقی لیست بالا (Random Picks)
        featuredAdapter = MovieAdapter(emptyList()) { movie ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("IMDB_ID", movie.imdbId)
            startActivity(intent)
        }
        rvFeatured.adapter = featuredAdapter

        // ۶. مقداردهی اولیه آداپتورهای بخش اکسپلور بدون هاردکد کردن فیلم‌ها
        horrorAdapter = GenreMovieAdapter(emptyList()) { movie ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("IMDB_ID", movie.imdbId)
            startActivity(intent)
        }
        rvHorror.adapter = horrorAdapter

        sciFiAdapter = GenreMovieAdapter(emptyList()) { movie ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("IMDB_ID", movie.imdbId)
            startActivity(intent)
        }
        rvSciFi.adapter = sciFiAdapter

        dramaAdapter = GenreMovieAdapter(emptyList()) { movie ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("IMDB_ID", movie.imdbId)
            startActivity(intent)
        }
        rvDrama.adapter = dramaAdapter

        // ۷. ارسال همزمان درخواست‌های آنلاین به سرور OMDb (استفاده از کلمه کلیدی تصادفی برای رندوم پیکس)
        viewModel.searchMovies(currentDefaultKeyword)
        viewModel.fetchHorrorMovies()
        viewModel.fetchSciFiMovies()
        viewModel.fetchDramaMovies()

        // پیاده‌سازی مکانیزم جستجوی زنده (Live Search) به همراه حذف دکمه‌ی قبلی
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                // پاک کردن درخواست‌های قبلی که در صف ارسال بودند
                searchRunnable?.let { searchHandler.removeCallbacks(it) }

                searchRunnable = Runnable {
                    val query = s.toString().trim()
                    if (query.length >= 2) {
                        viewModel.searchMovies(query) // جستجو زنده برای کلمات ۲ حرف به بالا
                    } else if (query.isEmpty()) {
                        viewModel.searchMovies(currentDefaultKeyword) // بازگشت به کلمه کلیدی تصادفی این نشست در صورت خالی شدن فیلد
                    }
                }

                // ارسال درخواست جستجو بعد از ۵۰۰ میلی‌ثانیه مکث کاربر در تایپ کردن
                searchHandler.postDelayed(searchRunnable!!, 500)
            }
        })

        // ۸. مشاهده نتایج جستجوی بالا (Random Picks) و مخلوط کردن (shuffled) آن‌ها برای ایجاد تنوع بی‌نظیر
        viewModel.movies.observe(this, Observer { movies ->
            if (movies != null) {
                // شافل کردن لیست برگشتی برای تصادفی‌سازی نهایی ترتیب نمایش فیلم‌ها
                featuredAdapter.updateMovies(movies.shuffled())
            }
        })

        // ۹. اتصال مستقیم و ۱۰۰٪ پویای لایودیتای ژانرها به آداپتورهای سه‌گانه
        viewModel.horrorMovies.observe(this, Observer { movies ->
            horrorAdapter.updateMovies(movies)
        })

        viewModel.sciFiMovies.observe(this, Observer { movies ->
            sciFiAdapter.updateMovies(movies)
        })

        viewModel.dramaMovies.observe(this, Observer { movies ->
            dramaAdapter.updateMovies(movies)
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        })
    }
}