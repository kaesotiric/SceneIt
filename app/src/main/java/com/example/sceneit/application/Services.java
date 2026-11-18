package com.example.sceneit.application;

import android.content.Context;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.HomeDiscoveryService;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.AccountPersistenceReal;
import com.example.sceneit.persistence.ReviewPersistenceReal;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MovieListPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.tmdbAPI.TmdbAndroidHttpClient;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import java.time.Clock;

import uk.co.conoregan.themoviedbapi.TmdbApi;

// the one place that creates services and selects stub vs real persistence
public class Services {
    private static MovieService movieService = null;
    private static SessionManager sessionManager = null;
    private static AccountService accountService = null;
    private static HomeDiscoveryService homeDiscoveryService = null;
    private static ReviewService reviewService = null;

    //creates the service the first time, then hands it to every screen the same one
    public static synchronized MovieService getMovieService(){
        if(movieService == null){
            //one of each stub, shared so movie service and movie stub use the same data
            TagPersistenceStub tags = new TagPersistenceStub();
            ActorPersistenceStub actors = new ActorPersistenceStub();
            DirectorPersistenceStub directors = new DirectorPersistenceStub();
            movieService = new MovieService(new MoviePersistenceStub(tags, actors, directors));
        }
        return movieService;
    }

    //one shared session, so every screen agrees on who's logged in
    public static synchronized SessionManager getSessionManager(){
        if(sessionManager == null){
            sessionManager = new SessionManager();
        }
        return sessionManager;
    }

    // account service uses the shared session, so a login is seen by every screen
    public static synchronized AccountService getAccountService(Context context){
        if(accountService == null){
            PasswordEncoder passwordEncoder = new PasswordEncoder();
            accountService = new AccountService(new AccountPersistenceReal(context.getApplicationContext()),
                    passwordEncoder, getSessionManager(), new ListService(new MovieListPersistenceStub(),
                    getSessionManager()));
        }
        return accountService;
    }

    //home screen rows from tmdb. builds the chain: token -> fetcher -> persistence -> service once.
    public static synchronized HomeDiscoveryService getHomeDiscoveryService() {
        if (homeDiscoveryService == null) {
            TmdbMovieFetcher fetcher = new TmdbMovieFetcher(new TmdbApi(new TmdbAndroidHttpClient(BuildConfig.TMDB_READ_TOKEN)));
            TmdbMovieDiscoveryPersistence discovery = new TmdbMovieDiscoveryPersistence(fetcher, new TmdbMovieConverter());
            homeDiscoveryService = new HomeDiscoveryService(discovery);
        }
        return homeDiscoveryService;
    }

    public static synchronized ReviewService getReviewService(Context context){
        if(reviewService == null){
            getAccountService(context);
            reviewService = new ReviewService(new ReviewPersistenceReal(context.getApplicationContext()), Clock.systemDefaultZone(), getSessionManager());
        }
        return reviewService;
    }
}