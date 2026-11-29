package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.persistence.FillDefaultContent;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.util.List;


// the home/main screen: displays popular, now playing and upcoming movies
public class MovieGridActivity extends AppCompatActivity {
    private static final int ROW_SIZE = 20; // one full tmdb page per row ( # of movies per row)

    //android calls this once, when the screen is first built.
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout
        setupSearch();
        loadRows();

        AccountPersistence accountPersistence = Services.getAccountService(this).getAccountPersistence();
        MovieListPersistence movieListPersistence = Services.getListService(this).getMovieListPersistence();
        ReviewPersistence reviewPersistence = Services.getReviewService(this).getReviewPersistence();
        new FillDefaultContent(accountPersistence, movieListPersistence, reviewPersistence);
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

    // gives one row its movies. tapping a poster opens that movie's details
    private void showRow(int rowId, List<MoviePreview> movies){
        RecyclerView row = findViewById(rowId);
        row.setAdapter(new MovieRowAdapter(movies, this::openDetails));
    }

    // opens the details screen for the tapped movie, sends the move id and the poster url from the tapped card
    private void openDetails(MoviePreview movie){
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movie.getMovieId());
        intent.putExtra(MovieDetailsActivity.EXTRA_ACCOUNT_ID, Services.getSessionManager().getCurrentAccount().getId());
        intent.putExtra(MovieDetailsActivity.EXTRA_POSTER_URL, movie.getPosterUrl());
        startActivity(intent);
    }

    // this shows a greeting and a sign-in or log out button, depending on whether someone is logged in or not.
    private void updateAccountRow() {
        TextView greetingText = findViewById(R.id.greetingText);
        Button accountButton = findViewById(R.id.accountButton);
        AccountInfo account = Services.getSessionManager().getCurrentAccount();

        if (account == null) {
            // the user has not logged in, the sign-in button is displayed.
            // the button opens the sign in screen.
            greetingText.setText("");
            accountButton.setText(R.string.sign_in);
            accountButton.setOnClickListener(v ->
                    startActivity(new Intent(this, SignInActivity.class)));
        } else {
            // if the user is logged in, greet them by their nickname, and the button opens their account page.
            greetingText.setText(getString(R.string.greeting, account.getNickname()));
            accountButton.setText(R.string.account);
            accountButton.setOnClickListener(v -> {
                startActivity(new Intent(this, AccountActivity.class));
            });
        }
    }


}
