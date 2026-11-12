package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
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
                1L, "Interstellar", 1L, Duration.ofMinutes(169), // Id, Title, Director, duration
                "A group of astronauts travels through a wormhole to find a new home for humanity."// PlotSummary
        ));

        sceneItMovies.add(new SceneItMovie(
                2L, "Inception", 1L, Duration.ofMinutes(148),
                "A thief enters people's dreams to steal secrets."
        ));

        sceneItMovies.add(new SceneItMovie(
                3L, "Titanic", 2L,  Duration.ofMinutes(195),
                "Two passengers from different social classes fall in love aboard the Titanic."

        ));

        sceneItMovies.add(new SceneItMovie(
                4L, "Barbie", 3L, Duration.ofMinutes(114),
                "Barbie leaves Barbieland and discovers the real world."
        ));

        /*
         * Connect each movie to genres using a HashMap
         * The key is movie ID and value is a list of genre IDs
         * Lets us get a movie's genres without storing genreList inside Movie
         * This is like MovieTag table in a real database
         */
        movieTags.put(1L, new ArrayList<>(Arrays.asList(1L, 3L)));// Interstellar - Sci-Fi, Adventure
        movieTags.put(2L, new ArrayList<>(Arrays.asList(1L, 2L)));// Inception - Sci-Fi, Action
        movieTags.put(3L, new ArrayList<>(Arrays.asList(7L, 8L)));// Titanic - Romance, Drama
        movieTags.put(4L, new ArrayList<>(Arrays.asList(4L, 5L)));// Barbie - Comedy, Fantasy

        /*
         * Connect each movie to actors using another HashMap
         * The key is movie ID and the value is a list of actors appearing in that movie
         * We are using actor names as Strings for now to keep the stub simple
         * Later, we could give actors unique IDs and create a MovieActor relationship table
         * This keeps cast information separate from Movie while still allowing us to retrieve it by movie ID
         */

        // Example:
        // Movie ID 1 is Interstellar and its list contains three main actors in order (1 - Matthew, 2 - Anne, 3, Jessica)

        movieActors.put(1L, new ArrayList<>(Arrays.asList(1L, 2L, 3L))); // Interstellar - Matthew McConaughey, Anne Hathaway, Jessica Chastain
        movieActors.put(2L, new ArrayList<>(Arrays.asList(4L, 5L, 6L))); // Inception - Leonardo DiCaprio, Joseph Gordon-Levitt, Tom Hardy
        movieActors.put(3L, new ArrayList<>(Arrays.asList(4L, 7L, 8L))); // Titanic - Leonardo DiCaprio, Kate Winslet, Billy Zane
        movieActors.put(4L, new ArrayList<>(Arrays.asList(9L, 10L, 11L))); // Barbie - Margot Robbie, Ryan Gosling, America Ferrera
    }

    public SceneItMovie getMovieById(long movieId) {
        for (SceneItMovie sceneItMovie : sceneItMovies) {
            if (sceneItMovie.getMovieId() == movieId) {
                return sceneItMovie;
            }
        }
        return null; // Change to NoMovieFoundException error later
    }

//    public List<SceneItMovie> getAllMovies() {
//        return new ArrayList<>(sceneItMovies); // Returns a copy
//    }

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
//    public List<SceneItMovie> getByGenres(String genre) { // A MovieTag is passed somewhere and converted to a string
//        List<SceneItMovie> results = new ArrayList<>();
//        long genreId = -1;
//        // Will separate later for better design
//        for (MovieTag tags : tagPersistence.getAllTags()) {
//            if (tags.getGenre().equalsIgnoreCase(genre)) { // Essentially what this does is just iterate through tags and matches the string version
//                genreId = tags.getId(); // Then converts or finds its specified ID
//            }
//        }
//        if (genreId == -1) {
//            return results; // Will return an empty list. !!Exception will be thrown later NoMoviesFoundException in a different layer
//        }
//
//        for (SceneItMovie sceneItMovie : sceneItMovies) {
//            List<Long> genres = movieTags.get(sceneItMovie.getMovieId()); // Take each movie's ID and gets their movie tags
//            if (genres != null && genres.contains(genreId)) { // If the list is not null and our list does contain that ID we need
//                results.add(sceneItMovie); // Then add that movie to our search result list
//
//            }
//        }
//        return results;
//    }

    public List<SceneItMovie> getMovieByActor(String actorName) {
        List<SceneItMovie> results = new ArrayList<>();
        long actorId = -1;

        for (Actor actor : actorPersistence.getAllActors()) { // Finds the ID of the given actor name
            if (actor.getName().equalsIgnoreCase(actorName)) {
                actorId = actor.getId();
            }
        }
        for (SceneItMovie sceneItMovie : sceneItMovies) {
            List<Long> actorIDs = movieActors.get(sceneItMovie.getMovieId()); // Take the actor's ID and use it to find the movies they appear in
            if (actorIDs != null && actorIDs.contains(actorId)) { // If the list is not null and our list does contain that ID we need
                results.add(sceneItMovie);
            }
        }
        return results;
    }

    // Retrieves all movies directed by the specified director id
    public List<SceneItMovie> getMoviesByDirectorId(long directorId) {
        List<SceneItMovie> results = new ArrayList<>();

        for (SceneItMovie sceneItMovie : sceneItMovies) {
            if (sceneItMovie.getDirectorId() == directorId) {
                results.add(sceneItMovie);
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
//    @Override
//    public List<SceneItMovie> getMoviesByDirectorName(String directorName) {
//        return Collections.emptyList();
//    }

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

}

