package com.example.sceneit.persistence;

import com.example.sceneit.R;
import com.example.sceneit.domain.entities.MovieTag;
import com.example.sceneit.domain.entities.Movie;

import java.util.ArrayList;
import java.util.Arrays;

public class MoviePersistenceStub implements MoviePersistence {
    public final ArrayList<Movie> movies;
    public final ArrayList<MovieTag> tags;

    public MoviePersistenceStub(){
        this.movies = new ArrayList<>();
        this.tags = new ArrayList<>();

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


        // Hardcoded Movies!!
        movies.add(new Movie(
                1, "Interstellar", R.drawable.interstellar, "Christopher Nolan", 169.0f, // Id, Title, Director, duration
                "A group of astronauts travels through a wormhole to find a new home for humanity.", // PlotSummary
                new ArrayList<>(Arrays.asList(tags.get(0), tags.get(2))), // MovieTags
                new ArrayList<>(Arrays.asList("Matthew McConaughey", "Anne Hathaway", "Jessica Chastain")) // Main actors
        ));

        movies.add(new Movie(
                2, "Inception", R.drawable.inception, "Christopher Nolan", 148.0f,
                "A thief enters people's dreams to steal secrets.",
                new ArrayList<>(Arrays.asList(tags.get(0), tags.get(1))),
                new ArrayList<>(Arrays.asList("Leonardo DiCaprio", "Joseph Gordon-Levitt", "Tom Hardy"))
        ));

        movies.add(new Movie(
                3, "Titanic", R.drawable.titanic, "James Cameron", 195.0f,
                "Two passengers from different social classes fall in love aboard the Titanic.",
                new ArrayList<>(Arrays.asList(tags.get(6), tags.get(7))),
                new ArrayList<>(Arrays.asList("Leonardo DiCaprio", "Kate Winslet", "Billy Zane"))
        ));

        movies.add(new Movie(
                4, "Barbie", R.drawable.barbie, "Greta Gerwig", 114.0f,
                "Barbie leaves Barbieland and discovers the real world.",
                new ArrayList<>(Arrays.asList(tags.get(3), tags.get(4))),
                new ArrayList<>(Arrays.asList("Margot Robbie", "Ryan Gosling", "America Ferrera"))
        ));
    }

    public Movie getMovieByID(int id){
        for(Movie movie: movies){
            if(movie.getId() == id){
                return movie;
            }
        }
        return null; // Change to NoMovieFoundException error later
    }

    public ArrayList<Movie> getAllMovies(){
        return this.movies;
    }
}
