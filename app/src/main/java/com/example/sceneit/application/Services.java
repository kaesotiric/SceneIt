package com.example.sceneit.application;

import android.content.Context;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.business.services.movie.MovieService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.search.MovieSearchService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.FillDefaultContent;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbAndroidHttpClient;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;
import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.discovery.WeightedRecommendationStrategy;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieRecommendationPersistence;

import org.jetbrains.annotations.TestOnly;

import java.time.Clock;

import uk.co.conoregan.themoviedbapi.TmdbApi;

// The one place that creates services and selects stub vs real persistence
public class Services {
    private static MovieService movieService = null;
    private static SessionManager sessionManager = null;
    private static AccountService accountService = null;
    private static HomeDiscoveryService homeDiscoveryService = null;
    private static ReviewService reviewService = null;
    private static MovieDiscoveryPersistence discoveryPersistence = null;
    private static MovieSearchService movieSearchService = null;
    private static ListService listService = null;
    private static UserQuestionnaireService questionnaireService = null;
    private static DiscoveryQueueService discoveryQueueService = null;


    public static void fillPersistence(Context context) {
        AccountPersistence accountPersistence = Services.getAccountService(context).getAccountPersistence();
        MovieListPersistence movieListPersistence = Services.getListService(context).getMovieListPersistence();
        ReviewPersistence reviewPersistence = Services.getReviewService(context).getReviewPersistence();
        UserQuestionnairePersistence userQuestionnairePersistence = Services.getQuestionnaireService(context).getPersistence();
        LikePersistence likePersistence = Services.getReviewService(context).getLikePersistence();
        new FillDefaultContent(accountPersistence, movieListPersistence, reviewPersistence, likePersistence, userQuestionnairePersistence);
    }

    // Creates the service the first time, then hands it to every screen the same one
    public static synchronized MovieService getMovieService() {
        if (movieService == null) {
            // movie details come from tmdb now instead of the stub
            movieService = new MovieService(new TmdbMoviePersistence(createTmdbFetcher(), new TmdbMovieConverter()));
        }
        return movieService;
    }

    // One shared session, so every screen agrees on who's logged in
    public static synchronized SessionManager getSessionManager() {
        if (sessionManager == null) {
            sessionManager = new SessionManager();
        }
        return sessionManager;
    }

    // Account service uses the shared session, so a login is seen by every screen
    public static synchronized AccountService getAccountService(Context context) {
        if (accountService == null) {
            PasswordEncoder passwordEncoder = new PasswordEncoder();
            accountService = new AccountService(PersistenceFlag.getAccountPersistence(context.getApplicationContext()), passwordEncoder, getSessionManager(), getListService(context));
        }
        return accountService;
    }

    // 0ne shared list service, so account creation and every screen see the same list
    public static synchronized ListService getListService(Context context){
        if(listService == null){
            listService = new ListService(PersistenceFlag.getMovieListPersistence(context.getApplicationContext()), getSessionManager());
        }
        return listService;
    }

    // Home screen rows from tmdb. builds the chain: token -> fetcher -> persistence -> service once.
    public static synchronized HomeDiscoveryService getHomeDiscoveryService() {
        if (homeDiscoveryService == null) {
            TmdbMovieDiscoveryPersistence discovery = new TmdbMovieDiscoveryPersistence(createTmdbFetcher(), new TmdbMovieConverter());
            homeDiscoveryService = new HomeDiscoveryService(discovery);
        }
        return homeDiscoveryService;
    }

    // A helper that builds the tmdb fetcher with our android http client, since the library's default one crashes on android
    private static TmdbMovieFetcher createTmdbFetcher() {
        return new TmdbMovieFetcher(new TmdbApi(new TmdbAndroidHttpClient(BuildConfig.TMDB_READ_TOKEN)));
    }

    public static synchronized ReviewService getReviewService(Context context) {
        if (reviewService == null) {
            getAccountService(context);
            reviewService = new ReviewService(PersistenceFlag.getReviewPersistence(context.getApplicationContext()),
                    PersistenceFlag.getLikePersistence(context.getApplicationContext()),
                    Clock.systemDefaultZone(), getSessionManager());
        }
        return reviewService;
    }

    // Creates one discovery persistence for homepage and search
    private static synchronized MovieDiscoveryPersistence getDiscoveryPersistence() {
        if (discoveryPersistence == null) {
            discoveryPersistence = new TmdbMovieDiscoveryPersistence(createTmdbFetcher(), new TmdbMovieConverter());
        }
        return discoveryPersistence;
    }

    // Searches movies using the tmdb api
    public static synchronized MovieSearchService getMovieSearchService() {
        if (movieSearchService == null) {
            movieSearchService = new MovieSearchService(getDiscoveryPersistence());
        }
        return movieSearchService;
    }
    // Questionnaire service
    public static synchronized UserQuestionnaireService getQuestionnaireService(Context context) {
        if (questionnaireService == null) {
            questionnaireService = new UserQuestionnaireService(
                    PersistenceFlag.getUserQuestionnairePersistence(context.getApplicationContext())
            );
        }
        return questionnaireService;
    }

    // Discovery queue service
    public static synchronized DiscoveryQueueService getDiscoveryQueueService(Context context) {
        if (discoveryQueueService == null) {
            discoveryQueueService = new DiscoveryQueueService(
                    getQuestionnaireService(context),
                    getReviewService(context),
                    getSessionManager(),
                    new TmdbMovieRecommendationPersistence(createTmdbFetcher(), new TmdbMovieConverter()),
                    new WeightedRecommendationStrategy()
            );
        }
        return discoveryQueueService;
    }
    //Special method(s) for testing (AND ONLY TESTING)
    //Needed to inject objects for UI tests
    @TestOnly
    public static void setSessionManager(SessionManager newManager){
        sessionManager = newManager;
    }
    @TestOnly
    public static void setListService(ListService service){
        listService = service;
    }
    @TestOnly
    public static void setReviewService(ReviewService service){reviewService = service;}
    @TestOnly
    public static void setHomeDiscoveryService(HomeDiscoveryService discoveryService){homeDiscoveryService = discoveryService;}
    @TestOnly
    public static void setMovieService(MovieService service){
        movieService = service;
    }
    @TestOnly
    public static void setDiscoveryQueueService(DiscoveryQueueService service){
        discoveryQueueService = service;
    }
    // Resets cached services between tests
    @TestOnly
    public static synchronized void resetServices(){
        movieService = null;
        sessionManager = null;
        accountService = null;
        homeDiscoveryService = null;
        reviewService = null;
        discoveryPersistence = null;
        movieSearchService = null;
        listService = null;
        likePersistence = null;
        questionnaireService = null;
        discoveryQueueService = null;
    }
}
