package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.ReviewValidationException;

public class ReviewValidators {
    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 5;

    //10k characters ~= 2k words, which should be enough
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

    public static void validateTitle(String title)
    {
        if(title == null || title.isBlank())
            throw new ReviewValidationException(ReviewValidationException.Field.TITLE, "Reviews must have a title.");
    }

}
