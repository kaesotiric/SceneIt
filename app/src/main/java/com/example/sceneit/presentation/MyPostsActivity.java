package com.example.sceneit.presentation;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;

// lists every review and reply of the sign-in user
public class MyPostsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        // since posts belongs to an account, close the screen if the user is not logged in.
        if (Services.getSessionManager().getCurrentAccount() == null) {
            finish();
        }
    }
}
