package com.example.sceneit.application;


import com.example.sceneit.persistence.ActorPersistenceStub;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.TagPersistenceStub;


// the one place that creates services and selects stub vs real persistence
public class Services {
    private static MovieService movieService = null;

    //creates the service the first time, then hands it to every screen the same one
    public static synchronized MovieService getMovieService(){
        if(movieService == null){
            movieService = new MovieService(new MoviePersistenceStub(new TagPersistenceStub(), new ActorPersistenceStub()));
        }

        return movieService;
    }

}
