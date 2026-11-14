package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.ListType;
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
     * Creates a user customized list, requires user to log in.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @param listName the list's name
     */
    public UserList createList(String listName, ListType listType) { // Create a new custom list for a user
        // TODO: maybe add checks for list name is not the same with the default ones, or some other validations
        // ListVaslidators.validateXXX()

        // directly get current user's info from session
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        long listId = movieListPersistence.createList(accountInfo.getId(), listName, listType);

        return new UserList(listId, accountInfo.getId(), listName, listType);
    }

    /**
     * Deletes a user customized list
     * @param listId the id of the list being deleted
     */
    public void deleteList(long listId){
        // TODO: we probably don't want users to delete the default lists so we need a way to tell the difference
        //  between custom lists and default lists(see createMainLists())
        // TODO: maybe add checks for whether the user currently logged in is the owner of the list,
        //  maybe add a persistence method that given a list id, and retrieve the owner's id.
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount(); // for now, just a validation for whether there is a logged in user

        // TODO: could have the persistence method returning boolean values representing whether the deletion succeeded.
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
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount(); // for now, just a validation for whether there is a logged in user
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
        // TODO: also maybe check the authorization of the current user
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount(); // for now, just a validation for whether there is a logged in user
        movieListPersistence.removeMovieFromList(listID, movieID);
    }

    /**
     * Retrieve all lists belonging to an account.
     * @param accountId the target account which the lists we are querying for belongs to
     * @return a list of users' movie lists
     */
    public List<UserList> getListsByAccountId(long accountId) {
        return movieListPersistence.getListsByAccount(accountId);
    }

    /**
     * Retrieve the movie id's belonging to a list, can't directly retrieve movies since we are using TMDB API.
     * @param listId the id of the list that we are retrieving movies from
     * @return a list of movie id's
     */
    public List<Long> getMovieIdsByListId(long listId) {
        return movieListPersistence.getMovieIdsByList(listId);
    }

    // ============================== For Other Service Modules ==============================

    /**
     * Create the essential default lists (Favourites, Watchlist, Watched) when an account gets created
     * Should be called only by AccountService
     * @param accountId the id of the account being created
     */
    public List<UserList> createMainLists(long accountId){
        // different from listService.createList, we need to pass accountId here since we cannot depend on
        //  how AccountService handles the ordering of the login operation and create default lists operation
        //  i.e. it's possible that user created the account but this step is before they login, so cannot use
        //  SessionManager to get accountId here.
        long favouritesId = movieListPersistence.createList(accountId, ListType.FAVOURITES.getDefaultName(), ListType.FAVOURITES);
        long wishlistId = movieListPersistence.createList(accountId, ListType.WISHLIST.getDefaultName(), ListType.WISHLIST);
        long watchedId = movieListPersistence.createList(accountId, ListType.WATCHED.getDefaultName(), ListType.WATCHED);

        return List.of(
                new UserList(favouritesId, accountId, ListType.FAVOURITES.getDefaultName(), ListType.FAVOURITES),
                new UserList(wishlistId, accountId, ListType.WISHLIST.getDefaultName(), ListType.WISHLIST),
                new UserList(watchedId, accountId, ListType.WATCHED.getDefaultName(), ListType.WATCHED)
        );
    }

}