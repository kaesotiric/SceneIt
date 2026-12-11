package com.example.sceneit.persistence.tmdbAPI;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.MovieResultsPage;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;
import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.appendtoresponse.MovieAppendToResponse;
import uk.co.conoregan.themoviedbapi.model.people.credits.MovieCredits;
import uk.co.conoregan.themoviedbapi.model.people.credits.MovieCrew;
import uk.co.conoregan.themoviedbapi.tools.builders.discover.DiscoverMovieParamBuilder;
import uk.co.conoregan.themoviedbapi.tools.sortby.DiscoverMovieSortBy;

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

    // Fetches movies matching any of the given genre ids
    public List<Movie> fetchMoviesByGenreIds(List<Long> genreIds, int page) throws TmdbException {

        // Avoids making an unnecessary api request w no genre ids
        if (genreIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Extends the common builder w genre filters
        DiscoverMovieParamBuilder builder = createDiscoverBuilder(page)
                .withGenres(convertIds(genreIds), true);

        return api.getDiscover().getMovie(builder).getResults(); // Sends completed discovery request to tmdb
    }

    // Fetches movies starring any of the given actors
    public List<Movie> fetchMoviesByActorIds(List<Long> actorIds, int page) throws TmdbException {

        if (actorIds.isEmpty()) {
            return Collections.emptyList();
        }

        DiscoverMovieParamBuilder builder = createDiscoverBuilder(page)
                .withCast(convertIds(actorIds), true);

        return api.getDiscover().getMovie(builder).getResults();
    }

    // Fetches movies directed by the given director
    public List<MovieCrew> fetchMoviesByDirectorId(long directorId)
            throws TmdbException {

        MovieCredits credits = api.getPeople()
                .getMovieCredits(Math.toIntExact(directorId), LANGUAGE);

        List<MovieCrew> directedMovies = new ArrayList<>();

        for (MovieCrew movie : credits.getCrew()) {

            // Only includes movies the person directed
            if ("Director".equals(movie.getJob())) {
                directedMovies.add(movie);
            }
        }
        return directedMovies;
    }

    // Fetches movies related to a given movie
    public List<Movie> fetchRecommendedMovies(long movieId, int page) throws TmdbException {

        return api.getMovies()
                .getRecommendations(Math.toIntExact(movieId), LANGUAGE, page)
                .getResults();
    }

    /**
     * Uses the builder design pattern provided by the tmdb library to
     * initialize common movie discovery params. Allows diff
     * fetch methods to add their own filters, such as genres or actors,
     * without duplicating config code. Makes it easier to reuse
     */
    private DiscoverMovieParamBuilder createDiscoverBuilder(int page) {

        return new DiscoverMovieParamBuilder()
                .language(LANGUAGE)
                .region(REGION)
                .page(page)
                .includeAdult(false)
                .sortBy(DiscoverMovieSortBy.POPULARITY_DESC);
    }

    // Converts Long ids to Integer ids required by tmdb
    private List<Integer> convertIds(List<Long> ids) {
        List<Integer> convertedIds = new ArrayList<>();

        for (Long id: ids) {
            convertedIds.add(Math.toIntExact(id));
        }
        return convertedIds;
    }
}
