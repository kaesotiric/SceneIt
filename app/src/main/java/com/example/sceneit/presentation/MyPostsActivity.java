package com.example.sceneit.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.services.movie.MovieService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ParentReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfoWithParent;

import java.util.ArrayList;
import java.util.List;

// lists every review and reply of the sign-in user
public class MyPostsActivity extends AppCompatActivity {

    // false shows newest first, true shows most liked first
    private boolean mostLiked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        // since posts belongs to an account, close the screen if the user is not logged in.
        if (Services.getSessionManager().getCurrentAccount() == null) {
            finish();
            return;
        }

        // switching the order reloads the posts in the new order.
        RadioGroup sortGroup = findViewById(R.id.sortGroup);
        sortGroup.setOnCheckedChangeListener((group, checkedId) -> {
            mostLiked = checkedId == R.id.sortMostLiked;
            loadPosts();
        });
    }

    @Override
    protected void onResume(){
        super.onResume();
        loadPosts();
    }

    // review titles come from tmdb, which is a network call, so everything loads on a background thread.
    private void loadPosts(){
        ReviewService reviewService = Services.getReviewService(this);
        MovieService movieService = Services.getMovieService();

        //copy the choice, so the background thread uses the order that was picked when it started
        boolean sortByLikes = mostLiked;

        new Thread(()->{
            try{
                List<ReviewInfoWithParent> loaded = sortByLikes
                        ? reviewService.getAllReviewsByAccountIdMostLiked()
                        : reviewService.getAllReviewsByAccountId();

                List<String> labels = new ArrayList<>();
                List<String> details = new ArrayList<>();

                for(ReviewInfoWithParent post: loaded){
                    labels.add(heading(movieService, post) + "\n" + post.getReviewInfo().getContent());
                    details.add(getString(R.string.like_count, post.getReviewInfo().getLikes()));
                }
                // views can only be changed on the main thread, so hop back on to show the rows.
                runOnUiThread(()-> showPosts(labels, details));

            } catch (RuntimeException e) {
                runOnUiThread(()-> Toast.makeText(this, R.string.my_posts_load_error, Toast.LENGTH_LONG).show());
            }
        }).start();
    }


    // a review show its movie title and rating, a reply shows who it answered.
    private String heading(MovieService movieService, ReviewInfoWithParent post){
        ParentReviewInfo parent = post.getParentReviewInfo();
        if(parent != null){
            return getString(R.string.reply_heading, parent.getAuthorName());
        }
        ReviewInfo review = post.getReviewInfo();
        return getString(R.string.review_heading, loadTitle(movieService, review.getMovieId()), review.getRating());
    }


    // loads the movie title. if a movie fails to load, it doesn't hide the rest of the posts
    private String loadTitle(MovieService movieService, long movieId){
        try {
            return movieService.getMovieById(movieId).getTitle();
        } catch (RuntimeException e) {
            return getString(R.string.movie_unavailable);
        }

    }


    // fills the screen with the rows of info, or shows the empty message if there are none.
    private void showPosts( List<String> labels, List<String> details){

        TextView noPostsText = findViewById(R.id.noPostsText);
        noPostsText.setVisibility(labels.isEmpty() ? View.VISIBLE : View.GONE);

        // rows are read only, the movie page is where reviews get edited or deleted
        RecyclerView myPostsView = findViewById(R.id.myPostsView);
        myPostsView.setAdapter(new TextRowAdapter(labels, details, null, null));

    }

}
