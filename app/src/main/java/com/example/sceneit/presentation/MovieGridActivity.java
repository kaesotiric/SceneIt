package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.GridView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Movie;

import java.util.List;

public class MovieGridActivity extends AppCompatActivity {

    //android calls this when the screen is built
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout

        //ask the composition root for the movie service, never create stubs here
        List<Movie> movies = Services.getMovieService().getAllMovies();

        //find the grid in the layout by its id
        GridView movieGrid = findViewById(R.id.movieGrid);

        // the adapter turns each movie into a cell, the grid shows them
        movieGrid.setAdapter(new MovieGridAdapter(this,movies));

    }

}
