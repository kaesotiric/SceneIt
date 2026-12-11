package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;

import java.util.List;

public interface MoviePersistence {
    SceneItMovie getMovieById(long movieId);
    List<Director> getDirectorsByMovieId(long directorId);
    List<MovieTag>getGenreByMovieId(long movieId);
    List<Actor>getActorsByMovieId(long movieId);
    MoviePreview getRandomMovie();

}
