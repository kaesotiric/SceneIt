package com.example.sceneit.persistence.tmdbAPI;

import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.MovieResultsPage;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;
import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.appendtoresponse.MovieAppendToResponse;

/*This class will do the communicating to tmdb and fetch the actual movies */
public class TmdbMovieFetcher {

    private static final String LANGUAGE = "en-US";
    private static final String REGION = "CA";
    private final TmdbApi api;
    public TmdbMovieFetcher(TmdbApi api){
        this.api = Objects.requireNonNull(api);
    }

    // Fetch detailed information about one movie and credits. **We'll use the credits to get the directorId**
    public MovieDb fetchMovieById(int movieId) throws TmdbException {
        return api.getMovies().getDetails(movieId, LANGUAGE, MovieAppendToResponse.CREDITS);
    }

    public List<Movie> fetchPopularMovies(int page) throws TmdbException { // For reference, 1 page usually returns 20 movies
        return api.getMovieLists().getPopular(LANGUAGE, page,REGION).getResults();
    }

    public List<Movie> fetchUpcomingMovies(int page) throws TmdbException {
        return api.getMovieLists().getUpcoming(LANGUAGE, page, REGION).getResults();
    }

    public List<Movie> fetchNowPlayingMovies(int page) throws TmdbException {
        return api.getMovieLists().getNowPlaying(LANGUAGE, page, REGION).getResults();
    }
    // Each parameter in order: title is the query movie named entered by user, adult content, lang, releaseYear, page, reg, year
    public List<Movie> fetchSearchMovies(String title, int page) throws TmdbException {
        // Searches tmdb api for movie titles matching the users input
        MovieResultsPage results = api.getSearch().searchMovie(title, false, LANGUAGE, null, page, REGION, null);
        return results.getResults();
    }

}
