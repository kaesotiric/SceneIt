package com.example.sceneit.presentation;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.domain.entities.Movie;

import java.util.List;

public class MovieGridActivity extends AppCompatActivity {

    //android calls this when the screen is built
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout
        //ask the composition root for the movie service, never created stubs here
        List<Movie> movies = Services.getMovieService().getAllMovies();
    }

}
