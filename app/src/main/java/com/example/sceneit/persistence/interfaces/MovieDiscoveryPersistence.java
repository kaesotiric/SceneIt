package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.MoviePreview;

import java.util.List;

/* Movie collections for discovery page. This is for the main page, before the user signs in
* and what we'll use while we don't have the real discovery queue */
public interface MovieDiscoveryPersistence {
    List<MoviePreview> getPopularMovies(int page);
    List<MoviePreview> getNowPlayingMovies(int page);
    List<MoviePreview> getUpcomingMovies(int page);
    List<MoviePreview> searchMovies(String title, int page);
}
