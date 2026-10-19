package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.domain.entities.Account;

public interface AccountPersistence {

    Account insert(Account newAccount);

    Account findByUsername(String username); // Can use to find user and check for duplicates


}
