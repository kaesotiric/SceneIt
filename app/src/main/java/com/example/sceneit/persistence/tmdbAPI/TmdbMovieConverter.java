package com.example.sceneit.persistence.tmdbAPI;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.MovieTag;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.Credits;
import uk.co.conoregan.themoviedbapi.model.movies.Crew;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;

/*This class will take the tmdb objects and then convert it to usable Movie class objects */
public class TmdbMovieConverter {
    private static final String POSTER_BASE_URL =  "https://image.tmdb.org/t/p/w500";

    //We don't have a great way to get director ID
    //So create a global counter
    //TODO: Either come up with a better way or add a check to make sure the same director does not have a differing ID each time
    private static int directorIDCount = 1;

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
    // Converts detailed tmdb movie info into our own SceneItMovie entity
    public SceneItMovie convertToMovie(MovieDb tmdbMovie, long directorId) {
        Objects.requireNonNull(tmdbMovie);
        Integer runtime = tmdbMovie.getRuntime();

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

    //TODO: Converts TMDB crew members with the Director
    public List<Director> convertToDirectors(MovieDb tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        //Create the return object
        List<Director> directors = new ArrayList<>();

        //Get the credits list from the movie
        Credits credits = tmdbMovie.getCredits();

        //Now, get the crew list from credits, since that's where the director is
        List<Crew> crewList = credits.getCrew();

        //Now, look for the person who's job is director
        //There may be multiple directors for a movie (ex. The Matrix), so we return a list
        for(Crew crewMember : crewList)
        {
            String job = crewMember.getJob();

            if(job.equals("Director"))
            {
                //We found a director, so convert the Crew Member to Director object
                Director director = new Director(directorIDCount, crewMember.getName());
                directors.add(director);
                directorIDCount++; //Update the global counter
            }
        }

        return directors;
    }

    //TODO: Converts TMDB genres into our MovieTags entities
    public List<MovieTag> convertToMovieTags(MovieDb tmdbMovie) {
        return null;
    }
    //TODO: Converts TMDB cast members into our Actor entities
    public List<Actor> convertToActors(MovieDb tmdbMovie) {
        return null;
    }
}
