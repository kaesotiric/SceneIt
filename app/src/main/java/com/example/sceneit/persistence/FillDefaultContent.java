package com.example.sceneit.persistence;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

public class FillDefaultContent {
    public FillDefaultContent(AccountPersistence accountPersistence, MovieListPersistence movieListPersistence, ReviewPersistence reviewPersistence, LikePersistence likePersistence, UserQuestionnairePersistence userQuestionnairePersistence) {
        // Check if default data already exists before inserting anything
        // Replace 'findByUsername' with whatever lookup method your AccountPersistence interface uses
        if (accountPersistence.findByUsername("DrRobotnik") != null) {
            return;
        }
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        Clock clock = Clock.systemUTC();

        long accountId1 = accountPersistence.insert(new Account(null, "DrRobotnik", "Eggman", passwordEncoder.encode("abcde123")));
        long accountId2 = accountPersistence.insert(new Account(null, "Tony", "TheTiger", passwordEncoder.encode("password")));

        // create default lists
        long listId1 = movieListPersistence.createList(accountId1, ListType.FAVOURITES.getDefaultName(), ListType.FAVOURITES);
        movieListPersistence.createList(accountId1, ListType.WATCHED.getDefaultName(), ListType.WATCHED);
        movieListPersistence.createList(accountId1, ListType.WISHLIST.getDefaultName(), ListType.WISHLIST);
        long listId2 = movieListPersistence.createList(accountId2, ListType.WISHLIST.getDefaultName(), ListType.WISHLIST);
        movieListPersistence.createList(accountId2, ListType.WATCHED.getDefaultName(), ListType.WATCHED);
        movieListPersistence.createList(accountId2, ListType.FAVOURITES.getDefaultName(), ListType.FAVOURITES);

        // 1300968 = Hunger Games
        // 502356 = Mario Bros Movie
        movieListPersistence.addMovieToList(listId1, 1300968);
        movieListPersistence.addMovieToList(listId2, 502356);

        Review review1 = new Review(null, accountId1, null, (long) 1300968, clock.instant(), null, 3, "It's the hunger games!");
        Review review2 = new Review(null, accountId2, null, (long) 502356, clock.instant(), null, 4, "It's the mario movie!");
        long reviewId1 = reviewPersistence.addReview(review1);
        long reviewId2 = reviewPersistence.addReview(review2);

        Review comment1 = new Review(null, accountId1, reviewId1, null, clock.instant(), null, null, "I like this review!");
        Review comment2 = new Review(null, accountId2, reviewId2, null, clock.instant(), null, null, "I hate this review!");
        long commentId1 = reviewPersistence.addReview(comment1);
        long commentId2 = reviewPersistence.addReview(comment2);

        likePersistence.addUpdateLike(new Like(reviewId1, accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(reviewId1, accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(reviewId2, accountId2, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(commentId1, accountId2, LikeType.DISLIKE));
        likePersistence.addUpdateLike(new Like(commentId2, accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(commentId2, accountId2, LikeType.DISLIKE));

        userQuestionnairePersistence.saveQuestionnaire(new UserQuestionnaire(accountId1, new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L))));
        userQuestionnairePersistence.saveQuestionnaire(new UserQuestionnaire(accountId2, new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L))));
    }
}

