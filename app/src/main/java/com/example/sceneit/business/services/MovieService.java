package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import java.util.List;
import java.util.Objects;

public class MovieService {
    private final MoviePersistence moviePersistence;
    private final TagPersistence tagPersistence;
    private final ActorPersistence actorPersistence;
    private final DirectorPersistence directorPersistence;


    /**
     * Constructs an MovieService instance.
     *
     * @param moviePersistence MoviePersistence interface dependency, must not be null
     * @param tagPersistence TagPersistence interface dependency, must not be null
     * @param actorPersistence ActorPersistence interface dependency, must not be null
     * @param directorPersistence DirectorPersistence interface dependency, must not be null
     */
    public MovieService(MoviePersistence moviePersistence, TagPersistence tagPersistence,
                        ActorPersistence actorPersistence, DirectorPersistence directorPersistence){
        this.moviePersistence = Objects.requireNonNull(moviePersistence);
        this.tagPersistence = Objects.requireNonNull(tagPersistence);
        this.actorPersistence = Objects.requireNonNull(actorPersistence);
        this.directorPersistence = Objects.requireNonNull(directorPersistence);
    }

    @Deprecated
    public MovieService(MoviePersistenceStub moviePersistence){
        this.moviePersistence = moviePersistence;
        this.tagPersistence = null;
        this.actorPersistence = null;
        this.directorPersistence = null;
    }
    // Returns all the movies from our fake db
    public List<Movie> getAllMovies(){
        return moviePersistence.getAllMovies();
    }
    public Movie getMovieById(long movieId){
        return moviePersistence.getMovieById(movieId);
    }
    public List<Movie> getMoviesByDirectorId(long directorId){
        return moviePersistence.getMoviesByDirectorId(directorId);
    }
    public List<MovieTag> getGenreByMovieId(long movieId){
        return moviePersistence.getGenreByMovieId(movieId);
    }
    public List<Director> getDirectorsByMovieId(long movieId){
        return moviePersistence.getDirectorsByMovieId(movieId);
    }
    public List<Actor> getActorsByMovieId(long movieId){
        return moviePersistence.getActorsByMovieId(movieId);
    }


}
