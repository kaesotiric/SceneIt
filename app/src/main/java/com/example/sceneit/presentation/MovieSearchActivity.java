package com.example.sceneit.presentation;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException;
import com.example.sceneit.business.services.search.MovieSearchService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MovieSearchActivity extends Activity {

    private MovieSearchService movieSearchService;
    private ListView resultsList;
    private TextView searchResultsTitle;
    private final List<MoviePreview> searchResults = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_search);

        resultsList = findViewById(R.id.resultsList);
        searchResultsTitle = findViewById(R.id.searchResultsTitle);

        movieSearchService = Services.getMovieSearchService();

        // Gets the search query from the movie grid
        String query = getIntent().getStringExtra("searchQuery");

        if (query != null && !query.trim().isEmpty()) {
            searchResultsTitle.setText("Results for: " + query);
            searchMovies(query);
        }
        // Opens movie details when a result is clicked
        resultsList.setOnItemClickListener((parent, view, position, id) -> {
                    MoviePreview movie = searchResults.get(position);
                    openDetails(movie);
        });
    }


    // Searches movies using the business service
    private void searchMovies(String query) {
        if (movieSearchService == null) {
            Toast.makeText(this, "Search service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            try {
                List<MoviePreview> movies = movieSearchService.searchMovies(query, 1, 10);
                List<String> titles = new ArrayList<>();

                for (MoviePreview movie : movies) {
                    titles.add(movie.getTitle());
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    // Saves the movies so we know which one was clicked
                    searchResults.clear();
                    searchResults.addAll(movies);

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, titles);
                    resultsList.setAdapter(adapter);

                    if (movies.isEmpty()) {
                        searchResultsTitle.setText("No movies found for: " + query);
                    }
                });

            } catch (MovieRetrievalServiceException e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "Unable to search movies, Please try again!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    // Opens the selected movie's details page
    private void openDetails(MoviePreview movie) {
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movie.getMovieId());
        intent.putExtra(MovieDetailsActivity.EXTRA_POSTER_URL, movie.getPosterUrl());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
