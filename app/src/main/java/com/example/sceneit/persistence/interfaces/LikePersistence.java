package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Like;

public interface LikePersistence {
    void addLike(Like like);

    void updateLike(Like like);

    void deleteLike(Long accountId, Long reviewId);
}
