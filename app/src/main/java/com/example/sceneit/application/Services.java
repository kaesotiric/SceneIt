package com.example.sceneit.application;


import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.ActorPersistenceStub;
import com.example.sceneit.persistence.DirectorPersistenceStub;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.TagPersistenceStub;


// the one place that creates services and selects stub vs real persistence
public class Services {
    private static MovieService movieService = null;

    //creates the service the first time, then hands it to every screen the same one
    public static synchronized MovieService getMovieService(){
        if(movieService == null){
            //one of each stub, shared so movie service and movie stub use the same data
            TagPersistenceStub tags = new TagPersistenceStub();
            ActorPersistenceStub actors = new ActorPersistenceStub();
            DirectorPersistenceStub directors = new DirectorPersistenceStub();
            movieService = new MovieService(new MoviePersistenceStub(tags, actors, directors), tags, actors, directors);
        }

        return movieService;
    }

}
