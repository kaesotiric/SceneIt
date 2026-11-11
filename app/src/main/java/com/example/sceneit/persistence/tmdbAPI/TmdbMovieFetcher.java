package com.example.sceneit.persistence.tmdbAPI;

import java.util.List;
import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;
import uk.co.conoregan.themoviedbapi.model.core.Movie;


/*This class will do the communicating to tmdb and fetch the actual movies */
public class TmdbMovieFetcher {

    private static final String LANGUAGE = "en-US";
    private static final String REGION = "CA";
    private final TmdbApi api;
    public TmdbMovieFetcher(TmdbApi api){
        this.api = api;
    }

    public List<Movie> fetchPopularMovies(int page) throws TmdbException { // For reference, 1 page usually returns 20 movies
        return api.getMovieLists().getPopular(LANGUAGE, page,REGION).getResults();
    }

    public List<Movie> fetchUpcomingMovies(int page) throws TmdbException {
        return api.getMovieLists().getUpcoming(LANGUAGE, page, REGION).getResults();
    }

}
