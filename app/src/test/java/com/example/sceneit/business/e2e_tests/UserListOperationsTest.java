package com.example.sceneit.business.e2e_tests;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.sceneit.presentation.ListMoviesActivity.EXTRA_IS_CUSTOM;
import static com.example.sceneit.presentation.ListMoviesActivity.EXTRA_LIST_ID;
import static com.example.sceneit.presentation.ListMoviesActivity.EXTRA_LIST_NAME;
import static com.example.sceneit.presentation.MovieDetailsActivity.EXTRA_MOVIE_ID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.reals.MovieListPersistenceReal;
import com.example.sceneit.presentation.AccountActivity;
import com.example.sceneit.presentation.ListMoviesActivity;
import com.example.sceneit.presentation.MovieDetailsActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class UserListOperationsTest
{
    private ListService listService;
    private Context c;
    private long favouritesListId;
    private long wishListId;
    private long watchedListId;

    @Before
    public void setup(){
        Intents.init();
        c = getApplicationContext();
        MovieListPersistenceReal listPersistenceReal = new MovieListPersistenceReal(c);
        SessionManager manager = new SessionManager();
        listService = new ListService(listPersistenceReal, manager);
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));
        Services.setListService(listService);
        listService.createMainLists(1L);
        favouritesListId = listService.getListsByAccountId(1L).get(0).getListId(); //This is the Favourites list
        wishListId = listService.getListsByAccountId(1L).get(1).getListId(); //This is the Wishlist
        watchedListId = listService.getListsByAccountId(1L).get(2).getListId(); //This is the Watched list
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void user_createsValidList_shouldWork() {
        ActivityScenario.launch(AccountActivity.class);

        onView(withId(R.id.newListName)).perform(typeText("test list"));
        onView(withId(R.id.createListButton)).perform(click());

        List<UserList> lists = listService.getListsByAccountId(1L);
        assertEquals(4, lists.size());
        boolean check = false;

        //Check to make sure one of them is the list we made
        for(int i = 0; i < lists.size() && !check; i++){
            String name = lists.get(i).getListName();
            if(name.equals("test list"))
            {
                check = true;
            }
        }
        assertTrue(check);
    }



    @Test
    public void user_deleteList_shouldWork(){
        //Need to pretend we entered this screen through a custom list
        long listId = listService.createCustomList("test2").getListId();

        Intent intent = new Intent(c, ListMoviesActivity.class);
        intent.putExtra(EXTRA_LIST_ID, listId);
        intent.putExtra(EXTRA_LIST_NAME, "test2");
        intent.putExtra(EXTRA_IS_CUSTOM, true);

        try (ActivityScenario<ListMoviesActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.listTitle)).check(matches(withText("test2")));

            //Press the button, which brings us to the confirmation. Assert we can click both
            onView(withId(R.id.deleteListButton)).check(matches(isDisplayed())).perform(click());

            //Confirmation screen
            //Check to make it is asking for the list we expect, and that both options are available
            onView(withText("Delete test2?"))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText("Delete list"))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(android.R.string.cancel))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));

            //Now press delete
            onView(withText("Delete list"))
                    .inRoot(isDialog())
                    .perform(click());

            //Confirm we were successful
            List<UserList> lists = listService.getListsByAccountId(1L);
            assert(lists.size() == 3);
        }
    }

    @Test
    public void user_deleteList_cancelButton_shouldNotDelete(){
        //Need to pretend we entered this screen through a custom list
        long listId = listService.createCustomList("test4").getListId();

        Intent intent = new Intent(c, ListMoviesActivity.class);
        intent.putExtra(EXTRA_LIST_ID, listId);
        intent.putExtra(EXTRA_LIST_NAME, "test4");
        intent.putExtra(EXTRA_IS_CUSTOM, true);

        try (ActivityScenario<ListMoviesActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.listTitle)).check(matches(withText("test4")));

            //Press the button, which brings us to the confirmation. Assert we can click both
            onView(withId(R.id.deleteListButton)).check(matches(isDisplayed())).perform(click());

            //Confirmation screen
            //Check to make it is asking for the list we expect, and that both options are available
            onView(withText("Delete test4?"))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText("Delete list"))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(android.R.string.cancel))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));

            //Now press cancel
            onView(withText(android.R.string.cancel))
                    .inRoot(isDialog())
                    .perform(click());

            //Confirm no list was deleted
            List<UserList> lists = listService.getListsByAccountId(1L);
            assert(lists.size() == 4);
        }
    }

    @Test
    public void user_renamesList_shouldWork(){
        long listId = listService.createCustomList("test2").getListId();

        Intent intent = new Intent(c, ListMoviesActivity.class);
        intent.putExtra(EXTRA_LIST_ID, listId);
        intent.putExtra(EXTRA_LIST_NAME, "test2");
        intent.putExtra(EXTRA_IS_CUSTOM, true);

        try (ActivityScenario<ListMoviesActivity> scenario = ActivityScenario.launch(intent)) {
            //Check the original is displayed
            onView(withId(R.id.listTitle)).check(matches(withText("test2")));

            //Try to rename
            onView(withId(R.id.renameListInput)).perform(typeText("test3"));
            onView(withId(R.id.renameListButton)).check(matches(isDisplayed())).perform(click());

            //Check if we were successful
            onView(withId(R.id.listTitle)).check(matches(withText("test3")));
        }
    }

    @Test
    public void user_addMovieToWishlist_shouldWork(){
        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.wishListButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is not added, it should be added to the list
            onView(withId(R.id.wishListButton)).perform(click());

            //Assert we were right, and the movie was indeed added
            assert(listService.getMovieIdsByListId(wishListId).size() == 1);
        }
    }

    @Test
    public void user_addMovieToFavouritesList_shouldWork(){
        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.favouritesButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is not added, it should be added to the list
            onView(withId(R.id.favouritesButton)).perform(click());

            //Assert we were right, and the movie was indeed added
            assert(listService.getMovieIdsByListId(favouritesListId).size() == 1);
        }
    }

    @Test
    public void user_addMovieToWatchedList_shouldWork(){
        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.watchedButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is not added, it should be added to the list
            onView(withId(R.id.watchedButton)).perform(click());

            //Assert we were right, and the movie was indeed added
            assert(listService.getMovieIdsByListId(watchedListId).size() == 1);
        }
    }

    @Test
    public void user_removeMovieFromFavouritesList_shouldWork(){
        //Add a movie to the favourites list first
        listService.addMovieToList(favouritesListId, 550L);

        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.favouritesButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is added already, it should be removed instead
            onView(withId(R.id.favouritesButton)).perform(click());

            //Assert we were right
            assert(listService.getMovieIdsByListId(favouritesListId).isEmpty());
        }
    }

    @Test
    public void user_removeMovieFromWishList_shouldWork(){
        //Add a movie to the wishlist list first
        listService.addMovieToList(wishListId, 550L);

        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.wishListButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is added already, it should be removed instead
            onView(withId(R.id.wishListButton)).perform(click());

            //Assert we were right
            assert(listService.getMovieIdsByListId(wishListId).isEmpty());
        }
    }

    @Test
    public void user_removeMovieFromWatchedList_shouldWork(){
        //Add a movie to the watched list first
        listService.addMovieToList(watchedListId, 550L);

        Intent intent = new Intent(getApplicationContext(), MovieDetailsActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, 550L);

        try (ActivityScenario<MovieDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            //assert that the button exists
            onView(withId(R.id.watchedButton)).check(matches(isDisplayed()));

            //Press the button. Since the move is added already, it should be removed instead
            onView(withId(R.id.watchedButton)).perform(click());

            //Assert we were right
            assert(listService.getMovieIdsByListId(watchedListId).isEmpty());
        }
    }
}
