package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.MovieService;

import java.util.stream.Collectors;

public class MovieDetailsActivity extends AppCompatActivity {

    // the keys that grid will use to pass in which movie was tapped
    public static final String EXTRA_MOVIE_ID ="movieId";

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        // read the movie id the grid sent, -1 if it is missing
        long movieId = getIntent().getLongExtra(EXTRA_MOVIE_ID, -1);
        MovieService movieService = Services.getMovieService();
        SceneItMovie sceneItMovie = movieService.getMovieById(movieId);

        //no movie with that id, nothing to show, go back to the movie grid screen
        if(sceneItMovie == null){
            finish();
            return;
        }

        ImageView poster = findViewById(R.id.detailsPoster);
        poster.setImageResource(Posters.forMovie(movieId));

        TextView title = findViewById(R.id.detailsTitle);
        title.setText(sceneItMovie.getTitle());

        TextView plot = findViewById(R.id.detailsPlot);
        plot.setText(sceneItMovie.getPlotSummary());

        //runtime is in hrs and minutes, like 169 shows as 2h 49m
        long minutes = sceneItMovie.getDuration().toMinutes();
        TextView runtime = findViewById(R.id.detailsRuntime);
        runtime.setText(getString(R.string.runtime, minutes/60, minutes%60));

        //turn each list into one line of names separated by commas
        String directors = movieService.getDirectorsByMovieId(movieId).stream()
                .map(Director::getDirectorName).collect(Collectors.joining(", "));
        String genres = movieService.getGenreByMovieId(movieId).stream()
                .map(MovieTag::getGenre).collect(Collectors.joining(", "));
        String cast = movieService.getActorsByMovieId(movieId).stream()
                .map(Actor::getName).collect(Collectors.joining(", "));


        TextView directorText = findViewById(R.id.detailsDirector);
        directorText.setText(getString(R.string.directed_by, directors));

        TextView genresText = findViewById(R.id.detailsGenres);
        genresText.setText(genres);

        TextView castText = findViewById(R.id.detailsCast);
        castText.setText(cast);
    }

}
