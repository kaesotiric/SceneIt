package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.Account;

import java.util.ArrayList;
import java.util.List;

public class AccountPersistenceStub implements AccountPersistence{
    private final List<Account> accounts;

    public AccountPersistenceStub() {
        this.accounts = new ArrayList<>();
        accounts.add(new Account(1, "Dr Robotnik", "Eggman", "abc123"));
        accounts.add(new Account(2, "Tony", "The tiger", "password"));
    }

    @Override
    public Account insert(Account newAccount) {
        accounts.add(newAccount);
        return newAccount;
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
