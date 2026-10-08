package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;


//Testing activity
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button loginButton = findViewById(R.id.testingButton);
        loginButton.setOnClickListener(v -> {
            Toast.makeText(this, "button test works lol", Toast.LENGTH_SHORT).show();
        });
    }
}
