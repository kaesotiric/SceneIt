package com.example.sceneit.business.services.questionnaire;

public class QuestionnaireAlrdyExistException extends RuntimeException {
    public QuestionnaireAlrdyExistException(String message) {
        super(message);
    }
}
