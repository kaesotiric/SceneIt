package com.example.sceneit.business.dto;

import com.example.sceneit.business.domain.entities.MoviePreview;

import java.util.List;
import java.util.Objects;

/* Holds movie preview w additional info needed for recommendations
*  since our MoviePreview is mostly responsible for representing basic
*  movie info and it doesn't have genreIDS this will wrap it additional info for recs */
public class RecommendationCandidate {

    private final MoviePreview movie;
    private final List<Long> genreIds;

    public RecommendationCandidate(MoviePreview movie, List<Long> genreIds) {
        this.movie = Objects.requireNonNull(movie);
        this.genreIds = List.copyOf(genreIds);
    }

    public MoviePreview getMovie() {
        return movie;
    }

    public long getMovieId() {
        return movie.getMovieId();
    }

    public List<Long> getGenreIds() {
        return genreIds;
    }
}