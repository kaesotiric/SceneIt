package com.example.sceneit.business.domain.entities;

public enum LikeType {
    LIKE,
    DISLIKE;

    public static LikeType fromString(String value) {
        if (value == null) {
            return null;
        }
        return LikeType.valueOf(value.toUpperCase());
    }
}
