package com.example.sceneit.business.services.discovery_queue;

import android.os.Build;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.Genre;
import uk.co.conoregan.themoviedbapi.model.core.Genres;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;

public class DiscoveryQueue {
    private MoviePersistence moviePersistence;
    private final SessionManager sessionManager;
    private ListService listService;
    private List<MovieTag> genres;

    //Constants for weighting scores
    private static final int WISHLIST_SCORE = 2;

    private static final int WATCHED_SCORE = 5;
    private static final int FAVOURITE_SCORE = 10;
    private static final int REVIEW_BASE_SCORE = 15;
    private static final double REVIEW_ONE_STAR = -2.25;
    private static final double REVIEW_TWO_STARS = -1.75;
    private static final double REVIEW_THREE_STARS = 1.25;
    private static final double REVIEW_FOUR_STARS = 1.75;
    private static final double REVIEW_FIVE_STARS = 2.25;

    public static final int MOVIES_PER_COMBINATION = 3;

    /**
     * Creates an instance of the Discovery Queue
     *
     * @param moviePersistence     - The movie database (must be non-null)
     * @param sessionManager       - The session manager, for getting the user (must be logged in, non-null)
     * @param movieListPersistence - The movie list database (must be non-null)
     * @param listService          - The list service, for getting user lists (must be non-null)
     */
    public DiscoveryQueue(MoviePersistence moviePersistence, SessionManager sessionManager,
                          MovieListPersistence movieListPersistence, ListService listService) {
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(new TmdbApi(BuildConfig.TMDB_READ_TOKEN));
        TmdbMovieConverter converter = new TmdbMovieConverter();
        this.moviePersistence = new TmdbMoviePersistence(fetcher, converter);
        this.sessionManager = new SessionManager();
        this.listService = new ListService(movieListPersistence, sessionManager);
        MovieDb movies = new MovieDb();
        TmdbMovieConverter movieConverter = new TmdbMovieConverter();
        List<Genre> apiGenres = movies.getGenres(); //Get all genres from the movie database
        convertGenres(apiGenres); //Convert to our MovieTag object(s)
    }

    private void convertGenres(List<Genre> genres)
    {
        int i = 1;
        for(Genre genre : genres)
        {
            String name = genre.getName();
            MovieTag tag = new MovieTag(i, name);
            this.genres.add(tag); //Add the newly converted genre to our list
        }
    }


    /**
     * Gets the "interaction score" for the user, summing the totality of their interactions on SceneIt
     * This includes: watching, liking, reviewing, adding to custom lists and more
     *
     * @return the total interaction score for the user
     */
    private List<Double> getTotalScore() {
        //Score ALL scores
        List<Double> scores = new ArrayList<>();

        //Score the total score.
        double total = 0;

        //For each genre, calculate the score
        for(int i = 0; i < genres.size(); i++)
        {
            double score = getGenreScore(genres.get(i));
            scores.add(score);
            total += score; //Add to the total weight
        }

        //Convert to weights by dividing each genre score by the total score

        return scores;
    }

    /**
     * Get the designated interaction "score" for each genre
     *
     * @param tag - The genre of the movie we are scoring
     * @return the score for the genre
     */
    private double getGenreScore(MovieTag tag) {
        double score = 0;

        AccountInfo account = sessionManager.getCurrentAccount();

        //Go through the entirety of the the user history
        //First, go through all user lists, and add to the score for each type
        List<UserList> lists = listService.getListsByAccountId(account.getId());

        //Go into each list the user has
        for (UserList list : lists) {
            //Get the movies in the list (doesn't matter which so far
            List<Long> movies = listService.getMovieIdsByListId(list.getListId());

            //Go get each movie
            for (int i = 0; i < movies.size(); i++) {
                //Determine the list type we are on
                if(list.getListType().equals(ListType.CUSTOM))
                    continue; //Don't need to score custom lists; move on

                if (list.getListType().equals(ListType.FAVOURITES))
                    score += FAVOURITE_SCORE;
                else if (list.getListType().equals(ListType.WATCHED))
                    score += WATCHED_SCORE;
                else if (list.getListType().equals(ListType.WISHLIST))
                    score += WISHLIST_SCORE;
            }
        }

        //Now, go into the review history
        //We need every review
        List<Review> reviews = new ArrayList<>(); //getReviewsByUser(account); Implement later

        for(Review review : reviews)
        {
            //Get the movie
            long movieId = reviews.get(0).getMovieId();

            //Get the genres
            List<MovieTag> genres = moviePersistence.getGenreByMovieId(movieId);

            //Check if it contains the genre
            if(genres.contains(tag))
            {
                //If yes, add it
                double reviewScore = getReviewScore(review);

                score += reviewScore;
            }
        }

        return score;
    }

    private static double getReviewScore(Review review) {
        int rating = review.getRating();

        double reviewScore = REVIEW_BASE_SCORE;

        //Give a multiplier based on the rating
        if(rating == 1)
            reviewScore *= REVIEW_ONE_STAR;
        else if(rating == 2)
            reviewScore *= REVIEW_TWO_STARS;
        else if(rating == 3)
            reviewScore *= REVIEW_THREE_STARS;
        else if(rating == 4)
            reviewScore *= REVIEW_FOUR_STARS;
        else if(rating == 5)
            reviewScore *= REVIEW_FIVE_STARS;
        else
            reviewScore *= 0; //Invalid, just in case
        return reviewScore;
    }

    private List<SceneItMovie> displayDiscoveryQueue()
    {
        List<SceneItMovie> movies = new ArrayList<>();

        //Get all scores and store the total score
        //Sort in descending order
        List<Double> scores = getTotalScore();
        scores.sort(Comparator.reverseOrder());

        //Find the best combination(s) of N movies
        List<Double> best3 = bestNCombinations(scores, MOVIES_PER_COMBINATION);

        //Based on these weights, (potentially) weight further on how many of each movie to show
        //Optional, but more fine grained

        //Get N movies that contain these combinations of genres
        //Could also add criteria that the user has not added them to a list, nor have they "blocked" it

        //Pick X1, X2,....,Xn movies based on the previous weights at random

        //Add to the queue (random?)

        //Return
        return movies;
    }

    /**
     * Finds the N highest possible scores given an array of numbers
     * @param nums - The array in which we wish to find the best combinations
     * @param order - N, where N is the amount of movies per combination
     * @return The best N scores
     */
    private List<Double> bestNCombinations(List<Double> nums, int order)
    {
        List<Double> bestN = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            bestN = nums.stream().distinct().sorted().limit(order).toList();
        }

        return bestN;
    }

    //Sets a movies' status to ignored
    //I.e., will not be shown in the queue or other services
    private void ignoreMovie(long movieId)
    {
        SceneItMovie movie = moviePersistence.getMovieById(movieId);
        movie.toggleHideFromQueue();
    }
}
