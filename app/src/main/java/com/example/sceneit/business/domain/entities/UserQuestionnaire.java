package com.example.sceneit.business.domain.entities;
import java.util.List;

/* Represents a users movie preferences collected through the questionnaire
which will be used as an addition to personalized movie recommendations */
public class UserQuestionnaire {
    private final long accountId;

    // Stores the tmdb ids of the user's movie pref
    private final List<Long> favouriteGenreIds;
    private final List<Long> favouriteActorIds;
    private final List<Long> favouriteDirectorIds;
    private final List<Long> favouriteMovieIds;
    private final List<Long> dislikedGenreIds;

    public UserQuestionnaire(long accountId, List<Long> favouriteGenreIds, List<Long> favouriteActorIds,
                             List<Long> favouriteDirectorIds, List<Long> favouriteMovieIds, List<Long> dislikedGenreIds) {
        this.accountId = accountId;
        this.favouriteGenreIds = List.copyOf(favouriteGenreIds); // So entities remain immutable
        this.favouriteActorIds = List.copyOf(favouriteActorIds);
        this.favouriteDirectorIds = List.copyOf(favouriteDirectorIds);
        this.favouriteMovieIds = List.copyOf(favouriteMovieIds);
        this.dislikedGenreIds = List.copyOf(dislikedGenreIds);
    }

    // Id of acc associated with questionnaire
    public long getAccountId() {
        return accountId;
    }

    // Preferred genre
    public List<Long> getFavouriteGenreIds() {
        return favouriteGenreIds;
    }

    // Preferred actors
    public List<Long> getFavouriteActorIds() {
        return favouriteActorIds;
    }

    // Preferred directors
    public List<Long> getFavouriteDirectorIds() {
        return favouriteDirectorIds;
    }

    // Preferred movies
    public List<Long> getFavouriteMovieIds() {
        return favouriteMovieIds;
    }

    // Disliked genres
    public List<Long> getDislikedGenreIds() {
        return dislikedGenreIds;
    }
}
