package com.example.sceneit.business.e2e_tests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.contrib.RecyclerViewActions.scrollToPosition;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Looper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.presentation.MovieGridActivity;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.presentation.MovieDetailsActivity;

import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.robolectric.Shadows.shadowOf;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") // Fixes the screen size of Robolectric to a standard size

public class DiscoveryQueueTest {
    private List<MoviePreview> recommendedMovies;
    private SessionManager manager;
    @Before
    public void setup(){
        Intents.init();
        Services.resetServices();

        manager = new SessionManager();
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));

        // Creates sample movies w/ null poster urls to avoid downloading images
        recommendedMovies = List.of(
                new MoviePreview(27205L, "Inception", "A movie about dreams", null, 8.8),
                new MoviePreview(157336L, "Interstellar", "A movie about space", null, 8.7),
                new MoviePreview(577922L, "Tenet", "A movie about time", null, 7.3)
        );

        // Mocks homepage rows to avoid tmdb calls
        HomeDiscoveryService homeService = mock(HomeDiscoveryService.class);
        when(homeService.getPopularMovies(1, 20)).thenReturn(Collections.emptyList());
        when(homeService.getNowPlayingMovies(1, 20)).thenReturn(Collections.emptyList());
        when(homeService.getUpcomingMovies(1, 20)).thenReturn(Collections.emptyList());
        Services.setHomeDiscoveryService(homeService);

        // Mocks discovery queue to return sample recommendations
        DiscoveryQueueService queueService = mock(DiscoveryQueueService.class);
        when(queueService.generateQueue(20)).thenReturn(recommendedMovies);
        Services.setDiscoveryQueueService(queueService);
    }

    @After
    public void destroy(){
        Services.resetServices();
        Intents.release();
    }

    @Test
    public void movieGridActivity_signedInUser_displaysDiscoveryQueue() throws InterruptedException{
        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {
            waitForDiscoveryQueue(scenario);

            // Checks that the For You section is visible
            onView(withId(R.id.forYouSection)).check(matches(isDisplayed()));

            // Checks that user can edit their pref
            onView(withId(R.id.changeTasteButton)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void movieGridActivity_signedOutUser_hidesDiscoveryQueue(){

        // Simulates a signed out user
        manager.endSession();

        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {
            // Checks that personalized recommendations are hidden
            onView(withId(R.id.forYouSection)).check(matches(not(isDisplayed())));
            onView(withId(R.id.changeTasteButton)).check(matches(not(isDisplayed())));
        }
    }

    @Test
    public void discoveryQueue_displaysCorrectInfo() throws InterruptedException{
        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {

            waitForDiscoveryQueue(scenario);

            // Checks that discovery queue is displayed
            onView(withId(R.id.forYouRow)).check(matches(isDisplayed()));
            // Checks that the 1st recommended movie is displayed
            onView(withId(R.id.forYouRow)).perform(scrollToPosition(0));
            onView(allOf(withText("Inception"),
                    isDescendantOfA(withId(R.id.forYouRow))))
                    .check(matches(isDisplayed()));

            // Checks that the 2nd recommended movie is displayed
            onView(withId(R.id.forYouRow)).perform(scrollToPosition(1));
            onView(allOf(withText("Interstellar"),
                    isDescendantOfA(withId(R.id.forYouRow))))
                    .check(matches(isDisplayed()));

            // Checks that the 3rd recommended movie is displayed
            onView(withId(R.id.forYouRow)).perform(scrollToPosition(2));
            onView(allOf(withText("Tenet"),
                    isDescendantOfA(withId(R.id.forYouRow))))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void discoveryQueue_clickMovie_bringsToDetailsActivity() throws InterruptedException{
        // Prevents movie details from making actual tmdb calls
        intending(hasComponent(MovieDetailsActivity.class.getName()))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, null));

        try (ActivityScenario<MovieGridActivity> scenario = ActivityScenario.launch(MovieGridActivity.class)) {

            waitForDiscoveryQueue(scenario);

            // Clicks first recommended movie
            onView(withId(R.id.forYouRow)).perform(actionOnItemAtPosition(0, click()));

            // Checks that correct activity and movie id are sent
            intended(allOf(
                    hasComponent(MovieDetailsActivity.class.getName()),
                    hasExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, 27205L)
            ));
        }
    }
    // Waits for discovery queue to finish loading on background thread
    private void waitForDiscoveryQueue(ActivityScenario<MovieGridActivity> scenario) throws InterruptedException{

        AtomicInteger itemCount = new AtomicInteger(0);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);

        while (itemCount.get() != recommendedMovies.size() && System.nanoTime() < deadline) {

            shadowOf(Looper.getMainLooper()).idle();

            scenario.onActivity(activity -> {
                RecyclerView row = activity.findViewById(R.id.forYouRow);
                if (row.getAdapter()!=null) {
                    itemCount.set(row.getAdapter().getItemCount());
                }
            });
            if (itemCount.get()!=recommendedMovies.size()){
                Thread.sleep(10);
            }
        }
        assertEquals("Discovery queue did not finish loading",
                recommendedMovies.size(), itemCount.get());
    }
}