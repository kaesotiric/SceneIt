package com.example.sceneit.business.services.account;

import com.example.sceneit.business.services.account.dto.AccountInfo;

/**
 * This class manages the login session.
 */
public class SessionManager {

    private AccountInfo currentAccount;

    public SessionManager(){
        currentAccount = null;
    }

    public void startSession(AccountInfo accountInfo){
        currentAccount = accountInfo;
    }

    public void endSession(){
        currentAccount = null;
    }

    public AccountInfo getCurrentAccount(){
        return currentAccount;
    }

}
