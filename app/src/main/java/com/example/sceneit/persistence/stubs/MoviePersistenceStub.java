package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class MoviePersistenceStub implements MoviePersistence {
    private final List<SceneItMovie> sceneItMovies;
    private final Map<Long, List<Long>> movieTags; // Stores the tags separately
    private final Map<Long, List<Long>> movieActors;
    private final TagPersistence tagPersistence;
    private final ActorPersistence actorPersistence;
    private final DirectorPersistence directorPersistence;

    public MoviePersistenceStub(TagPersistence tagPersistence, ActorPersistence actorPersistence,
                                DirectorPersistence directorPersistence) {
        this.tagPersistence =  Objects.requireNonNull(tagPersistence);
        this.actorPersistence =  Objects.requireNonNull(actorPersistence);
        this.directorPersistence = Objects.requireNonNull(directorPersistence);
        this.sceneItMovies = new ArrayList<>();

        this.movieTags = new HashMap<>();
        this.movieActors = new HashMap<>();

        // I'm not making a HashMap for it yet because each movie will only have 1 director for now. Several directors will be for iteration 2
        // Director IDs: 1 - Christopher Nolan, 2 - James Cameron, 3 - Greta Gerwig

        // Hardcoded Movies!!
        sceneItMovies.add(new SceneItMovie(
                1300968L, "Hunger Games", 1L, Duration.ofMinutes(169), // Id, Title, Director, duration
                "Its the hunger games."// PlotSummary
        ));

        sceneItMovies.add(new SceneItMovie(
                502356L, "Mario Bros Movie", 1L, Duration.ofMinutes(148),
                "Mario! wahoo!"
        ));

        /*
         * Connect each movie to genres using a HashMap
         * The key is movie ID and value is a list of genre IDs
         * Lets us get a movie's genres without storing genreList inside Movie
         * This is like MovieTag table in a real database
         */
        movieTags.put(1300968L, new ArrayList<>(Arrays.asList(1L, 3L)));// Hunger games - Sci-Fi, Adventure
        movieTags.put(502356L, new ArrayList<>(Arrays.asList(1L, 2L)));// Mario Bros Movie - Sci-Fi, Action

        /*
         * Connect each movie to actors using another HashMap
         * The key is movie ID and the value is a list of actors appearing in that movie
         * We are using actor names as Strings for now to keep the stub simple
         * Later, we could give actors unique IDs and create a MovieActor relationship table
         * This keeps cast information separate from Movie while still allowing us to retrieve it by movie ID
         */

        // Example:
        // Movie ID 1300968L is Hunger games and its list contains three main actors in order (1 - Matthew, 2 - Anne, 3, Jessica)

        movieActors.put(1300968L, new ArrayList<>(Arrays.asList(1L, 2L, 3L))); // Hunger games - Matthew McConaughey, Anne Hathaway, Jessica Chastain
        movieActors.put(502356L, new ArrayList<>(Arrays.asList(4L, 5L, 6L))); // Mario Bros Movie - Leonardo DiCaprio, Joseph Gordon-Levitt, Tom Hardy
    }

    public SceneItMovie getMovieById(long movieId) {
        for (SceneItMovie sceneItMovie : sceneItMovies) {
            if (sceneItMovie.getMovieId() == movieId) {
                return sceneItMovie;
            }
        }
        return null; // Change to NoMovieFoundException error later
    }

    // Retrieves all genres associated with a specific movie ID
    public List<MovieTag> getGenreByMovieId(long movieId) {
        List<MovieTag> results = new ArrayList<>();
        List<Long> genreIds = movieTags.get(movieId); // Gets the list of genre IDs associated with given movieID
        if (genreIds == null) {
            return results; // Returns an empty list if the movie has no associated genres
        }
        for (MovieTag tag : tagPersistence.getAllTags()) {// Iterates through all available genres from TagPersistence
            if (genreIds.contains(tag.getId())) {// Checks uf genre ID belongs to specified movie
                results.add(tag);
            }
        }

        return results;

    }

    public List<Actor> getActorsByMovieId(long movieId) {
        List<Actor> results = new ArrayList<>();
        List<Long> actorIds = movieActors.get(movieId); // Gets the list of actor IDs associated with given movieID
        if (actorIds == null) {
            return results; // Returns an empty list if the movie has no known actors
        }
        for (Actor actor : actorPersistence.getAllActors()) {
            if (actorIds.contains(actor.getId())) {
                results.add(actor);
            }
        }

        return results;

    }

    // Retrieves all directors associated with a specific movie ID
    public List<Director> getDirectorsByMovieId(long movieId) {
        List<Director> results = new ArrayList<>();

        // Iterates through all movies to find the matching movie ID
        for (SceneItMovie sceneItMovie : sceneItMovies) {
            if (sceneItMovie.getMovieId() == movieId) {
                long directorId = sceneItMovie.getDirectorId(); // Gets the director ID associated with movie

                for (Director director : directorPersistence.getAllDirectors()) { // Iterates through all available directors
                    if (director.getDirectorId() == directorId) {
                        results.add(director); // Adds the matching director
                    }
                }
            }
        }

        return results; // Returns the directors associated with the movie
    }

    @Override
    public MoviePreview getRandomMovie() {
        if (sceneItMovies == null || sceneItMovies.isEmpty()) {
            return null;
        }

        Random random = new Random();
        int randomIndex = random.nextInt(sceneItMovies.size());
        SceneItMovie movie = sceneItMovies.get(randomIndex);
        return new MoviePreview(movie.getMovieId(), movie.getTitle(), movie.getPlotSummary(), "no poster", 4D);
        //poster and rating don't exist out of api so using placeholders here
    }
}

