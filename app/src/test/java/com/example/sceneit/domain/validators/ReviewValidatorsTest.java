package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.ReviewValidationException;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReviewValidatorsTest {

    @Test
    public void validateRating_shouldAcceptValidRating(){
        // if no exception thrown, passes the test, since there are no return values
        ReviewValidators.validateRating((ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2);
    }

    @Test
    public void validateRating_shouldAcceptRatingAtBoundary(){
        ReviewValidators.validateRating(ReviewValidators.RATING_MIN);
        ReviewValidators.validateRating(ReviewValidators.RATING_MAX);
    }

    @Test
    public void validateRating_shouldRejectInvalidRating(){
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateRating(ReviewValidators.RATING_MIN -1));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateRating(ReviewValidators.RATING_MAX + 1));
    }

    @Test
    public void validateContent_shouldAcceptValidContent(){
        // if no exception thrown, passes the test, since there are no return values
        ReviewValidators.validateContent("This is a good movie worth to watch");
    }

    @Test
    public void validateContent_shouldRejectEmptyContent(){
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent(null));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent(""));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent("   "));
    }

}
