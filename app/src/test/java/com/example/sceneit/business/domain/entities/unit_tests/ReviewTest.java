package com.example.sceneit.business.domain.entities.unit_tests;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Review;

import java.time.Instant;

public class ReviewTest {

    @Test
    public void constructor_shouldAcceptValidInputs(){
        Instant createdAt = Instant.now();
        Instant updatedAt = Instant.now().plusSeconds(100);
        Review review = new Review(1L, 1, 1, createdAt, updatedAt, 3, "content");
        assertEquals(1, review.getId());
        assertEquals(1, review.getAccountId());
        assertEquals(1, review.getMovieId());
        assertEquals(createdAt, review.getCreatedAt());
        assertEquals(updatedAt, review.getUpdatedAt());
        assertEquals(3, review.getRating());
        assertEquals("content", review.getContent());
    }

}
