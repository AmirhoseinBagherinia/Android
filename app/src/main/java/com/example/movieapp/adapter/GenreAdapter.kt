package com.example.movieapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.movieapp.R
import com.example.movieapp.model.Movie

class GenreAdapter(
    private var genres: List<Pair<String, Movie>>,
    private val onGenreClick: (Movie) -> Unit
) : RecyclerView.Adapter<GenreAdapter.GenreViewHolder>() {

    fun updateGenres(newGenres: List<Pair<String, Movie>>) {
        genres = newGenres
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genre, parent, false)
        return GenreViewHolder(view)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        val pair = genres[position]
        holder.bind(pair)
    }

    override fun getItemCount(): Int = genres.size

    inner class GenreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvGenreName: TextView = itemView.findViewById(R.id.tvGenreName)
        private val ivGenrePoster: ImageView = itemView.findViewById(R.id.ivGenrePoster)

        fun bind(pair: Pair<String, Movie>) {
            tvGenreName.text = pair.first
            ivGenrePoster.load(pair.second.poster) {
                crossfade(true)
                placeholder(android.R.color.darker_gray)
            }

            itemView.setOnClickListener {
                onGenreClick(pair.second)
            }
        }
    }
}