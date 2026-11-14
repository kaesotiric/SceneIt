package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Account;

public interface AccountPersistence {

    Long insert(Account newAccount);

    Account findByUsername(String username); // Can use to find user and check for duplicates

    Account findById(long accountId);

}
