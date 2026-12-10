package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MovieListPersistenceStub implements MovieListPersistence {
    private final List<UserList> lists;
    private final Map<Long, List<Long>> movieList; // Will map the movies to a specified list (ListID to a collection of movieID)

    private int id;

    public MovieListPersistenceStub() {
        lists = new ArrayList<>();
        movieList = new HashMap<>();
        id = 1;
    }

    // Adds a movie to an existing list if the movie is not already included
    @Override
    public void addMovieToList(long listId, long movieId) { // Adds movie to list and ensures the movie hasn't already been added
        if (listExists(listId) && !Objects.requireNonNull(movieList.get(listId)).contains(movieId)) {
            Objects.requireNonNull(movieList.get(listId)).add(movieId);
        }
    }

    // Checks whether the list exists in hashmap
    @Override
    public boolean listExists(long listId) {
        return movieList.containsKey(listId);
    }

    @Override
    public boolean listContainsTargetMovieById(long listId, long movieId){
        boolean contains = false;
        List<Long> movieIdsInList = movieList.getOrDefault(listId, null);
        if (movieIdsInList != null) {
            for (int i = 0; i < movieIdsInList.size() && !contains; i++) {
                if(movieIdsInList.get(i) == movieId){
                    contains = true;
                }
            }
        }
        return contains;
    }

    // Adds a new list and initializes an empty collection of movie IDs
    @Override
    public long createList(long userId, String name, ListType listType) { // This will get called after registering an account
        long listId = id++;
        UserList list = new UserList(listId, userId, name, listType);
        lists.add(list);
        movieList.put(list.getListId(), new ArrayList<>());
        return listId;
    }

    // Removes the specified list and its associated movie IDs
    @Override
    public void deleteList(long listId) {
        for (int i = lists.size() - 1; i >= 0; i--) {
            if (lists.get(i).getListId() == listId) {
                lists.remove(i);
            }
        }
        movieList.remove(listId);
    }
    // Retrieves all lists belonging to the specified accountID
    @Override
    public List<UserList> getListsByAccount(long accountId) {
        List<UserList> result = new ArrayList<>();

        for (UserList list : lists) {
            if (list.getAccountId() == accountId) {
                result.add(list);
            }
        }

        return result;
    }
    // Returns a copy of all movie IDs associated with specified listID
    @Override
    public List<Long> getMovieIdsByList(long listId) {
        if (movieList.containsKey(listId)) {
            return new ArrayList<>(Objects.requireNonNull(movieList.get(listId)));
        }

        return new ArrayList<>();
    }

    // Removes a movie from an existing list using its movieID
    @Override
    public void removeMovieFromList(long listId, long movieId) {
        if (movieList.containsKey(listId)) {
            Objects.requireNonNull(movieList.get(listId)).remove(movieId);
        }
    }

    @Override
    public Long getOwnerIdByListId(long listId){
        for (UserList list: lists) {
            if(list.getListId() == listId){
                return list.getAccountId();
            }
        }
        return null;
    }

    @Override
    public ListType getListTypeByListId(long listId){
        for (UserList list : lists){
            if(list.getListId() == listId){
                return list.getListType();
            }
        }
        return null;
    }

    @Override
    public void renameList(long listId, String listName){
        boolean found = false;
        for (int i = 0; i < lists.size() && !found; i++) {
            UserList current = lists.get(i);
            if(current.getListId() == listId){
                lists.set(i, new UserList(listId, current.getAccountId(), listName, current.getListType()));
                found = true;
            }
        }
    }

}

