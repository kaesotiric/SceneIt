package com.example.sceneit.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sceneit.R;
import com.example.sceneit.business.domain.entities.MoviePreview;

import java.util.List;

// turns each movie preview into one poster card in a home screen row
public class MovieRowAdapter extends RecyclerView.Adapter<MovieRowAdapter.MovieCard> {

    // the screen decides what a tap does, the adapter only reports which movie was tapped
    public interface OnMovieClickListener {
        void onMovieClick(MoviePreview movie);
    }

    private final List<MoviePreview> movies;
    private final OnMovieClickListener listener;

    public MovieRowAdapter(List<MoviePreview> movies, OnMovieClickListener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    // remembers one card's views, so findViewById runs once per card, not on every refill
    public static class MovieCard extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView title;

        MovieCard(View card) {
            super(card);
            poster = card.findViewById(R.id.moviePoster);
            title = card.findViewById(R.id.movieTitle);
        }
    }

    //only runs when the row needs a brand-new card, builds it from item_movie.xml
    @NonNull
    @Override
    public MovieCard onCreateViewHolder(@NonNull ViewGroup parent, int vieType) {
        View card = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieCard(card);
    }

    //runs every time a card comes on screen or gets recycled, fills it with this position's movie
    @Override
    public void onBindViewHolder(@NonNull MovieCard card, int position) {
        MoviePreview movie = movies.get(position);
        card.title.setText(movie.getTitle());

        //glide downloads the poster in the background, shows the placeholder until it arrives
        Glide.with(card.poster).load(movie.getPosterUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(card.poster);

        //tapping the card tells whoever is listening which movie it was.
        card.itemView.setOnClickListener(v -> listener.onMovieClick(movie));
    }

    // how many cards this row has
    @Override
    public int getItemCount() {
        return movies.size();
    }
}
