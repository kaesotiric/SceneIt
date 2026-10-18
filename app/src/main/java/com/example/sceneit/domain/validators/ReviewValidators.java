package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.ReviewValidationException;
import com.example.sceneit.domain.entities.Review;

public class ReviewValidators {

    public static void validateRating(int rating){
        if(rating < Review.RATING_MIN)
            throw new ReviewValidationException(ReviewValidationException.Field.RATING,
                    "Review's rating cannot be lower than " + Review.RATING_MIN + ", but is " + rating);
        if(rating > Review.RATING_MAX)
            throw new ReviewValidationException(ReviewValidationException.Field.RATING,
                    "Review's rating cannot be higher than " + Review.RATING_MAX + ", but is " + rating);
    }

    public static void validateContent(String content){
        if(content == null || content.isBlank())
            throw new ReviewValidationException(ReviewValidationException.Field.CONTENT,
                    "Review's content cannot be empty, but is empty");
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

}
