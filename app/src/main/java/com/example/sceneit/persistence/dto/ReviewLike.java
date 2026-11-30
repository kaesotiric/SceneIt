package com.example.sceneit.persistence.dto;

import com.example.sceneit.business.domain.entities.LikeType;

public class ReviewLike {
    private final int likes;
    private final int dislikes;
    private final LikeType likeType;

    public ReviewLike(int likes, int dislikes, LikeType likeType) {
        this.likes = likes;
        this.dislikes = dislikes;
        this.likeType = likeType;
    }

    public int getLikes() {
        return likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public LikeType getLikeType() {
        return likeType;
    }
}
