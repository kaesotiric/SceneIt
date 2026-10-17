package com.example.sceneit.application;

import com.example.sceneit.persistence.MovieListPersistence;

public class ListService {
    private final MovieListPersistence persistence;

    ListService(MovieListPersistence persistence){
        this.persistence = persistence;
    }

// @@ Methods from persistence needed make this class functional. No exceptions or error checking yet. will work on that later

//    public void createList(int userId, String name) { // Create a new custom list for a user
//        persistence.createList(userId, name);
//    }
//    public void deleteList(int listId){
//        persistence.deleteList(listId);
//    }
//
//    public void renameList(int listId, String name){
//        persistence.renameList(listId, name);
//    }
//    // Add a movie to list
//    public void addMovieToList(int listID, int movieID) {
//        if (!persistence.isMovieInList(listID, movieID)) {
//            persistence.addMovieToList(listID, movieID);
//        }
//    }
//    // Remove a movie from list
//    public void removeMovieFromList(int listID, int movieID) {
//        persistence.removeMovieFromList(listID, movieID);
//    }
}