package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.persistence.interfaces.AccountPersistence;

import java.util.ArrayList;
import java.util.List;

public class AccountPersistenceStub implements AccountPersistence {
    private final List<Account> accounts;

    private Long id;

    public AccountPersistenceStub() {
        id = 1L;
        this.accounts = new ArrayList<>();
        accounts.add(new Account("Dr Robotnik", "Eggman", "abc123", this));
        accounts.add(new Account("Tony", "The tiger", "password", this));
    }

    @Override
    public Long insert(Account newAccount) {
        Long newAccountId = newAccount.setId(id);
        accounts.add(newAccount);
        id++;
        return newAccountId;
    }

    @Override
    public Account findByUsername(String username) {
        for(Account account: accounts) {
            if(username.equals(account.getUsername())) {
                return account;
            }
        }
        return null; // Change to noAccountFoundException later
    }
}
