package com.example.sceneit.persistence.tmdbAPI;
import java.util.Objects;
public class TmdbMovieDetailsPersistence {
    private final TmdbMovieFetcher fetcher;
    private final TmdbMovieConverter converter;

    public TmdbMovieDetailsPersistence(TmdbMovieFetcher fetcher, TmdbMovieConverter converter) {
        this.fetcher = Objects.requireNonNull(fetcher);
        this.converter = Objects.requireNonNull(converter);
    }
}
