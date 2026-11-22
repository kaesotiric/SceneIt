package com.example.sceneit.persistence;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

public class FillDefaultContent {
    public FillDefaultContent(AccountPersistence accountPersistence, MovieListPersistence movieListPersistence, ReviewPersistence reviewPersistence, PasswordEncoder passwordEncoder) {
        long accountId1 = accountPersistence.insert(new Account(null, "DrRobotnik", "Eggman", passwordEncoder.encode("abcde123")));
        long accountId2 = accountPersistence.insert(new Account(null, "Tony", "TheTiger", passwordEncoder.encode("password")));
        movieListPersistence.addMovieToList();
    }

}
