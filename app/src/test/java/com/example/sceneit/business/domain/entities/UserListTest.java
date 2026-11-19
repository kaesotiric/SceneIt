package com.example.sceneit.business.domain.entities;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class UserListTest
{
    private final UserList list = new UserList(1L, 20L, "My Movies", ListType.CUSTOM);

    @Test
    public void constructor_shouldAcceptValidInput()
    {
        assertEquals(1L, list.getListId());
        assertEquals(20L, list.getAccountId());
        assertEquals("My Movies", list.getListName());
        assertEquals(ListType.CUSTOM, list.getListType());
    }
}
