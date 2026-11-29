package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Like;

import java.util.List;

public interface LikePersistence {
    void addLike(Like like);

    List<Like> getLikesByReviewId(long reviewId);

    void updateLike(Like like);

    Long getAuthorIdByReviewId(long reviewId);
}
