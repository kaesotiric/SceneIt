package com.example.sceneit.business.e2e_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.sceneit.R;
import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.presentation.CreateAccountActivity;
import com.example.sceneit.presentation.MovieGridActivity;
import com.example.sceneit.presentation.SignInActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class CreateAccountAndSignInTests
{
    private SessionManager sessionManager;

    @Rule
    public ActivityScenarioRule<SignInActivity> activityRule =
            new ActivityScenarioRule<>(SignInActivity.class);

    @Before
    public void setup(){
        Intents.init();
        Context c = getApplicationContext();
        AccountPersistence accountPersistence = new AccountPersistenceReal(c);
        PasswordEncoder encoder = new PasswordEncoder();
        String hash = encoder.encode("password123");
        accountPersistence.insert(new Account(1L, "bobbert", "bobboy7", hash));
        this.sessionManager = new SessionManager();
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void createNewAccountButton_validInput_shouldWork(){
        //Because of how Espresso and Robolectric work, we cannot actually transport between activity
        //Through Espresso's click(), so we have to manually launch the activity and make smaller tests for each instead
        ActivityScenario.launch(CreateAccountActivity.class);

        //Enter information
        try{
            onView(withId(R.id.createUsernameInput)).perform(typeText("test"));
            onView(withId(R.id.createNicknameInput)).perform(typeText("TesterMcTestFace"));
            onView(withId(R.id.createPasswordInput)).perform(typeText("pass123"));
            onView(withId(R.id.createAccountButton)).perform(click());
        }
        catch(AccountValidationException e)
        {
            //Reaching this means the credentials are not appropriate
            fail();
        }
    }

    @Test
    public void createNewAccount_invalidUsernameInput_shouldShowError(){
        ActivityScenario.launch(CreateAccountActivity.class);

        //For each field, make sure each error shows up

        //Username + illegal char
        //-------------------------
        //Enter information
        onView(withId(R.id.createUsernameInput)).perform(typeText(";;;;"));
        onView(withId(R.id.createNicknameInput)).perform(typeText("nickname"));
        onView(withId(R.id.createPasswordInput)).perform(typeText("password"));
        onView(withId(R.id.createAccountButton)).perform(click());

        //Check for the error
        onView(withId(R.id.createUsernameInput)).check(matches(hasErrorText("Username cannot contain ;.")));
    }

    @Test
    public void createNewAccount_invalidNicknameInput_shouldShowError(){
        ActivityScenario.launch(CreateAccountActivity.class);

        //Nickname + Illegal cahr
        //-------------------------
        //Enter information
        onView(withId(R.id.createUsernameInput)).perform(typeText("username"));
        onView(withId(R.id.createNicknameInput)).perform(typeText(",,,,,"));
        onView(withId(R.id.createPasswordInput)).perform(typeText("password"));
        onView(withId(R.id.createAccountButton)).perform(click());

        //Check for the error
        onView(withId(R.id.createNicknameInput)).check(matches(hasErrorText("Nickname cannot contain ,.")));
    }

    @Test
    public void createNewAccount_invalidPasswordInput_shouldShowError(){
        ActivityScenario.launch(CreateAccountActivity.class);

        //Enter information
        onView(withId(R.id.createUsernameInput)).perform(typeText("username"));
        onView(withId(R.id.createNicknameInput)).perform(typeText("nickname"));
        onView(withId(R.id.createPasswordInput)).perform(typeText("p@ssword123"));
        onView(withId(R.id.createAccountButton)).perform(click());

        //Check for the error
        onView(withId(R.id.createPasswordInput)).check(matches(hasErrorText("Password cannot contain @.")));
    }

    @Test
    public void signin_existingAccount_shouldWork(){
        try{
            //Attempt to sign into the account we created earlier
            onView(withId(R.id.usernameInput)).perform(typeText("bobbert"), closeSoftKeyboard());
            onView(withId(R.id.passwordInput)).perform(typeText("password123"), closeSoftKeyboard());
            onView(withId(R.id.signInButton)).perform(click());
        }
        catch(AccountValidationException e)
        {
            //Reaching this means the credentials are not appropriate
            fail();
        }
    }

    @Test
    public void signin_nonExistingAccount_shouldFail(){
       //Attempt to sign into the account we created earlier
        onView(withId(R.id.usernameInput)).perform(typeText("newUser"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput)).perform(typeText("password321"), closeSoftKeyboard());
        onView(withId(R.id.signInButton)).perform(click());

        //Check for the error
        onView(withId(R.id.signInError)).check(matches(isDisplayed()));
        onView(withText("Incorrect username or password")).check(matches(isDisplayed()));
    }

    @Test
    public void signIn_createAccount_buttonBringsToNewActivity(){
        //Upon pressing the Create Account Button, we should be in the new activity
        onView(withId(R.id.openCreateAccountButton)).perform(click());

        //Make sure this bring us to the Create Account Activity
        intended(hasComponent(CreateAccountActivity.class.getName()));
    }

    @Test
    public void mainPage_accountButton_bringsToSignInPage_ifNotLoggedIn(){
        assertNull(sessionManager.getCurrentAccount()); //Assert no account is signed in first
        ActivityScenario.launch(MovieGridActivity.class);

        //Click the button
        onView(withId(R.id.accountButton)).perform(click());

        //Make sure we are in the new activity
        intended(hasComponent(SignInActivity.class.getName()));
    }
}
