package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class MovieDetailsActivity extends AppCompatActivity {

    // the keys that grid will use to pass in which movie was tapped
    public static final String EXTRA_MOVIE_ID = "movieId";
    public static final String EXTRA_POSTER_URL = "posterUrl";

    private long movieId;
    private ReviewService reviewService;
    private ExpandableGridView reviewGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        // read the movie id the grid sent, -1 if it is missing
        long movieId = getIntent().getLongExtra(EXTRA_MOVIE_ID, -1);

        // the poster url came with the tapped card, so glide can start loading it right away
        ImageView poster = findViewById(R.id.detailsPoster);
        Glide.with(poster).load(getIntent().getStringExtra(EXTRA_POSTER_URL))
                .placeholder(android.R.drawable.ic_menu_gallery).into(poster);

        loadDetails(movieId);
    }

    // since tmdb calls are network calls, they run on a background thread
    private void loadDetails(long movieId) {
        MovieService movieService = Services.getMovieService();

        new Thread(() -> {
            try {
                SceneItMovie movie = movieService.getMovieById(movieId);

                // turn each list into one line of names separated by commas
                String directors = movieService.getDirectorsByMovieId(movieId).stream()
                        .map(Director::getDirectorName).collect(Collectors.joining(", "));
                String genres = movieService.getGenreByMovieId(movieId).stream()
                        .map(MovieTag::getGenre).collect(Collectors.joining(", "));
                String cast = movieService.getActorsByMovieId(movieId).stream()
                        .limit(10).map(Actor::getName).collect(Collectors.joining(", "));

                // views can only be changed on the main thread
                runOnUiThread(() -> showDetails(movie, directors, genres, cast));
            } catch (RuntimeException e) {
                //couldn't load the movie, tell the user go back to the home screen.
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.movie_details_load_error, Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }).start();
    }


    // fills in the screen once the movie is loaded
    private void showDetails(SceneItMovie movie, String directors, String genres, String cast) {
        TextView title = findViewById(R.id.detailsTitle);
        title.setText(movie.getTitle());

        TextView plot = findViewById(R.id.detailsPlot);
        plot.setText(movie.getPlotSummary());

        // runtime is in hrs and minutes, like 169 shows as 2h 49m
        long minutes = movie.getDuration().toMinutes();
        TextView runtime = findViewById(R.id.detailsRuntime);
        runtime.setText(getString(R.string.runtime, minutes / 60, minutes % 60));

        TextView directorText = findViewById(R.id.detailsDirector);
        directorText.setText(getString(R.string.directed_by, directors));

        TextView genresText = findViewById(R.id.detailsGenres);
        genresText.setText(genres);

        TextView castText = findViewById(R.id.detailsCast);
        castText.setText(cast);

        // initialize review service and included review grid
        reviewService = Services.getReviewService(this);
        reviewGrid = findViewById(R.id.reviewGrid);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReviews();
    }

    private void loadReviews() {
        Button reviewButton = findViewById(R.id.createReview);
        AccountInfo currentAccount = Services.getSessionManager().getCurrentAccount();
        List<ReviewInfo> reviews = new ArrayList<>(reviewService.getAllReviewsByMovieId(movieId));

        boolean hasUserReviewed = false;

        if (currentAccount != null) {
            // Find the current user's review and move it to the top
            for (int i = 0; i < reviews.size(); i++) {
                ReviewInfo review = reviews.get(i);
                if (Objects.equals(review.getAccountId(), currentAccount.getId())) {
                    hasUserReviewed = true;
                    reviews.remove(i);
                    reviews.add(0, review);
                    break;
                }
            }
        }

        // Handle button visibility and click behavior
        if (currentAccount == null) {
            reviewButton.setVisibility(View.VISIBLE);
            reviewButton.setText(R.string.review_sign_in);
            reviewButton.setOnClickListener(v ->
                    startActivity(new Intent(this, SignInActivity.class)));
        } else if (hasUserReviewed) {
            // Hide the button since they already wrote a review
            reviewButton.setVisibility(View.GONE);
        } else {
            reviewButton.setVisibility(View.VISIBLE);
            reviewButton.setText(R.string.review_button);
            reviewButton.setOnClickListener(v -> {
                Intent intent = new Intent(this, CreateReviewActivity.class);
                intent.putExtra(EXTRA_MOVIE_ID, movieId);
                startActivity(intent);
            });
        }

        ReviewAdapter.OnReviewActionListener listener = new ReviewActionHandler(
                this, movieId, reviewService, this::loadReviews, this
        );
        ReviewAdapter adapter = new ReviewAdapter(this, reviews, currentAccount, listener);

        reviewGrid.setAdapter(adapter);
    }
}
