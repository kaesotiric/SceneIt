package com.example.sceneit.presentation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.MovieGenre;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;

import java.util.ArrayList;
import java.util.List;


// the genre questionnaire that every new account fills in, and the recommendations are based on it.
public class QuestionnaireActivity extends AppCompatActivity {

    // fewer liked genres than this amount would give popular movies instead of personal picks
    private static final int MIN_LIKED_GENRES = 2;

    // all 3 lists have the same order, so position i is the same in each.
    private final List<MovieGenre> genres = new ArrayList<>();
    private final List<CheckBox> likedBoxes = new ArrayList<>();
    private final List<CheckBox> dislikedBoxes = new ArrayList<>();

    private UserQuestionnaireService questionnaireService;
    private long accountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire);

        // preferences belong to an account, so close the screen if nobody is logged in
        if (Services.getSessionManager().getCurrentAccount() == null) {
            finish();
            return;
        }

        accountId = Services.getSessionManager().getCurrentAccount().getId();
        questionnaireService = Services.getQuestionnaireService(this);

        genres.addAll(questionnaireService.getAvailableGenres());
        addGenreBoxes();
        tickSavedAnswers();

        Button saveButton = findViewById(R.id.saveTasteButton);
        saveButton.setOnClickListener(v -> save());

        // a new account has to answer before using the app, so back does nothing until they save.
        if (!questionnaireService.hasCompletedQuestionnaire(accountId)) {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    Toast.makeText(QuestionnaireActivity.this, R.string.taste_need_two, Toast.LENGTH_SHORT).show();
                }
            });
        }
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


    // saves the ticked genres,  the 1st time creates the questionnaire and after that, updates it.
    private void save() {
        List<Long> likedIds = checkedIds(likedBoxes);
        List<Long> dislikedIds = checkedIds(dislikedBoxes);

        if (likedIds.size() < MIN_LIKED_GENRES) {
            Toast.makeText(this, R.string.taste_need_two, Toast.LENGTH_SHORT).show();
            return;
        }

        //only genres are asked, so actors, directors and movies stay empty.
        UserQuestionnaire questionnaire = new UserQuestionnaire(accountId, likedIds, List.of(),
                List.of(), List.of(), dislikedIds);

        try {
            if (questionnaireService.hasCompletedQuestionnaire(accountId)) {
                questionnaireService.updateQuestionnaire(questionnaire);
            } else {
                questionnaireService.submitQuestionnaire(questionnaire);
            }

            Toast.makeText(this, R.string.taste_saved, Toast.LENGTH_SHORT).show();
            finish();
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.taste_save_error, Toast.LENGTH_LONG).show();
        }
    }

    // when editing preferences, tick the answers saved last time so the user only changes what they want
    private void tickSavedAnswers() {
        UserQuestionnaire saved = questionnaireService.getQuestionnaire(accountId);
        if (saved == null) {
            return;
        }
        for (int i = 0; i < genres.size(); i++) {
            long genreId = genres.get(i).getId();
            likedBoxes.get(i).setChecked(saved.getFavouriteGenreIds().contains(genreId));
            dislikedBoxes.get(i).setChecked(saved.getDislikedGenreIds().contains(genreId));
        }
    }

    // turns the ticked boxes of one list into genre ids.
    private List<Long> checkedIds(List<CheckBox> boxes) {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < boxes.size(); i++) {
            if (boxes.get(i).isChecked()) {
                ids.add(genres.get(i).getId());
            }
        }
        return ids;
    }

    // open this screen if the signed-in account hasn't answered yet, used right after signed it and sign up.
    public static void openIfNotAnswered(Context context) {
        long accountId = Services.getSessionManager().getCurrentAccount().getId();
        if (!Services.getQuestionnaireService(context).hasCompletedQuestionnaire(accountId)) {
            context.startActivity(new Intent(context, QuestionnaireActivity.class));
        }
    }


}
