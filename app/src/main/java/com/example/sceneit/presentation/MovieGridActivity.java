package com.example.sceneit.presentation;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;

public class MovieGridActivity extends AppCompatActivity {

    //android calls this when the screen is built
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_grid); // loading the activity_movie_grid.xml layout
    }

}
