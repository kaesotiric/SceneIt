package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.services.account.dto.LoginRequest;

public class SignInActivity extends AppCompatActivity {
    //this gets called when the screen is built

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        // find the views from the layout by their ids.
        EditText usernameInput = findViewById(R.id.usernameInput);
        EditText passwordInput = findViewById(R.id.passwordInput);
        TextView signInError = findViewById(R.id.signInError);
        Button signInButton = findViewById(R.id.signInButton);

        // runs everytime the button is tapped.
        signInButton.setOnClickListener(v->{
            //reads what the user typed
            String username = usernameInput.getText().toString();
            String password = passwordInput.getText().toString();

            // clear the old error from the last attempt
            signInError.setVisibility(View.GONE);

            try{
                // the service check the input and the password, and starts the session.
                Services.getAccountService(getApplicationContext()).login(new LoginRequest(username, password));
                // accounts never answered the questionnaire answers it first, then goes back to the grid
                QuestionnaireActivity.openIfNotAnswered(this);
                finish();
            } catch (AccountValidationException e){
                // if a rule was broken, show the message on the box that broke it
                if(e.getField() == AccountValidationException.Field.USERNAME){
                    usernameInput.setError(e.getMessage());
                }else{
                    passwordInput.setError(e.getMessage());
                }
            } catch (AuthenticationException e){
                // if wrong username or password, show message
                signInError.setText(e.getMessage());
                signInError.setVisibility(View.VISIBLE);
            }
        });

        //opens the create account screen on top of the sign in
        Button openCreateAccountButton = findViewById(R.id.openCreateAccountButton);
        openCreateAccountButton.setOnClickListener(v-> {
            startActivity(new Intent(this, CreateAccountActivity.class));
            //Goes back to screen user was on
            finish();});
    }

}
