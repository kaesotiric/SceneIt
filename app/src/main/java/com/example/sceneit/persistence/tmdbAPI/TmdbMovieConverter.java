package com.example.sceneit.persistence.tmdbAPI;

import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.dto.RecommendationCandidate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.model.core.Genre;
import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.Cast;
import uk.co.conoregan.themoviedbapi.model.movies.Credits;
import uk.co.conoregan.themoviedbapi.model.movies.Crew;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.model.people.credits.MovieCrew;

/*This class will take the tmdb objects and then convert it to usable Movie class objects */
public class TmdbMovieConverter {
    private static final String POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500";

    // Converts a tmdb movie to our own movie object
    public MoviePreview convertToMoviePrev(Movie tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        String posterPath = tmdbMovie.getPosterPath(); // Gets the poster path from TMDB
        String posterUrl = null; // URL for movie poster

        if (posterPath != null && !posterPath.isEmpty()) {
            posterUrl = POSTER_BASE_URL + posterPath;
        }

        // Create our own MoviePreview object
        return new MoviePreview(
                tmdbMovie.getId(),
                tmdbMovie.getTitle(),
                tmdbMovie.getOverview(),
                posterUrl,
                tmdbMovie.getVoteAverage()
        );
    }

    // Converts a db movie to our own movie object
    public MoviePreview convertDBToMoviePrev(MovieDb dbMovie) {
        Objects.requireNonNull(dbMovie);

        String posterPath = dbMovie.getPosterPath(); // Gets the poster path from TMDB
        String posterUrl = null; // URL for movie poster

        if (posterPath != null && !posterPath.isEmpty()) {
            posterUrl = POSTER_BASE_URL + posterPath;
        }

        // Create our own MoviePreview object
        return new MoviePreview(
                dbMovie.getId(),
                dbMovie.getTitle(),
                dbMovie.getOverview(),
                posterUrl,
                dbMovie.getVoteAverage()
        );
    }

    // Converts detailed tmdb movie info into our own SceneItMovie entity
    public SceneItMovie convertToMovie(MovieDb tmdbMovie, long directorId) {
        Objects.requireNonNull(tmdbMovie);
        Integer runtime = tmdbMovie.getRuntime();
        // Checks if the director id is valid
        if (directorId <= 0) {
            throw new InvalidDirectorException("Invalid director ID" + directorId);
        }

        if (runtime == null) {
            throw new IllegalArgumentException("Movie runtime is unavailable");
        }


        return new SceneItMovie(tmdbMovie.getId(), tmdbMovie.getTitle(), directorId,
                Duration.ofMinutes(runtime), tmdbMovie.getOverview());
    }

    // Converts list of tmdb movies into movie previews
    public List<MoviePreview> convertToMoviePreviews(List<Movie> tmdbMovies) {

        Objects.requireNonNull(tmdbMovies);
        List<MoviePreview> previews = new ArrayList<>();

        for (Movie movie : tmdbMovies) {
            previews.add(convertToMoviePrev(movie));
        }

        return previews;
    }

    public List<Director> convertToDirectors(MovieDb tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        // Create the return object
        List<Director> directors = new ArrayList<>();

        // Get the credits list from the movie
        Credits credits = tmdbMovie.getCredits();

        // Now, get the crew list from credits, since that's where the director is
        List<Crew> crewList = credits.getCrew();

        // Now, look for the person whose job is director
        // There may be multiple directors for a movie (ex. The Matrix), so we return a list
        for (Crew crewMember : crewList) {
            String job = crewMember.getJob();

            if (job.equals("Director")) {
                //We found a director, so convert the Crew Member to Director object
                Director director = new Director(crewMember.getId(), crewMember.getName());
                directors.add(director);
            }
        }

        return directors;
    }

    public List<MovieTag> convertToMovieTags(MovieDb tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        // Get the genres list from the movie
        List<Genre> genres = tmdbMovie.getGenres();

        // Return object
        List<MovieTag> tags = new ArrayList<>();

        // Iterate through each genre and add it
        for (Genre genre : genres) {
            MovieTag tag = new MovieTag(genre.getId(), genre.getName());
            tags.add(tag);
        }

        return tags;
    }

    public List<Actor> convertToActors(MovieDb tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        // Create the return object
        List<Actor> actors = new ArrayList<>();

        // Get the credits list from the movie
        Credits credits = tmdbMovie.getCredits();

        // Now, get the cast list from credits
        List<Cast> castList = credits.getCast();

        for (Cast castMember : castList) {
            //NOTE: Not sure if we want to re-do "known for" but this will do for now
            Actor actor = new Actor(castMember.getId(), castMember.getName(), tmdbMovie.getTitle());
            actors.add(actor);
        }

        return actors;
    }
    // Converts a tmdb movie into a recommendation candidate
    public RecommendationCandidate convertToRecommendationCandidate(Movie movie) {
        Objects.requireNonNull(movie);

        return new RecommendationCandidate(
                convertToMoviePrev(movie),
                convertGenreIds(movie.getGenreIds())
        );
    }

    // Converts a list of tmdb movies into recommendation candidates
    public List<RecommendationCandidate> convertToRecommendationCandidates(List<Movie> movies) {
        Objects.requireNonNull(movies);
        List<RecommendationCandidate> candidates = new ArrayList<>();

        for (Movie movie: movies) {
            candidates.add(convertToRecommendationCandidate(movie));
        }

        return candidates;
    }

    // Converts directed movies into recommendation candidates
    public List<RecommendationCandidate> convertDirectorMovies(List<MovieCrew> movies) {
        Objects.requireNonNull(movies);
        List<RecommendationCandidate> candidates = new ArrayList<>();

        for (MovieCrew movie: movies) {
            String posterUrl = null;
            String posterPath = movie.getPosterPath();

            if (posterPath != null && !posterPath.isEmpty()) {
                posterUrl = POSTER_BASE_URL + posterPath;
            }

            MoviePreview preview = new MoviePreview(
                    movie.getId(),
                    movie.getTitle(),
                    movie.getOverview(),
                    posterUrl,
                    movie.getVoteAverage()
            );

            candidates.add(new RecommendationCandidate(
                    preview,
                    convertGenreIds(movie.getGenreIds())
            ));
        }
        return candidates;
    }

    // Converts tmdb genre ids into our Long id format
    private List<Long> convertGenreIds(List<Integer> genreIds) {
        List<Long> convertedIds = new ArrayList<>();

        if (genreIds != null) {
            for (Integer id: genreIds) {
                convertedIds.add(id.longValue());
            }
        }
        return convertedIds;
    }
}
