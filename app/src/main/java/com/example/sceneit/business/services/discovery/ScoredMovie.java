package com.example.sceneit.business.services.discovery;

import com.example.sceneit.business.dto.RecommendationCandidate;

import java.util.Objects;

// Holds a recommendation candidate w calculated score
public class ScoredMovie {

    private final RecommendationCandidate candidate;
    private final int score;

    public ScoredMovie(RecommendationCandidate candidate, int score) {
        this.candidate = Objects.requireNonNull(candidate);
        this.score = score;
    }

    public RecommendationCandidate getCandidate() {
        return candidate;
    }
    public int getScore() {
        return score;
    }
}