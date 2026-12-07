package com.example.sceneit.business.e2e_tests;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.annotation.SuppressLint;
import android.content.Context;

import com.example.sceneit.R;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.persistence.reals.MovieListPersistenceReal;
import com.example.sceneit.presentation.AccountActivity;
import com.example.sceneit.presentation.MovieGridActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class UsingListOperationsTest
{
    private SessionManager sessionManager;
    private ListService listService;
    private AccountService accountService;
    private String hash;

    //Set the entry point for user behaviour in our app
    @Rule
    public ActivityScenarioRule<AccountActivity> activityRule =
            new ActivityScenarioRule<>(AccountActivity.class);

    @Before
    public void setup(){
        Context c = getApplicationContext();
        PasswordEncoder encoder = new PasswordEncoder();
        this.sessionManager = new SessionManager();
        MovieListPersistenceReal realList = new MovieListPersistenceReal(c);
        this.listService = new ListService(realList, sessionManager);
        AccountPersistenceReal realAccount = new AccountPersistenceReal(c);
        this.accountService = new AccountService(realAccount, encoder, sessionManager, listService);

        //Add a new user, so that we can simulate signing in
        String pass = "pass123";
        //Make sure the password stored is the encoded version
        hash = encoder.encode(pass);
        realAccount.insert(new Account(1L, "test", "tester", hash));
        sessionManager.startSession(new AccountInfo(1L, "test", "tester"));
    }

    @SuppressLint("CheckResult")
    @Test
    public void user_createsValidList_shouldWork() {
        //Attempt to create a list named test list
        onView(withId(R.id.createListButton)).perform(click());
        //onView(withId(R.id.newListName)).perform(typeText("test"), closeSoftKeyboard());
    }

    @Test
    public void user_addMovieToLists_shouldWork(){

    }
}
