package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.mockito.Mockito.mock;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.services.FilterService;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import org.junit.Before;
import org.junit.runner.RunWith;

import uk.co.conoregan.themoviedbapi.TmdbApi;


@RunWith(AndroidJUnit4.class)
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
