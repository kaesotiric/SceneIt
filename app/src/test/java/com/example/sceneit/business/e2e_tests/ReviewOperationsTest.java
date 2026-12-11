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
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static org.mockito.Mockito.when;

import static com.example.sceneit.presentation.CreateReviewActivity.EXTRA_MOVIE_ID;
import static com.example.sceneit.presentation.MovieDetailsActivity.EXTRA_POSTER_URL;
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

import android.view.View;
import android.widget.RatingBar;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.presentation.CreateReviewActivity;
import com.example.sceneit.presentation.MovieDetailsActivity;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.movie.MovieService;
import com.example.sceneit.persistence.dto.ReviewDetails;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.presentation.SignInActivity;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.time.Clock;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class ReviewOperationsTest
{
    private ReviewService reviewService;
    private Context context;
    private SessionManager manager;

    @Before
    public void setup(){
        context = getApplicationContext();
        Intents.init();
        Services.resetServices();
        ReviewPersistence reviewPersistence = mock(ReviewPersistence.class);
        LikePersistence likePersistence = mock(LikePersistence.class);
        Clock clock = Clock.systemUTC();

        manager = new SessionManager();
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));

        // Creates sample review for The Godfather
        ReviewDetails review = new ReviewDetails(1L, 1L, "testman2", 238L,
                Instant.now(), null, 3, "It insists upon itself",
                0, 0, null, false);

        // Mocks persistence to return the existing review
        when(reviewPersistence.getReviewsByMovieID(238L, 1L)).thenReturn(List.of(review));

        this.reviewService = new ReviewService(reviewPersistence, likePersistence, clock, manager);
        Services.setReviewService(reviewService);

        // Mocks movie details to avoid tmdb calls
        MovieService movieService = mock(MovieService.class);
        SceneItMovie movie = mock(SceneItMovie.class);
        SceneItMovie fightClub = mock(SceneItMovie.class);

        when(movie.getTitle()).thenReturn("The Godfather");
        when(movie.getPlotSummary()).thenReturn("A crime movie");
        when(movie.getDuration()).thenReturn(Duration.ofMinutes(175));

        when(movieService.getMovieById(238L)).thenReturn(movie);
        when(movieService.getDirectorsByMovieId(238L)).thenReturn(List.of());
        when(movieService.getGenreByMovieId(238L)).thenReturn(List.of());
        when(movieService.getActorsByMovieId(238L)).thenReturn(List.of());

        when(fightClub.getTitle()).thenReturn("Fight Club");
        when(fightClub.getPlotSummary()).thenReturn("A movie about an underground fight club");
        when(fightClub.getDuration()).thenReturn(Duration.ofMinutes(139));

        when(movieService.getMovieById(550L)).thenReturn(fightClub);
        when(movieService.getDirectorsByMovieId(550L)).thenReturn(List.of());
        when(movieService.getGenreByMovieId(550L)).thenReturn(List.of());
        when(movieService.getActorsByMovieId(550L)).thenReturn(List.of());

        Services.setMovieService(movieService);
    }

    @After
    public void destroy(){
        Services.resetServices();
        Intents.release();
    }

    @Test
    public void movieDetailsReviews_reviewButton_bringsToCreateReviewActivity(){
        Intent intent = new Intent(context, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, 550L);
        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)){
            // Checks that the create review button is shown
            onView(withId(R.id.createReview))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()))
                    .perform(click());

            // Checks that the create review activity opens
            intended(hasComponent(CreateReviewActivity.class.getName()));
        }
    }

    @Test
    public void movieDetailsReviews_shouldDisplayReviews(){

        // The Godfather
        Intent intent = new Intent(context, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, 238L);
        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            // Checks that the existing review is shown
            onView(withText("It insists upon itself"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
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

        try (ActivityScenario<CreateReviewActivity> scenario = ActivityScenario.launch(intent)) {

            //First, check for the information
            onView(withText("Your Rating")).check(matches(isDisplayed()));
            onView(withId(R.id.ratingBar)).check(matches(isDisplayed()));
            onView(withId(R.id.etReviewContent)).check(matches(isDisplayed()));

            // Sets rating but leaves review content empty
            onView(withId(R.id.ratingBar))
                    .perform(setRating(4.0f))
                    .check(matches(withRating(4.0f)));

            // Attempts to submit invalid review
            onView(withId(R.id.btnSubmitReview)).perform(closeSoftKeyboard(), click());

            // Checks that user remains on review screen
            onView(withId(R.id.etReviewContent)).check(matches(isDisplayed()));

            // Checks that invalid review was never saved
            verify(reviewService.getReviewPersistence(), never())
                    .addReview(any(Review.class));
        }
    }

    @Test
    public void createReviewActivity_notSignedIn_shouldBringToSignin(){
        manager.endSession(); //Log the user out manually

        //Enter details activity where we would attempt to write a review
        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);
        intent.putExtra(EXTRA_POSTER_URL, "example.url");

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent))
        {
            //Is the buttonwe seek there?
            onView(withId(R.id.createReview)).check(matches(isDisplayed()));

            //Click on it
            onView(withId(R.id.createReview)).perform(click());

            //Should now be in sign in
            intended(hasComponent(SignInActivity.class.getName()));
        }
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
