package com.example.sceneit.business.domain.entities;

// Do not change name to List
public class UserList {
    private final long listId;
    private final long accountId; // The account that owns this list
    private final String listName; // Name of list
    private final ListType listType;

    public UserList(long listId, long accountId, String listName, ListType listType) {
        this.listId = listId;
        this.accountId = accountId;
        this.listName = listName;
        this.listType = listType;
    }

    public long getListId() {
        return listId;
    }

    public long getAccountId() {
        return accountId;
    }

    public String getListName() {
        return listName;
    }

    public ListType getListType() {
        return listType;
    }
}
