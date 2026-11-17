package com.example.sceneit.persistence.tmdbAPI;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.persistence.MovieRetrievalException;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class TmdbMovieDiscoveryPersistence implements MovieDiscoveryPersistence {
    private final TmdbMovieFetcher fetcher;
    private final TmdbMovieConverter converter;
    public TmdbMovieDiscoveryPersistence(TmdbMovieFetcher fetcher, TmdbMovieConverter converter) {
        this.fetcher = Objects.requireNonNull(fetcher);
        this.converter = Objects.requireNonNull(converter);
    }

    @Override
    public List<MoviePreview> getPopularMovies(int page) {
        try {
            return converter.convertToMoviePreviews(fetcher.fetchPopularMovies(page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve popular movies", e);
        }
    }
    @Override
    public List<MoviePreview> getNowPlayingMovies(int page) {
        try {
            return converter.convertToMoviePreviews(fetcher.fetchNowPlayingMovies(page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve now playing movies", e);
        }
    }
    @Override
    public List<MoviePreview> getUpcomingMovies(int page) {
        try {
            return converter.convertToMoviePreviews(fetcher.fetchUpcomingMovies(page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve upcoming movies", e);
        }
    }
    @Override
    public List<MoviePreview> searchMovies(String title, int page){
        try{
            return converter.convertToMoviePreviews(fetcher.fetchSearchMovies(title, page));
        }catch(TmdbException e){
            throw new MovieRetrievalException("Unable to search movies", e);
        }
    }
}
