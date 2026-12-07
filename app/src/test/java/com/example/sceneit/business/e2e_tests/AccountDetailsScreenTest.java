package com.example.sceneit.business.e2e_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static net.bytebuddy.implementation.bind.annotation.IgnoreForBinding.Verifier.check;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.presentation.AccountActivity;
import com.example.sceneit.presentation.CreateAccountActivity;
import com.example.sceneit.presentation.MovieGridActivity;
import com.example.sceneit.presentation.SignInActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class AccountDetailsScreenTest
{
    private SessionManager sessionManager;

    @Before
    public void setup(){
        Intents.init();

        //Set up required objects
        Context c = getApplicationContext();
        AccountPersistence accountPersistence = new AccountPersistenceReal(c);
        PasswordEncoder encoder = new PasswordEncoder();
        String hash = encoder.encode("password123");
        accountPersistence.insert(new Account(1L, "bobbert", "bobboy7", hash));
        sessionManager = new SessionManager();

        //Simulate logging in
        this.sessionManager.startSession(new AccountInfo(1L, "bobbert", "bobboy7"));
        Services.setSessionManager(this.sessionManager);
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void homeScreen_accountButtonGoesToAccountPage_ifLoggedIn(){
        //Try to access the account screen
        //Since we are logged in, it should work!
        ActivityScenario.launch(MovieGridActivity.class);
        onView(withId(R.id.accountButton)).perform(click());
        intended(hasComponent(AccountActivity.class.getName()));
    }

    @Test
    public void accountActivity_displaysCorrectButtonsAndInfo(){
        ActivityScenario.launch(AccountActivity.class);

        onView(withId(R.id.createListButton)).check(matches(isDisplayed()));
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
        onView(withId(R.id.accountUsername)).check(matches(isDisplayed()));
        onView(withId(R.id.accountNickname)).check(matches(isDisplayed()));
    }

    //This should be the last test, just in case so we don't have to set everything back up
    @Test
    public void accountActivity_logoutButton_shouldWork(){
        ActivityScenario.launch(AccountActivity.class);

        onView(withId(R.id.logoutButton)).check(matches(isDisplayed())).perform(click());
        assertNull(sessionManager.getCurrentAccount());
    }
}
