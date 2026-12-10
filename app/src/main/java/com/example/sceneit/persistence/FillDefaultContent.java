package com.example.sceneit.persistence;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Clock;

public class FillDefaultContent {
    public FillDefaultContent(AccountPersistence accountPersistence, MovieListPersistence movieListPersistence, ReviewPersistence reviewPersistence, LikePersistence likePersistence) {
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
        reviewPersistence.addReview(review1);
        reviewPersistence.addReview(review2);

        Review comment1 = new Review(null, accountId1, review1.getId(), null, clock.instant(), null, null, "I like this review!");
        Review comment2 = new Review(null, accountId2, review2.getId(), null, clock.instant(), null, null, "I hate this review!");
        reviewPersistence.addReview(comment1);
        reviewPersistence.addReview(comment2);

        likePersistence.addUpdateLike(new Like(review1.getId(), accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(review1.getId(), accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(review2.getId(), accountId2, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(comment1.getId(), accountId2, LikeType.DISLIKE));
        likePersistence.addUpdateLike(new Like(comment2.getId(), accountId1, LikeType.LIKE));
        likePersistence.addUpdateLike(new Like(comment2.getId(), accountId2, LikeType.DISLIKE));

        //userQuestionnairePersistence.saveQuestionnaire(new UserQuestionnaire(accountId1, new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L)), new ArrayList<>(List.of(1L, 2L, 3L))));
        //userQuestionnairePersistence.saveQuestionnaire(new UserQuestionnaire(accountId1, new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L)), new ArrayList<>(List.of(4L, 5L, 6L))));
    }
}

