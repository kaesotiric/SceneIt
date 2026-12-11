package com.example.sceneit.business.e2e_tests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.presentation.MovieGridActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class MovieGridActivityTest {
    private SessionManager sessionManager;
    @Before
    public void setup(){
        Intents.init();
        // Creates a fresh sesh manager for each test
        sessionManager = new SessionManager();
        Services.setSessionManager(sessionManager);
    }

    @After
    public void destroy(){
        Services.resetServices();
        Intents.release();
    }

    @Test
    public void homeScreen_elementsAreDisplayed() {
        // Needds to have try-catch
         ActivityScenario.launch(MovieGridActivity.class);

            //There are 5 main things on the front page:
            //The account button, the search bar, and the 3 major categories of movies on the front page
            onView(withId(R.id.accountButton)).check(matches(isDisplayed()));
            onView(withId(R.id.searchView)).check(matches(isDisplayed()));

            //Check for the text and not the rows since no movies will be displayed in the simulation for now
            onView(withText("Popular")).check(matches(isDisplayed()));
            onView(withText("Now Playing")).check(matches(isDisplayed()));
            onView(withText("Upcoming")).check(matches(isDisplayed()));
        }

    @Test
    public void rollTheFilm_loggedIn_shouldBeEnabled(){
        // Starts a session w a test acc
        sessionManager.startSession(new AccountInfo(1L, "test", "testman2"));
        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {
            // Checks that rtf is displayed and enabled
            onView(withId(R.id.rollTheFilmButton)).check(matches(isDisplayed()));
            onView(withId(R.id.rollTheFilmButton)).check(matches(isEnabled()));
        }
    }

    @Test
    public void rollTheFilm_loggedOut_shouldBeHidden(){
        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {
            // Checks that rtf is hidden w/o an active sesh
            onView(withId(R.id.rollTheFilmButton)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        }
    }
}
