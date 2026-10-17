package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.MovieTag;
import com.example.sceneit.domain.entities.Movie;
import com.example.sceneit.domain.Actor;

import java.lang.reflect.Array;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class MoviePersistenceStub {
    public final ArrayList<Movie> movies;
    public final ArrayList<MovieTag> tags;
    public final ArrayList<Actor> actors;

    public final HashMap<Integer, ArrayList<Integer>> movieTags; // Stores the tags separately
    public final HashMap<Integer, ArrayList<Integer>> movieActors;


    public MoviePersistenceStub() {
        this.movies = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.actors = new ArrayList<>();

        this.movieTags = new HashMap<>();
        this.movieActors = new HashMap<>();

        // Hardcoded genres - multiple movies will ref the same MovieTags and will make it easier for testing later for retrieving and
        // filtering movies by genre without a real db yet
        tags.add(new MovieTag(1, "Sci-Fi"));
        tags.add(new MovieTag(2, "Action"));
        tags.add(new MovieTag(3, "Adventure"));
        tags.add(new MovieTag(4, "Comedy"));
        tags.add(new MovieTag(5, "Fantasy"));
        tags.add(new MovieTag(6, "Crime"));
        tags.add(new MovieTag(7, "Romance"));
        tags.add(new MovieTag(8, "Drama"));

        // Hardcoded actors
        actors.add(new Actor(1, "Matthew McConaughey", "Known for Interstellar and Dallas Buyers Club"));
        actors.add(new Actor(2, "Anne Hathaway", "Known for Interstellar and The Devil Wears Prada"));
        actors.add(new Actor(3, "Jessica Chastain", "Known for Interstellar and The Martian"));
        actors.add(new Actor(4, "Leonardo DiCaprio", "Known for Inception and Titanic"));
        actors.add(new Actor(5, "Joseph Gordon-Levitt", "Known for Inception and 500 Days of Summer"));
        actors.add(new Actor(6, "Tom Hardy", "Known for Inception and Venom"));
        actors.add(new Actor(7, "Kate Winslet", "Known for Titanic"));
        actors.add(new Actor(8, "Billy Zane", "Known for Titanic"));
        actors.add(new Actor(9, "Margot Robbie", "Known for Barbie"));
        actors.add(new Actor(10, "Ryan Gosling", "Known for Barbie"));
        actors.add(new Actor(11, "America Ferrera", "Known for Barbie"));

        // Hardcoded Movies!!
        movies.add(new Movie(
                1L, "Interstellar", "Christopher Nolan", Duration.ofHours(1), // Id, Title, Director, duration
                "A group of astronauts travels through a wormhole to find a new home for humanity."// PlotSummary
        ));

        movies.add(new Movie(
                2, "Inception", "Christopher Nolan", 148.0f,
                "A thief enters people's dreams to steal secrets."
        ));

        movies.add(new Movie(
                3, "Titanic", "James Cameron", 195.0f,
                "Two passengers from different social classes fall in love aboard the Titanic."

        ));

        movies.add(new Movie(
                4, "Barbie", "Greta Gerwig", 114.0f,
                "Barbie leaves Barbieland and discovers the real world."
        ));

        /*
         * Connect each movie to genres using a HashMap
         * The key is movie ID and value is a list of genre IDs
         * Lets us get a movie's genres without storing genreList inside Movie
         * This is like MovieTag table in a real database
         */
        movieTags.put(1, new ArrayList<>(Arrays.asList(1, 3)));// Interstellar - Sci-Fi, Adventure
        movieTags.put(2, new ArrayList<>(Arrays.asList(1, 2)));// Inception - Sci-Fi, Action
        movieTags.put(3, new ArrayList<>(Arrays.asList(7, 8)));// Titanic - Romance, Drama
        movieTags.put(4, new ArrayList<>(Arrays.asList(4, 5)));// Barbie - Comedy, Fantasy

        /*
         * Connect each movie to actors using another HashMap
         * The key is movie ID and the value is a list of actors appearing in that movie
         * We are using actor names as Strings for now to keep the stub simple
         * Later, we could give actors unique IDs and create a MovieActor relationship table
         * This keeps cast information separate from Movie while still allowing us to retrieve it by movie ID
         */

        // Example:
        // Movie ID 1 is Interstellar and its list contains three main actors in order (1 - Matthew, 2 - Anne, 3, Jessica)

        movieActors.put(1, new ArrayList<>(Arrays.asList(1, 2, 3))); // Interstellar - Matthew McConaughey, Anne Hathaway, Jessica Chastain
        movieActors.put(2, new ArrayList<>(Arrays.asList(4, 5, 6))); // Inception - Leonardo DiCaprio, Joseph Gordon-Levitt, Tom Hardy
        movieActors.put(3, new ArrayList<>(Arrays.asList(4, 7, 8))); // Titanic - Leonardo DiCaprio, Kate Winslet, Billy Zane
        movieActors.put(4, new ArrayList<>(Arrays.asList(9, 10, 11))); // Barbie - Margot Robbie, Ryan Gosling, America Ferrera
    }

    public Movie getMovieByID(int id) {
        for (Movie movie : movies) {
            if (movie.getId() == id) {
                return movie;
            }
        }
        return null; // Change to NoMovieFoundException error later
    }

    public ArrayList<Movie> getAllMovies() {
        return this.movies;
    }

    public ArrayList<Movie> getByGenres(String genre) { // A MovieTag is passed somewhere and converted to a string
        ArrayList<Movie> results = new ArrayList<>();
        long genreId = -1;

        // Will separate later for better design
        for (MovieTag tags : tags) {
            if (tags.getGenre().equalsIgnoreCase(genre)) { // Essentially what this does is just iterate through tags and matches the string version
                genreId = tags.getId(); // Then converts or finds its specified ID
            }
        }
        if (genreId == -1) {
            return results; // Will return an empty list. !!Exception will be thrown later NoMoviesFoundException in a different layer
        }

        for (Movie movie : movies) {
            ArrayList<Integer> genres = movieTags.get(movie.getId()); // Take each movie's ID and gets their movie tags
            if (genres != null && genres.contains(genreId)) { // If the list is not null and our list does contain that ID we need
                results.add(movie); // Then add that movie to our search result list

            }
        }
        return results;
    }


    public ArrayList<Movie> getActorsByMovie(String actorName) {
        ArrayList<Movie> results = new ArrayList<>();
        long actorId = -1;

        for (Actor actor : actors) { // Finds the ID of the given actor name
            if (actor.getName().equalsIgnoreCase(actorName)) {
                actorId = actor.getId();
            }
        }
        for (Movie movie : movies) {
            ArrayList<Integer> actorIDs = movieActors.get(movie.getMovieId()); // Take the actor's ID and use it to find the movies they appear in
            if (actorIDs != null && actorIDs.contains(actorId)) { // If the list is not null and our list does contain that ID we need
                results.add(movie);
            }
        }
        return results;
    }
}

