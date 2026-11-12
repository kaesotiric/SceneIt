package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.account.dto.AccountInfo;

import java.util.List;

public class MovieGridActivity extends AppCompatActivity {
    //TODO: THIS WOULD NEED TO BE REFACTORED SINCE WE CAN'T PULL ALL MOVIES NOW
    //TODO: YOU'D HAVE TO GET THEM BY CATEGORY

    //android calls this once, when the screen is first built.
    @Deprecated
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout
//
//        //ask the composition root for the movie service, never create stubs here.
//        List<SceneItMovie> sceneItMovies = Services.getMovieService().getAllMovies();
//
//        //find the grid in the layout by its id.
//        GridView movieGrid = findViewById(R.id.movieGrid);
//
//        // the adapter turns each movie into a cell, the grid shows them.
//        movieGrid.setAdapter(new MovieGridAdapter(this, sceneItMovies));
//
//        //tapping a poster opens its detailed screen, and passes which movie was tapped
//        movieGrid.setOnItemClickListener((parent, view, position, id) -> {
//            Intent intent = new Intent(this,MovieDetailsActivity.class);
//            intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, sceneItMovies.get(position).getMovieId());
//            startActivity(intent);
//        });
//    }


    // android calls this everytime the grid screen comes back to the front, like after sign-in,
    // creating an account or pressing back .
    @Override
    protected void onResume() {
        super.onResume();
        updateAccountRow();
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
            //if the user is logged in, greet them by their nickname, and the logout button is displayed.
            // the button logs user out and flips back to sign in button.
            greetingText.setText(getString(R.string.greeting, account.getNickname()));
            accountButton.setText(R.string.log_out);
            accountButton.setOnClickListener(v -> {
                Services.getAccountService(getApplicationContext()).logout();
                updateAccountRow();
            });
        }
    }
}
