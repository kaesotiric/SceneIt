package com.example.sceneit.application;

import com.example.sceneit.domain.entities.UserList;
import com.example.sceneit.persistence.MovieListPersistenceStub;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.util.ArrayList;
import java.util.List;

public class ListService {
    private final MovieListPersistence persistence;

    ListService(MovieListPersistence persistence){
        this.persistence = persistence;
    }

    // When an account gets created, it will automatically have 3 default lists
    public void createMainLists(long accountId){
        persistence.createList(accountId, "Favourites");
        persistence.createList(accountId, "Watchlist");
        persistence.createList(accountId, "Watched");
    }
    public void createList(long userId, String name) { // Create a new custom list for a user
        persistence.createList(userId, name);
    }
    public void deleteList(long listId){
        persistence.deleteList(listId);
    }

//    public void renameList(long listId, String name){ // Will add this feature a different time
//        persistence.renameList(listId, name);
//    }

    // Add a movie to list
    public void addMovieToList(long listId, long movieId) {
        if(!persistence.getMovieIdsByList(listId).contains(movieId)){
            persistence.addMovieToList(listId, movieId);
        }
    }
    // Remove a movie from list
    public void removeMovieFromList(long listID, long movieID) {
        persistence.removeMovieFromList(listID, movieID);
    }

    // Retrieve all lists belonging to an account
    public List<UserList> getListsByAccount(long accountId) {
        return persistence.getListsByAccount(accountId);
    }
    // Retrieve the movie IDs belonging to a list
    public List<Long> getMovieIdsByList(long listId) {
        return persistence.getMovieIdsByList(listId);
    }
}