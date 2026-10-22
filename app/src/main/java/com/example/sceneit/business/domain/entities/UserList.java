package com.example.sceneit.business.domain.entities;

import java.util.ArrayList;
import java.util.List;

// Do not change name to List
public class UserList {
    private long listId;
    private long accountId; // The account that owns this list
    private String listName; // Name of list

    public UserList(long listId, long accountId, String listName) {
        this.listId = listId;
        this.accountId = accountId;
        this.listName = listName;
    }

    public long getListId() {
        return listId;
    }

    public void setListId(long listId) {
        this.listId = listId;
    }

    public long getAccountId() {
        return accountId;
    }
    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public String getListName() {
        return listName;
    }
    public void setListName(String listName) {
        this.listName = listName;
    }

}
