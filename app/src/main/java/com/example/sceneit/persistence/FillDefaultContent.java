package com.example.sceneit.persistence;

import android.content.Context;

import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Clock;
import java.time.Instant;

public class FillDefaultContent {
    public FillDefaultContent(Context context) {
        AccountPersistence accountPersistence = Services.getAccountService(context).getAccountPersistence();
        MovieListPersistence movieListPersistence = Services.getListService(context).getMovieListPersistence();
        ReviewPersistence reviewPersistence = Services.getReviewService(context).getReviewPersistence();
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        Clock clock = Clock.systemUTC();

        long accountId1 = accountPersistence.insert(new Account(null, "DrRobotnik", "Eggman", passwordEncoder.encode("abcde123")));
        long accountId2 = accountPersistence.insert(new Account(null, "Tony", "TheTiger", passwordEncoder.encode("password")));

        reviewPersistence.addReview(new Review(null, accountId1, 1300968, clock.instant(), null, 3, "It's the hunger games!"));
        reviewPersistence.addReview(new Review(null, accountId2, 502356, clock.instant(), null, 4, "It's the mario movie!"));
    }

}
