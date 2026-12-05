package com.example.sceneit.business.services.questionnaire;

public class QuestionnaireNotFoundException extends RuntimeException {
    public QuestionnaireNotFoundException(String message) {
        super(message);
    }
}
