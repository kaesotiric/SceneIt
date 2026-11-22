package com.example.sceneit.business.services.lists;

import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.domain.validators.ListNameValidators;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthorizationException;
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
    public UserList createCustomList(String listName) {

        // directly get current user's info from session
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        ListNameValidators.validateCustomListName(listName);

        long listId = movieListPersistence.createList(accountInfo.getId(), listName, ListType.CUSTOM);

        return new UserList(listId, accountInfo.getId(), listName, ListType.CUSTOM);
    }

    /**
     * Deletes a user customized list, requires user to log in and is the owner of the target list.
     * @param listId the id of the list being deleted
     */
    public void deleteCustomList(long listId){

        requireLoginAndIsOwnerOfList(listId);
        ListType listType = movieListPersistence.getListTypeByListId(listId);

        if(listType != ListType.CUSTOM){
            // AuthorizationException since default lists are controlled by the system, users do not have the same authority as the system
            throw new AuthorizationException("Target list is not a custom list, so current user do not have permission to delete the list");
        }

        //Need to remove all movies from the list as well
        List<Long> moviesInList = getMovieIdsByListId(listId);
        for(int i = 0; i < moviesInList.size(); i++)
            removeMovieFromList(listId, moviesInList.get(i));

        movieListPersistence.deleteList(listId);
    }

    /**
     * Rename a user customized list, requires user to log in and is the owner of the target list, and list name valid.
     * @param listId the id of the list being renamed
     * @param listName the new name of the list
     */
    public void renameCustomList(long listId, String listName){

        requireLoginAndIsOwnerOfList(listId);

        ListNameValidators.validateCustomListName(listName);

        ListType listType = movieListPersistence.getListTypeByListId(listId);
        if(listType != ListType.CUSTOM){
            throw new AuthorizationException("Target list is not a custom list, so current user do not have permission to rename the list");
        }

        movieListPersistence.renameList(listId, listName);
    }

    /**
     * Adds a movie to a list, require that the current user is logged in and is the owner of the list
     * @param listId the id of the list to which the movie should be added
     * @param movieId the id of the movie being added
     */
    public void addMovieToList(long listId, long movieId) {

        requireLoginAndIsOwnerOfList(listId);

        if(!movieListPersistence.listContainsTargetMovieById(listId, movieId)){
            movieListPersistence.addMovieToList(listId, movieId);
        }else{
            throw new DuplicateMovieInSameListException("Movie already exists in target list");
        }
    }

    /**
     * Remove a movie from the list, require that the current user is logged in and is the owner of the list
     * @param listId the id of the list to which the movie should be removed
     * @param movieId the id of the movie being removed from the list
     */
    public void removeMovieFromList(long listId, long movieId) {

        requireLoginAndIsOwnerOfList(listId);

        // don't need to check if the movie exists in the target list
        // If they exist in the list, the persistence layer guarantees the deletion of the corresponding row;
        // if they do not exist, there is no impact.
        movieListPersistence.removeMovieFromList(listId, movieId);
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

    // ============================== Private Helper Method ==============================

    private void requireLoginAndIsOwnerOfList(long listId){

        // check login status
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        // check whether target list exists
        Long ownerId = movieListPersistence.getOwnerIdByListId(listId);
        if(ownerId == null){
            throw new ListNotFoundException("Specified list not found");
        }

        // check whether current user is the owner of the target list
        if(ownerId != accountInfo.getId()){
            throw new AuthorizationException("Current user is not the target list's owner, so do not have permission to delete the list");
        }
    }

    public MovieListPersistence getMovieListPersistence() {
        return movieListPersistence;
    }
}