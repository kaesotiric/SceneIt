package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;

import java.util.List;

public interface MovieListPersistence {
    void addMovieToList(long listId, long movieId);
    void removeMovieFromList(long listId, long movieId);
    List<UserList> getListsByAccount(long accountId);
    long createList(long userId, String name, ListType listType);
    void deleteList(long listId);
    boolean listExists(long listId);
    boolean listContainsTargetMovieById(long listId, long movieId);
    List<Long> getMovieIdsByList(long listId);
    Long getOwnerIdByListId(long listId);
    ListType getListTypeByListId(long listId);
    void renameList(long listId, String listName);

}
