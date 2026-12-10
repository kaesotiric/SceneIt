package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;

import java.util.ArrayList;
import java.util.List;

public class UserQuestionnairePersistenceStub implements UserQuestionnairePersistence {
    public final List<UserQuestionnaire> questionnaires;

    public UserQuestionnairePersistenceStub() {
        this.questionnaires = new ArrayList<>();
    }

    @Override
    public void saveQuestionnaire(UserQuestionnaire questionnaire) {
        questionnaires.add(questionnaire);
    }

    @Override
    public UserQuestionnaire getQuestionnaire(long accountId) {
        for(int i = 0; i < questionnaires.size(); i++) {
            if(questionnaires.get(i).getAccountId() == accountId) {
                return questionnaires.get(i);
            }
        }
        return null;
    }

    @Override
    public void updateQuestionnaire(UserQuestionnaire questionnaire) {
        for(int i = 0; i < questionnaires.size(); i++) {
            if(questionnaires.get(i).getAccountId() == questionnaire.getAccountId()) {
                questionnaires.set(i, questionnaire);
                break;
            }
        }
    }

    @Override
    public void deleteQuestionnaire(long accountId) {
        for(int i = 0; i < questionnaires.size(); i++) {
            if(questionnaires.get(i).getAccountId() == accountId) {
                questionnaires.remove(i);
                break;
            }
        }
    }

    @Override
    public boolean hasQuestionnaire(long accountId) {
        for(int i = 0; i < questionnaires.size(); i++) {
            if(questionnaires.get(i).getAccountId() == accountId) {
                return true;
            }
        }
        return false;
    }
}
