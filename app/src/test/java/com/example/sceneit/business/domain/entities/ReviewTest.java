package com.example.sceneit.business.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;

import java.time.Instant;

public class ReviewTest {

    @Test
    public void constructor_shouldAcceptValidInputs_forMovieReviews(){
        Instant createdAt = Instant.now();
        Instant updatedAt = Instant.now().plusSeconds(100);
        Review review = new Review(1L, 1L, null, 1L, createdAt, updatedAt, 3, "content");
        assertEquals(1, review.getId());
        assertEquals(1, review.getAccountId());
        assertNull(review.getParentReviewId());
        assertEquals(Long.valueOf(1L), review.getMovieId());
        assertEquals(createdAt, review.getCreatedAt());
        assertEquals(updatedAt, review.getUpdatedAt());
        assertEquals(Integer.valueOf(3), review.getRating());
        assertEquals("content", review.getContent());
    }

    @Test
    public void constructor_shouldAcceptValidInputs_forReviewComments(){
        Instant createdAt = Instant.now();
        Instant updatedAt = Instant.now().plusSeconds(100);
        Review review = new Review(2L, 1L, 1L, null, createdAt, updatedAt, null, "content");
        assertEquals(2L, review.getId());
        assertEquals(1L, review.getAccountId());
        assertEquals(Long.valueOf(1L), review.getParentReviewId());
        assertNull(review.getMovieId());
        assertEquals(createdAt, review.getCreatedAt());
        assertEquals(updatedAt, review.getUpdatedAt());
        assertNull(review.getRating());
        assertEquals("content", review.getContent());
    }

}
