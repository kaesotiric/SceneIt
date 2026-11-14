package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;

import java.util.List;

//TODO: Left the other methods commented for now as I try to figure out what I'm gonna do with them
public interface MoviePersistence {

//    List<SceneItMovie> getAllMovies();

    SceneItMovie getMovieById(long movieId);

//    List<Movie> getByGenres(String genre);

//    List<Movie> getMovieByActor(String actorName);
//    List<Movie> getMoviesByDirectorId(long directorId);
    List<Director> getDirectorsByMovieId(long directorId);

    List<MovieTag>getGenreByMovieId(long movieId);
    List<Actor>getActorsByMovieId(long movieId);
//    List<Movie> getMoviesByDirectorName(String directorName);


}
