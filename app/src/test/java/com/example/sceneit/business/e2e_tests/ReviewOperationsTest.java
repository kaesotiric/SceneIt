package com.example.sceneit.business.e2e_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.sceneit.presentation.CreateReviewActivity.EXTRA_MOVIE_ID;
import static com.example.sceneit.presentation.CreateReviewActivity.EXTRA_REVIEW_ID;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.BoundedMatcher;
import androidx.test.espresso.matcher.ViewMatchers;

import android.media.Rating;
import android.view.View;
import android.widget.RatingBar;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.persistence.reals.ReviewPersistenceReal;
import com.example.sceneit.presentation.CreateReviewActivity;
import com.example.sceneit.presentation.ListMoviesActivity;
import com.example.sceneit.presentation.MovieDetailsActivity;
import com.example.sceneit.presentation.MovieDetailsReviews;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.Clock;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class ReviewOperationsTest
{
    private MovieDetailsActivity activity;
    private long movieId;
    private ReviewService reviewService;
    private Context context;

    @Before
    public void setup(){
        context = getApplicationContext();
        Intents.init();
        ReviewPersistence reviewPersistence = mock(ReviewPersistenceReal.class);
        Clock clock = mock(Clock.class);
        SessionManager manager = new SessionManager();
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));
        //238 is The Godfather
        reviewPersistence.addReview(new Review(1L, 1L, 238L, clock.instant(), clock.instant(), Rating.RATING_3_STARS, "It insists upon itself"));
        this.reviewService = new ReviewService(reviewPersistence, clock, manager);
        Services.setReviewService(reviewService);
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void movieDetailsReviews_reviewButton_bringsToCreateReviewActivity(){
        try (ActivityScenario<MovieDetailsActivity> scenario =
                     ActivityScenario.launch(MovieDetailsActivity.class)) {

            scenario.onActivity(activity -> {
                MovieDetailsReviews reviewsHelper = new MovieDetailsReviews(activity, 550L);
                reviewsHelper.loadReviews();
            });

            //Now assert the button is both shown and will bring the activity
            onView(withId(R.id.createReview)).check(matches(isDisplayed()));
            onView(withId(R.id.createReview)).perform(click());
            intended(hasComponent(CreateReviewActivity.class.getName()));
        }
    }

    @Test
    public void movieDetailsReviews_shouldDisplayReviews(){
        try (ActivityScenario<MovieDetailsActivity> scenario =
                     ActivityScenario.launch(MovieDetailsActivity.class)) {

            onView(withId(R.id.reviewGrid)).check(matches(isDisplayed()));

            scenario.onActivity(activity -> {
                MovieDetailsReviews reviewsHelper = new MovieDetailsReviews(activity, 238L);
                reviewsHelper.loadReviews();
            });

            //Now assert the review(s) is/are shown

        }
    }

    @Test
    public void createReviewActivity_validInput_shouldWork(){
        Intent intent = new Intent(context, CreateReviewActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<CreateReviewActivity> scenario = ActivityScenario.launch(intent)) {

            //First, check for the information
            onView(withText("Your Rating")).check(matches(isDisplayed()));
            onView(withId(R.id.ratingBar)).check(matches(isDisplayed()));
            onView(withId(R.id.etReviewContent)).check(matches(isDisplayed()));
            try{
                //Now submit a review
                onView(withId(R.id.etReviewContent)).perform(typeText("I like this movie"));
                onView(withId(R.id.ratingBar)).perform(setRating(3.0f)).check(matches(withRating(3.0f)));
                onView(withId(R.id.btnSubmitReview)).perform(click());
            }
            catch(ReviewValidationException e)
            {
                fail();
            }
        }
    }

    @Test
    public void createReviewActivity_invalidInput_shouldFail(){
        Intent intent = new Intent(context, CreateReviewActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);
        intent.putExtra(EXTRA_REVIEW_ID, 1L);

        try (ActivityScenario<ListMoviesActivity> scenario = ActivityScenario.launch(intent)) {

            //First, check for the information
            onView(withText("Your Rating")).check(matches(isDisplayed()));
            onView(withId(R.id.ratingBar)).check(matches(isDisplayed()));
            onView(withId(R.id.etReviewContent)).check(matches(isDisplayed()));

            try{
                //Now submit a completely empty review
                //This SHOULD throw an error
                onView(withId(R.id.ratingBar)).perform(setRating(4.0f)).check(matches(withRating(4.0f)));
                onView(withId(R.id.btnSubmitReview)).perform(click());

                //This is not a valid review; should fail
                fail();
            }catch(Exception e)
            {
                onView(withText(e.getMessage())).check(matches(isDisplayed()));
            }
        }
    }

    @Test
    public void createReviewActivity_notSignedIn_shouldBringToSignin(){

    }

    //Needed to change the rating from testing
    private static ViewAction setRating(final float rating) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(RatingBar.class);
            }

            @Override
            public String getDescription() {
                return "Set RatingBar rating to " + rating;
            }

            @Override
            public void perform(UiController uiController, View view) {
                RatingBar ratingBar = (RatingBar) view;
                ratingBar.setRating(rating);
            }
        };
    }

    //Validates the rating bar view
    private static Matcher<View> withRating(final float expectedRating) {
        return new BoundedMatcher<>(RatingBar.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("with rating: " + expectedRating);
            }

            @Override
            protected boolean matchesSafely(RatingBar ratingBar) {
                return ratingBar.getRating() == expectedRating;
            }
        };
    }
}
