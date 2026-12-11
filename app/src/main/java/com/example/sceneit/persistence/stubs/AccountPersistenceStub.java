package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.persistence.interfaces.AccountPersistence;

import java.util.ArrayList;
import java.util.List;

public class AccountPersistenceStub implements AccountPersistence {
    private final List<Account> accounts;

    private Long id;

    public AccountPersistenceStub() {
        id = 0L;
        this.accounts = new ArrayList<>();
    }

    @Override
    public Long insert(Account newAccount) {
        id++; //starts at one less than desired id so this makes it correct
        Account persistedAccount = new Account(id, newAccount.getUsername(), newAccount.getNickname(), newAccount.getPasswordHash());
        accounts.add(persistedAccount);
        return id;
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

    @Override
    public Account findById(long accountId){
        for(Account account: accounts){
            if(accountId == account.getId()){
                return account;
            }
        }
        return null;
    }

    public List<Account> getAccounts() {
        return accounts;
    }
}
