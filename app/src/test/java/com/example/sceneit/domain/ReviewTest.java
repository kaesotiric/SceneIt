package com.example.sceneit.domain;

import org.junit.Test;

import static org.junit.Assert.*;

import java.time.Instant;

public class ReviewTest {

    @Test
    public void constructor_shouldAcceptValidInputs(){
        Instant createdAt = Instant.now();
        Instant updatedAt = Instant.now().plusSeconds(100);
        Review review = new Review(1, 1, 1, createdAt, updatedAt, 3, "content");
        assertEquals(1, review.getId());
        assertEquals(1, review.getAccountId());
        assertEquals(1, review.getMovieId());
        assertEquals(createdAt, review.getCreatedAt());
        assertEquals(updatedAt, review.getUpdatedAt());
        assertEquals(3, review.getRating());
        assertEquals("content", review.getContent());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        final Instant instant = Instant.now();
        assertThrows(IllegalArgumentException.class, () -> new Review(0, 1, 1, instant, instant.plusSeconds(100), 3, "content"));
    }

    @Test
    public void constructor_shouldRejectInvalidAccountId(){
        final Instant instant = Instant.now();
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 0, 1, instant, instant.plusSeconds(100), 3, "content"));
    }

    @Test
    public void constructor_shouldRejectInvalidMovieId(){
        final Instant instant = Instant.now();
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 0, instant, instant.plusSeconds(100), 3, "content"));
    }

    @Test
    public void constructor_shouldRejectNullCreationTime(){
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, null, Instant.now(), 3, "content"));
    }

    @Test
    public void constructor_shouldRejectNullUpdateTime(){
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, Instant.now(), null, 3, "content"));
    }

    @Test
    public void constructor_shouldRejectCreationTimeAfterUpdateTime(){
        final Instant createdAt = Instant.now();
        final Instant updatedAt = createdAt.minusSeconds(100);
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, createdAt, updatedAt, 3, "content"));
    }

    @Test
    public void constructor_shouldRejectRatingOutsideRange(){
        final Instant instant = Instant.now();
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, instant, instant.plusSeconds(100), Review.RATING_MAX + 1, "content"));
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, instant, instant.plusSeconds(100), Review.RATING_MIN - 1, "content"));
    }

    @Test
    public void constructor_shouldAcceptRatingAtRange(){
        Instant instant = Instant.now();
        Review reviewMaxRating = new Review(1, 1, 1, instant, instant.plusSeconds(100), Review.RATING_MAX, "content");
        assertEquals(Review.RATING_MAX, reviewMaxRating.getRating());
        Review reviewMinRating = new Review(1, 1, 1, instant, instant.plusSeconds(100), Review.RATING_MIN, "content");
        assertEquals(Review.RATING_MIN, reviewMinRating.getRating());
    }

    @Test
    public void constructor_shouldRejectEmptyContent(){
        final Instant instant = Instant.now();
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, instant, instant.plusSeconds(100), 3, null));
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 1, 1, instant, instant.plusSeconds(100), 3, ""));
    }

}
