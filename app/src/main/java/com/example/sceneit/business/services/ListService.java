package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.util.List;

/**
 * Service class that provides lists-related operations, including creating lists, add/remove movies to/from lists, etc.
 */
public class ListService {

    private final MovieListPersistence movieListPersistence;
    private final SessionManager sessionManager;

    /**
     * Constructs a ListService instance
     * @param movieListPersistence MovieListPersistence interface dependency, must not be null
     * @param sessionManager SessionManager that manages the currently logged in user's session, must not be null
     */
    public ListService(MovieListPersistence movieListPersistence, SessionManager sessionManager){
        this.movieListPersistence = movieListPersistence;
        this.sessionManager = sessionManager;
    }

    // ============================== Service API ==============================

    /**
     * Creates a user customized list.
     * @param listName the list's name
     */
    public void createList(long accountId, String listName) { // Create a new custom list for a user
        // TODO: maybe add checks for list name is not the same with the default ones, or some other validations
        // ListVaslidators.validateXXX()
        movieListPersistence.createList(accountId, listName);
    }

    /**
     * Deletes a user customized list
     * @param listId the id of the list being deleted
     */
    public void deleteList(long listId){
        // TODO: maybe add checks for whether the user currently logged in is the owner of the list,
        //  could have pass current account's id to persistence method and have the persistence method
        //  returning boolean values representing whether the deletion succeeded.
        movieListPersistence.deleteList(listId);
    }

    /**
     * Adds a movie to a list
     * @param listId the id of the list to which the movie should be added
     * @param movieId the id of the movie being added
     */
    public void addMovieToList(long listId, long movieId) {
        // TODO: may have toctou problems (e.g. the moment that we checked that the list doesn't
        //  contain the movie we are adding the movie is added, and the following adding causes duplicated items),
        //  not quite possible for our app but could be a problem though. Consider adding unique constraints
        //  for (accountId, movieId) on the movieList table.
        // TODO: also maybe check the authorization of the current user
        if(!movieListPersistence.getMovieIdsByList(listId).contains(movieId)){
            movieListPersistence.addMovieToList(listId, movieId);
        }
    }

    /**
     * Remove a movie from the list
     * @param listID the id of the list to which the movie should be removed
     * @param movieID the id of the movie being removed from the list
     */
    public void removeMovieFromList(long listID, long movieID) {
        // TODO: could let persistence method return whether the removal succeeded, if not then we can hint user
        // TODO: also maybe check the authorization of the current user
        movieListPersistence.removeMovieFromList(listID, movieID);
    }

    /**
     * Retrieve all lists belonging to an account.
     * @param accountId the target account which the lists we are querying for belongs to
     * @return a list of users' movie lists
     */
    public List<UserList> getListsByAccount(long accountId) {
        return movieListPersistence.getListsByAccount(accountId);
    }

    /**
     * Retrieve the movie id's belonging to a list, can't directly retrieve movies since we are using TMDB API.
     * @param listId the id of the list that we are retrieving movies from
     * @return a list of movie id's
     */
    public List<Long> getMovieIdsByList(long listId) {
        return movieListPersistence.getMovieIdsByList(listId);
    }

    // ============================== For Other Service Modules ==============================

    /**
     * Create the essential default lists (Favourites, Watchlist, Watched) when an account gets creasted
     * @param accountId the id of the account being created
     */
    public void createMainLists(long accountId){
        movieListPersistence.createList(accountId, "Favourites");
        movieListPersistence.createList(accountId, "Watchlist");
        movieListPersistence.createList(accountId, "Watched");
    }

}