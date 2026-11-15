package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;

import java.util.List;
import java.util.Objects;
/* Handles the business logic */
// TODO: select home page movies
// TODO: NEEDS TO BE REFACTORED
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

    // Returns all the movies from our fake db
    public List<SceneItMovie> getAllMovies(){
        MoviePersistenceStub movieStub = new MoviePersistenceStub(new TagPersistenceStub(), new ActorPersistenceStub(), new DirectorPersistenceStub());
        return movieStub.getAllMovies();
    }
    public SceneItMovie getMovieById(long movieId){
        return moviePersistence.getMovieById(movieId);
    }
//    public List<SceneItMovie> getMoviesByDirectorId(long directorId){
//        return moviePersistence.getMoviesByDirectorId(directorId);
//    }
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
