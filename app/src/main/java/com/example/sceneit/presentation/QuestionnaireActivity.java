package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.MovieGenre;

import java.util.ArrayList;
import java.util.List;

// the genre questionnaire that every new account fills in, and the recommendations are based on it.
public class QuestionnaireActivity extends AppCompatActivity {

    // all 3 lists have the same order, so position i is the same in each.
    private final List<MovieGenre> genres = new ArrayList<>();
    private final List<CheckBox> likedBoxes = new ArrayList<>();
    private final List<CheckBox> dislikedBoxes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire);

        // preferences belong to an account, so close the screen if nobody is logged in
        if (Services.getSessionManager().getCurrentAccount() == null) {
            finish();
        }

        genres.addAll(Services.getQuestionnaireService(this).getAvailableGenres());
        addGenreBoxes();
    }


    // adds one checkbox per genre to each list.
    private void addGenreBoxes() {
        LinearLayout likedGenres = findViewById(R.id.likedGenres);
        LinearLayout dislikedGenres = findViewById(R.id.dislikedGenres);

        for (MovieGenre genre : genres) {
            CheckBox liked = new CheckBox(this);
            liked.setText(genre.getName());

            CheckBox disliked = new CheckBox(this);
            disliked.setText(genre.getName());

            // a genre can't be liked or disliked at the same time. so ticking one unticks the other.
            liked.setOnCheckedChangeListener((box, checked) -> {
                if (checked) {
                    disliked.setChecked(false);
                }
            });

            disliked.setOnCheckedChangeListener((box, checked) -> {
                if (checked) {
                    liked.setChecked(false);
                }
            });

            likedGenres.addView(liked);
            dislikedGenres.addView(disliked);
            likedBoxes.add(liked);
            dislikedBoxes.add(disliked);
        }
    }
}
