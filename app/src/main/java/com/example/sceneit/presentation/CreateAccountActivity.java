package com.example.sceneit.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;


public class CreateAccountActivity extends AppCompatActivity {
    // android calls this as well when the screen is built

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        //find the views from the layout by their ids
        EditText usernameInput = findViewById(R.id.createUsernameInput);
        EditText nicknameInput = findViewById(R.id.createNicknameInput);
        EditText passwordInput = findViewById(R.id.createPasswordInput);
        TextView createAccountError = findViewById(R.id.createAccountError);
        Button createAccountButton = findViewById(R.id.createAccountButton);

        //runs everytime the button is tapped
        createAccountButton.setOnClickListener(v->{
            //reads what the user typed
            String username = usernameInput.getText().toString();
            String nickname = nicknameInput.getText().toString();
            String password = passwordInput.getText().toString();

            //clear the old error from the last attempt
            createAccountError.setVisibility(View.GONE);

            try {
                //the service checks the rules, saves the account and signs it in
                Services.getAccountService(getApplicationContext()).createAccount(
                        new CreateAccountRequest(username, nickname, password));

                // a new account answers the questionnaire first, then lands on the screen the user was on
                QuestionnaireActivity.openIfNotAnswered(this);
                finish();

            }catch (AccountValidationException e){
                // if a rule was broken, display the message on the box that broke it
                if(e.getField() == AccountValidationException.Field.USERNAME){
                    usernameInput.setError(e.getMessage());
                }else if (e.getField() == AccountValidationException.Field.NICKNAME){
                    nicknameInput.setError(e.getMessage());
                }else{
                    passwordInput.setError(e.getMessage());
                }
            }catch (IllegalArgumentException e){
                // the service throws this when the username is already taken
                createAccountError.setText(e.getMessage());
                createAccountError.setVisibility(View.VISIBLE);
            }

        });


    }
}
