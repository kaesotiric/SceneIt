package com.example.sceneit.business.e2e_tests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;
import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.presentation.MovieGridActivity;
import com.example.sceneit.presentation.QuestionnaireActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
public class MovieQuestionnaireTest {
    private Context context;
    private long accountId;

    /*
     * We needed to make an initial questionnaire for the test acc before launching the homepage since
     * new accs have no saved preferences and they wont be able to access, which causes forYouSection to be hidden
     * along w the Edit Preferences button. Since Espresso cannot click hidden views,
     * the acc needs an existing questionnaire to simulate a user who has already
     * completed the mandatory questionnaire during account creation
     */
    @Before
    public void setup(){
        Intents.init();
        Services.resetServices();

        context = ApplicationProvider.getApplicationContext();

        SessionManager manager = new SessionManager();
        Services.setSessionManager(manager);

        // Creates a unique test acc in the db
        String username = "test" + UUID.randomUUID().toString().substring(0, 8);
        AccountService accountService = Services.getAccountService(context);
        AccountInfo account = accountService.createAccount(new CreateAccountRequest(username, "testman2", "TestPassword123!"));

        accountId = account.getId();

        // Mocks homepage rows to avoid tmdb calls
        HomeDiscoveryService homeService = mock(HomeDiscoveryService.class);
        when(homeService.getPopularMovies(1, 20)).thenReturn(Collections.emptyList());
        when(homeService.getNowPlayingMovies(1, 20)).thenReturn(Collections.emptyList());
        when(homeService.getUpcomingMovies(1, 20)).thenReturn(Collections.emptyList());
        Services.setHomeDiscoveryService(homeService);

        // Mocks discovery queue to avoid tmdb calls
        DiscoveryQueueService queueService = mock(DiscoveryQueueService.class);
        when(queueService.generateQueue(20)).thenReturn(Collections.emptyList());
        Services.setDiscoveryQueueService(queueService);
    }

    @After
    public void destroy(){
        Services.resetServices();

        // Deletes test db and all test data
        if (context != null){
            context.deleteDatabase("app.db");
        }
        Intents.release();
    }

    @Test
    public void movieGridActivity_questionnaireTab_bringsToActivity(){

        // Creates existing preferences for test acc
        UserQuestionnaire questionnaire = new UserQuestionnaire(accountId,
                List.of(28L, 35L), List.of(), List.of(), List.of(), List.of(27L));

        Services.getQuestionnaireService(context).submitQuestionnaire(questionnaire);

        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {
            // Clicks edit preferences button
            onView(withId(R.id.changeTasteButton))
                    .check(matches(isDisplayed()))
                    .perform(click());
            intended(hasComponent(QuestionnaireActivity.class.getName()));
        }
    }

    @Test
    public void movieQuestionnaire_shouldBeAbleToFillOut(){

        // Checks that acc has no existing questionnaire
        assertFalse(Services.getQuestionnaireService(context).hasCompletedQuestionnaire(accountId));

        try (ActivityScenario<QuestionnaireActivity> scenario = ActivityScenario.launch(QuestionnaireActivity.class)) {
            // Selects Action and Comedy as fav genres
            onView(allOf(withText("Action"),
                    isDescendantOfA(withId(R.id.likedGenres))))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            onView(allOf(withText("Comedy"),
                    isDescendantOfA(withId(R.id.likedGenres))))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            // Selects Horror as a disliked genre
            onView(allOf(withText("Horror"),
                    isDescendantOfA(withId(R.id.dislikedGenres))))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            // Saves questionnaire
            onView(withId(R.id.saveTasteButton)).perform(scrollTo(), click());

            // Checks successful save message
            assertEquals(context.getString(R.string.taste_saved), ShadowToast.getTextOfLatestToast());

            // Retrieves saved questionnaire from db
            UserQuestionnaire saved = Services.getQuestionnaireService(context).getQuestionnaire(accountId);

            // Checks saved preferences
            assertNotNull("Questionnaire was not saved", saved);
            assertEquals(accountId, saved.getAccountId());
            assertEquals(Set.of(28L, 35L), new HashSet<>(saved.getFavouriteGenreIds()));
            assertEquals(Set.of(27L), new HashSet<>(saved.getDislikedGenreIds()));
        }
    }
}