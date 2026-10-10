package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.domain.Movie;
import com.example.sceneit.application.MovieService;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.R;

import java.util.List;


//Testing activity
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button loginButton = findViewById(R.id.testingButton);
//        loginButton.setOnClickListener(v -> {
//            Toast.makeText(this, "button test works lol", Toast.LENGTH_SHORT).show();
//        });

        LinearLayout movieContainer = findViewById(R.id.movieContainer);
        MovieService movieService = new MovieService(new MoviePersistenceStub());

        loginButton.setOnClickListener(v -> {
            List<Movie> movies = movieService.getAllMovies();
            movieContainer.removeAllViews();

            for(Movie movie: movies){
                TextView movieText = new TextView(this);
                movieText.setText(movie.getTitle() + "\n" + "Director: " + movie.getDirector() + "\n" + "Plot: " +
                        movie.getPlotSummary());
                movieContainer.addView(movieText);
                movieText.setTextSize(18);
                movieText.setPadding(0, 20, 0, 30);
            }
        });


        }
    }

