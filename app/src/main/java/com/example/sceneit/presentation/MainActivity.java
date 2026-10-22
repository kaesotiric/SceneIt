package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.ActorPersistenceStub;
import com.example.sceneit.persistence.DirectorPersistenceStub;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.R;
import com.example.sceneit.persistence.TagPersistenceStub;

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
        MovieService movieService = new MovieService(new MoviePersistenceStub(new TagPersistenceStub(), new ActorPersistenceStub(), new DirectorPersistenceStub()) {
        });

        loginButton.setOnClickListener(v -> {
            List<Movie> movies = movieService.getAllMovies();
            movieContainer.removeAllViews();

            for(Movie movie: movies){
                //Creates a layout container for a movie
                LinearLayout rowLayout = new LinearLayout(this);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setPadding(0, 20, 0, 30);

                // Create the ImageView for the movies jpg
                ImageView moviePoster = new ImageView(this);
                // Sets the size of the poster
                LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(250, 375);
                moviePoster.setLayoutParams(imageParams);
                moviePoster.setScaleType(ImageView.ScaleType.CENTER_CROP);

                // Turns Id into image
                moviePoster.setImageResource((int) movie.getMovieId());

                // Adds text about the movie
                TextView movieText = new TextView(this);
                movieText.setText(movie.getTitle() + "\n" + "Director: " + movie.getDirectorId() + "\n" + "Plot: " + movie.getPlotSummary());
                movieText.setTextSize(16);

                // Add some space between the image and the text
                LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                textParams.setMargins(20, 0, 0, 0);
                movieText.setLayoutParams(textParams);

                // Assembles the row, image first and then text next to it
                rowLayout.addView(moviePoster);
                rowLayout.addView(movieText);

                // Adds movie to main screens layout
                movieContainer.addView(rowLayout);
            }
        });


        }
    }

