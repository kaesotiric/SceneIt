package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.ReviewValidationException;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReviewValidatorsTest {

    @Test
    public void validateRating_shouldAcceptValidRating(){
        // if no exception thrown, passes the test, since there are no return values
        ReviewValidators.validateRating((ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2);
        ReviewValidators.validateRating(2);
        ReviewValidators.validateRating(4);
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
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateRating(-1));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateRating(Integer.MAX_VALUE));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateRating(Integer.MIN_VALUE));
    }

    @Test
    public void validateContent_shouldAcceptValidContent(){
        // if no exception thrown, passes the test, since there are no return values
        ReviewValidators.validateContent("This is a good movie worth to watch");
        ReviewValidators.validateContent("I ReAlLy LiKeD ThIs MoVIe!!1!!1");
        ReviewValidators.validateContent("movie.");
        ReviewValidators.validateContent("01111001 01101111 01110101 00100000 01101010 01110101 01110011 01110100 00100000 " +
                "01101100 01101111 01110011 01110100 00100000 01110100 01101000 01100101 00100000 01100111 " +
                "01100001 01101101 01100101 00101110");
    }

    @Test
    public void validateContent_shouldRejectEmptyContent(){
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent(null));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent(""));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent("   "));
    }

    @Test
    public void validateContent_shouldRejectTooManyChars()
    {
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent("a".repeat(ReviewValidators.MAX_CHARS + 1)));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateContent("a".repeat(Integer.MAX_VALUE)));
    }

    @Test
    public void validateTitle_shouldAcceptValidTitle()
    {
        ReviewValidators.validateTitle("That was a movie");
        ReviewValidators.validateTitle("The greatest movie of all time");
        ReviewValidators.validateTitle("A");
        ReviewValidators.validateTitle("Movie Mov1e");
        ReviewValidators.validateTitle("       A        ");
    }

    @Test
    public void validateTitle_shouldRejectEmptyTitle()
    {
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateTitle(null));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateTitle(""));
        assertThrows(ReviewValidationException.class, () -> ReviewValidators.validateTitle("   "));
    }
}
