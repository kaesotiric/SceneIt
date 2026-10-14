package com.example.sceneit.persistence;

import com.example.sceneit.domain.Review;

import java.util.ArrayList;
import java.util.List;

public interface ReviewPersistence {

    void addReview(Review review);

    ArrayList<Review> getReviewsByMovieID(int movieID);

}
