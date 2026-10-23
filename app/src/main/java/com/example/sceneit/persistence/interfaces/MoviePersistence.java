package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.business.domain.entities.MovieTag;

import java.util.List;

public interface MoviePersistence {

    List<Movie> getAllMovies();

    Movie getMovieById(long movieId);

    List<Movie> getByGenres(String genre);

    List<Movie> getMovieByActor(String actorName);
    List<Movie> getMoviesByDirectorId(long directorId);
    List<Director> getDirectorsByMovieId(long directorId);

    List<MovieTag>getGenreByMovieId(long movieId);
    List<Actor>getActorsByMovieId(long movieId);
    List<Movie> getMoviesByDirectorName(String directorName);


}
