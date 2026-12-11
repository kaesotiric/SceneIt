package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.UserQuestionnaire;

public interface UserQuestionnairePersistence {

    // Saves completed questionnaire
    void saveQuestionnaire(UserQuestionnaire questionnaire);

    // Get questionnaire associated w an acc, ret null if the acc does not have questionnaire
    UserQuestionnaire getQuestionnaire(long accountId);

    // Updates users existing questionnaire responses
    void updateQuestionnaire(UserQuestionnaire questionnaire);

    // Removes questionnaire associated with an acc
    void deleteQuestionnaire(long accountId);

    // Checks whether user has already submitted a questionnaire
    boolean hasQuestionnaire(long accountId);
}
