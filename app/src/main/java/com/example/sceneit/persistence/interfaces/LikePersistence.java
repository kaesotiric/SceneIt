package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Like;

public interface LikePersistence {
    void addUpdateLike(Like like);

    void deleteLike(Long accountId, Long reviewId);
}
