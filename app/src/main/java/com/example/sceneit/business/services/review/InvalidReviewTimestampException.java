package com.example.sceneit.business.services.review;

public class InvalidReviewTimestampException extends RuntimeException {
    public InvalidReviewTimestampException(String message) {
        super(message);
    }
}
