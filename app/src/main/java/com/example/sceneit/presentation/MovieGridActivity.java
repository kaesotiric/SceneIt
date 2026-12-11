package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.questionnaire.QuestionnaireNotFoundException;


import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// the home/main screen: displays popular, now playing and upcoming movies
public class MovieGridActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final int ROW_SIZE = 20; // one full tmdb page per row ( # of movies per row)

    //android calls this once, when the screen is first built.
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout
        setupSearch();
        loadRows();

        // edit preferences lets the user retake the questionnaire, based on that, for you row follows the new answers.
        ImageButton rollTheFilmButton = findViewById(R.id.rollTheFilmButton);
        rollTheFilmButton.setOnClickListener(v -> {
            // Logged out user shouldnt be able to retrieve a random movie
            if (Services.getSessionManager().getCurrentAccount() == null) {
                return;
            }
            rollTheFilmButton.setEnabled(false);
            executor.execute(() -> {
                try {
                    MoviePreview randomMovie = Services.getMovieService().getRandomMovie();
                    runOnUiThread(() -> {
                        rollTheFilmButton.setEnabled(true);
                        openDetails(randomMovie);
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> {
                        rollTheFilmButton.setEnabled(true);
                        Toast.makeText(MovieGridActivity.this, "Unable to load random movie", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
        Button editPreferencesButton = findViewById(R.id.changeTasteButton);
        editPreferencesButton.setOnClickListener(v-> startActivity(new Intent(this, QuestionnaireActivity.class)));
        Services.fillPersistence(this);
    }

    // Listens to the search bar and opens the search results screen
    private void setupSearch() {
        SearchView searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.trim().isEmpty()) {
                    searchView.clearFocus();

                    Intent intent = new Intent(MovieGridActivity.this, MovieSearchActivity.class);
                    intent.putExtra(MovieSearchActivity.EXTRA_QUERY, query.trim());
                    startActivity(intent);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    // android calls this everytime the grid screen comes back to the front, like after sign-in,
    // creating an account or pressing back .
    @Override
    protected void onResume() {
        super.onResume();
        updateAccountRow();
        loadForYou();
    }

    // fetches Popular, nowPlaying, upcoming rows on a background thread, since android doesn't
    // allow network calls on the main one.
    private void loadRows(){
        HomeDiscoveryService discovery = Services.getHomeDiscoveryService();

        new Thread(() -> {
            try{
                List<MoviePreview> popular = discovery.getPopularMovies(1, ROW_SIZE);
                List<MoviePreview> nowPlaying = discovery.getNowPlayingMovies(1, ROW_SIZE);
                List<MoviePreview> upcoming = discovery.getUpcomingMovies(1, ROW_SIZE);

                //since views can only be changed on the main thread, we hop back to fill the rows.
                runOnUiThread(()->{
                    showRow(R.id.popularRow, popular);
                    showRow(R.id.nowPlayingRow, nowPlaying);
                    showRow(R.id.upcomingRow, upcoming);
                });
            } catch (RuntimeException e){
                // no internet or a bad token. tells the user instead of crashing the app.
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.movies_load_error, Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // the for you row is personal, so only signed-in users see it. it reloads every time home screen comes back.
    // so a new review or a retaken questionnaire, changes the picks right away.
    private void loadForYou(){
        LinearLayout forYouSection = findViewById(R.id.forYouSection);
        if (Services.getSessionManager().getCurrentAccount() == null){
            forYouSection.setVisibility(View.GONE);
            return;
        }
        forYouSection.setVisibility(View.VISIBLE);

        // picking movies takes many tmdb calls, so it runs in a background thread like other rows
        DiscoveryQueueService queueService = Services.getDiscoveryQueueService(this);
        new Thread(() -> {
            try {
                List<MoviePreview> picks = queueService.generateQueue(ROW_SIZE);
                runOnUiThread(() -> showRow(R.id.forYouRow, picks));
            } catch(QuestionnaireNotFoundException e){
                // no answers yet, so there's nothing personal to show
                runOnUiThread(()-> forYouSection.setVisibility(View.GONE));
            } catch (RuntimeException e){
                // no internet or a bad token. tells the user instead of crashing the app.
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.for_you_load_error, Toast.LENGTH_LONG).show());
            }
        }).start();
    }



    // gives one row its movies. tapping a poster opens that movie's details
    private void showRow(int rowId, List<MoviePreview> movies){
        RecyclerView row = findViewById(rowId);
        row.setAdapter(new MovieRowAdapter(movies, this::openDetails));
    }

    // opens the details screen for the tapped movie, sends the movie id and the poster url from the tapped card
    private void openDetails(MoviePreview movie){
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movie.getMovieId());
        intent.putExtra(MovieDetailsActivity.EXTRA_POSTER_URL, movie.getPosterUrl());
        startActivity(intent);
    }

    // this shows a greeting and a sign-in or log out button, depending on whether someone is logged in or not.
    private void updateAccountRow() {
        TextView greetingText = findViewById(R.id.greetingText);
        Button accountButton = findViewById(R.id.accountButton);
        ImageButton rollTheFilmButton = findViewById(R.id.rollTheFilmButton);
        AccountInfo account = Services.getSessionManager().getCurrentAccount();

        if (account == null) {
            // Hides rtf for guest users
            rollTheFilmButton.setVisibility(View.GONE);
            // the user has not logged in, the sign-in button is displayed.
            // the button opens the sign in screen.
            greetingText.setText("");
            accountButton.setText(R.string.sign_in);
            accountButton.setOnClickListener(v ->
                    startActivity(new Intent(this, SignInActivity.class)));
        } else {
            // Shows rtf to logged in users
            rollTheFilmButton.setVisibility(View.VISIBLE);
            // if the user is logged in, greet them by their nickname, and the button opens their account page.
            greetingText.setText(getString(R.string.greeting, account.getNickname()));
            accountButton.setText(R.string.account);
            accountButton.setOnClickListener(v -> {
                startActivity(new Intent(this, AccountActivity.class));
            });
        }
    }


}
