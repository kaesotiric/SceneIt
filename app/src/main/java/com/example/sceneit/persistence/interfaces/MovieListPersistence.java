package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.domain.entities.UserList;

import java.util.ArrayList;
import java.util.List;

public interface MovieListPersistence {
    List<UserList> getAllList();
    void addMovieToList(long listId, long movieId);
    void removeMovieFromList(long listId, long movieId);
    List<UserList> getListsByAccount(long accountId);
    void createList(long userId, String name);
    void deleteList(long listId);
    boolean listExists(long listId);
    List<Long> getMovieIdsByList(long listId);

}
