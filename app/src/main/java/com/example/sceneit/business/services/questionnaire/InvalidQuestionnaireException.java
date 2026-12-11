package com.example.sceneit.business.services.questionnaire;

public class InvalidQuestionnaireException extends RuntimeException {
    public InvalidQuestionnaireException(String message) {
        super(message);
    }
}
