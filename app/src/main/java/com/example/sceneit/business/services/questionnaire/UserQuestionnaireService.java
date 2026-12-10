package com.example.sceneit.business.services.questionnaire;
import com.example.sceneit.business.domain.entities.MovieGenre;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class UserQuestionnaireService {
    private final UserQuestionnairePersistence persistence;

    public UserQuestionnaireService(UserQuestionnairePersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    // Submits a new questionnaire
    public void submitQuestionnaire(UserQuestionnaire questionnaire) {
        validateQuestionnaire(questionnaire);

        // Prevents multiple questionnaires per acc
        if (persistence.hasQuestionnaire(questionnaire.getAccountId())) {
            throw new QuestionnaireAlrdyExistException("Account already has a questionnaire");
        }

        persistence.saveQuestionnaire(questionnaire);
    }

    // Gets questionnaire associated w/ acc
    public UserQuestionnaire getQuestionnaire(long accountId) {
        validateAccountId(accountId);
        return persistence.getQuestionnaire(accountId);
    }

    // Updates existing questionnaire responses
    public void updateQuestionnaire(UserQuestionnaire questionnaire) {
        validateQuestionnaire(questionnaire);

        // Checks if questionnaire exists
        if (!persistence.hasQuestionnaire(questionnaire.getAccountId())) {
            throw new QuestionnaireNotFoundException("Questionnaire does not exist");
        }

        persistence.updateQuestionnaire(questionnaire);
    }

    // Deletes questionnaire associated w/ acc
    public void deleteQuestionnaire(long accountId) {
        validateAccountId(accountId);
        persistence.deleteQuestionnaire(accountId);
    }

    // Checks if acc has completed questionnaire
    public boolean hasCompletedQuestionnaire(long accountId) {
        validateAccountId(accountId);
        return persistence.hasQuestionnaire(accountId);
    }

    // Validates questionnaire responses
    private void validateQuestionnaire(UserQuestionnaire questionnaire) {
        if (questionnaire == null) {
            throw new InvalidQuestionnaireException("Questionnaire cannot be null");
        }

        validateAccountId(questionnaire.getAccountId());

        // Validates tmdb ids for each response
        validateIds(questionnaire.getFavouriteGenreIds());
        validateIds(questionnaire.getFavouriteActorIds());
        validateIds(questionnaire.getFavouriteDirectorIds());
        validateIds(questionnaire.getFavouriteMovieIds());
        validateIds(questionnaire.getDislikedGenreIds());

        // Checks if a fav genre is also disliked
        for (Long genreId : questionnaire.getFavouriteGenreIds()) {
            if (questionnaire.getDislikedGenreIds().contains(genreId)) {
                throw new InvalidQuestionnaireException("A genre cannot be both liked and disliked");
            }
        }
    }

    // Validates acc id
    private void validateAccountId(long accountId) {
        if (accountId <= 0) {
            throw new InvalidQuestionnaireException("Invalid account ID");
        }
    }

    // Checks for invalid or duplicate tmdb ids
    private void validateIds(List<Long> ids) {
        Set<Long> uniqueIds = new HashSet<>();

        for (Long id: ids) {
            if (id == null || id <= 0) {
                throw new InvalidQuestionnaireException("Invalid TMDB ID");
            }

            // Add returns false if id already exists in set
            if (!uniqueIds.add(id)) {
                throw new InvalidQuestionnaireException("Duplicate preference IDs");
            }
        }
    }
    // Gets all available movie genres
    public List<MovieGenre> getAvailableGenres() {
        return Arrays.asList(MovieGenre.values());
    }

    public UserQuestionnairePersistence getPersistence() {
        return persistence;
    }
}
