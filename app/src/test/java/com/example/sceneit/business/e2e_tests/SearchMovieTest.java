package com.example.sceneit.business.e2e_tests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressImeActionButton;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.hamcrest.Matchers.allOf;

import android.widget.EditText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.presentation.MovieGridActivity;
import com.example.sceneit.presentation.MovieSearchActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class SearchMovieTest
{
    @Before
    public void setup(){
        Intents.init();
        SessionManager manager = new SessionManager();
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void homePage_useSearchBar_bringsToActivity(){
        ActivityScenario.launch(MovieGridActivity.class);

        onView(withId(R.id.searchView)).perform(click());
        onView(allOf(isDescendantOfA(withId(R.id.searchView)),
                isAssignableFrom(EditText.class))).perform(typeText("Fight Club"), pressImeActionButton());
        intended(hasComponent(MovieSearchActivity.class.getName()));
    }

}
