package com.example.sceneit.business.domain.validators;

import com.example.sceneit.business.domain.ReviewValidationException;

public class ReviewValidators {
    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 5;


    //We should probably have a max threshold for a review
    //Similar applications have a techincal threshold of 100k characters
    //But at most like 10k chars ~= 2k words which is more than enough (imo)
    public static final int MAX_CHARS = 10000;

    public static void validateRating(int rating){
        if(rating < RATING_MIN)
            throw new ReviewValidationException(ReviewValidationException.Field.RATING,
                    "Review's rating cannot be lower than " + RATING_MIN + ", but is " + rating);
        if(rating > RATING_MAX)
            throw new ReviewValidationException(ReviewValidationException.Field.RATING,
                    "Review's rating cannot be higher than " + RATING_MAX + ", but is " + rating);
    }

    public static void validateContent(String content){
        if(content == null || content.isBlank())
            throw new ReviewValidationException(ReviewValidationException.Field.CONTENT,
                    "Review's content cannot be empty, but is empty");
        if(content.length() > MAX_CHARS)
            throw new ReviewValidationException(ReviewValidationException.Field.CONTENT, "Review body cannot exceed " + MAX_CHARS + " characters.");
    }

}
