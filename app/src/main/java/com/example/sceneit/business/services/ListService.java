package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.util.List;

public class ListService {
    private final MovieListPersistence movieListPersistence;

    public ListService(MovieListPersistence movieListPersistence){
        this.movieListPersistence = movieListPersistence;
    }

    // When an account gets created, it will automatically have 3 default lists
    public void createMainLists(long accountId){
        movieListPersistence.createList(accountId, "Favourites");
        movieListPersistence.createList(accountId, "Watchlist");
        movieListPersistence.createList(accountId, "Watched");
    }
    public void createList(long userId, String name) { // Create a new custom list for a user
        movieListPersistence.createList(userId, name);
    }
    public void deleteList(long listId){
        movieListPersistence.deleteList(listId);
    }

//    public void renameList(long listId, String name){ // Will add this feature a different time
//        persistence.renameList(listId, name);
//    }

    // Add a movie to list
    public void addMovieToList(long listId, long movieId) {
        if(!movieListPersistence.getMovieIdsByList(listId).contains(movieId)){
            movieListPersistence.addMovieToList(listId, movieId);
        }
    }
    // Remove a movie from list
    public void removeMovieFromList(long listID, long movieID) {
        movieListPersistence.removeMovieFromList(listID, movieID);
    }

    // Retrieve all lists belonging to an account
    public List<UserList> getListsByAccount(long accountId) {
        return movieListPersistence.getListsByAccount(accountId);
    }
    // Retrieve the movie IDs belonging to a list
    public List<Long> getMovieIdsByList(long listId) {
        return movieListPersistence.getMovieIdsByList(listId);
    }
}