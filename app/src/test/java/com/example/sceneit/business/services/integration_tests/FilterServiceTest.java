package com.example.sceneit.business.services.integration_tests;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.services.FilterService;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import org.junit.Before;

import uk.co.conoregan.themoviedbapi.TmdbApi;

public class FilterServiceTest
{
    private FilterService filterService;

    @Before
    public void setup()
    {
        TmdbApi api = new TmdbApi(BuildConfig.TMDB_READ_TOKEN);
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(api);
        TmdbMovieConverter converter = new TmdbMovieConverter();
        MoviePersistence movieDB = new TmdbMoviePersistence(fetcher, converter);
        filterService = new FilterService(movieDB);
    }
}
