package com.example.sceneit.persistence.reals;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.persistence.interfaces.LikePersistence;

import java.util.List;

public class LikePersistenceReal implements LikePersistence {
    @Override
    public void addLike(Like like) {

    }

    @Override
    public List<Like> getLikesByReviewId(long reviewId) {
        return null;
    }

    @Override
    public void updateLike(Like like) {

    }

    @Override
    public Long getAuthorIdByReviewId(long reviewId) {
        return 0L;
    }
}
