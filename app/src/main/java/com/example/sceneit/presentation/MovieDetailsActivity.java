package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.business.services.account.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class MovieDetailsActivity extends AppCompatActivity {

    // the keys that grid will use to pass in which movie was tapped
    public static final String EXTRA_MOVIE_ID ="movieId";

    private long movieId;
    private ReviewService reviewService;
    private ExpandableGridView reviewGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        // read the movie id the grid sent, -1 if it is missing
        movieId = getIntent().getLongExtra(EXTRA_MOVIE_ID, -1);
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
                this, movieId, reviewService, this::loadReviews
        );
        ReviewAdapter adapter = new ReviewAdapter(this, reviews, currentAccount, listener);

        reviewGrid.setAdapter(adapter);
    }

}
