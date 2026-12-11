package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.persistence.interfaces.LikePersistence;

import java.util.ArrayList;
import java.util.List;

public class LikePersistenceStub implements LikePersistence {
    public final List<Like> likes;

    public LikePersistenceStub() {
        this.likes = new ArrayList<>();
    }

    @Override
    public void addUpdateLike(Like like) {
        boolean found = false;
        for (int i = 0; i < likes.size(); i++) {
            Like l = likes.get(i);
            if (l.getAccountId() == like.getAccountId() && l.getReviewId() == like.getReviewId()) {
                likes.set(i, like);
                found = true;
                break;
            }
        }
        if(!found) {
            likes.add(like);
        }
    }

    @Override
    public void deleteLike(Long accountId, Long reviewId) {
        for (int i = 0; i < likes.size(); i++) {
            Like l = likes.get(i);
            if (l.getAccountId() == accountId && l.getReviewId() == reviewId) {
                likes.remove(i);
                break;
            }
        }
    }

    public List<Like> getLikes() {
        return likes;
    }
}
