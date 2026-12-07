package com.example.sceneit.persistence.stubs;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import java.util.ArrayList;
import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.Movie;

public class TMDBMovieFetcherStub extends TmdbMovieFetcher {

    public TMDBMovieFetcherStub() {
        super(new TmdbApi("fakeToken6767"));
    }

    @Override
    public List<Movie> fetchSearchMovies(String title, int page){
        List<Movie> movies = new ArrayList<>();
        if (title.equalsIgnoreCase("Fight Club")) {
            movies.add(createMovie(550, "Fight Club"));
        } else if (title.equalsIgnoreCase("Movie")) {
            for (int i=0; i < 20; i++){
                movies.add(createMovie(i+1, "Movie " + i));
            }
        }
        return movies;
    }

    // Create fake tmdb movie data
    private Movie createMovie(int id, String title) {
        Movie movie = new Movie();
        movie.setId(id);
        movie.setTitle(title);
        movie.setOverview("Movie overview");
        movie.setPosterPath("/poster.jpg");
        movie.setVoteAverage(8.0);
        return movie;
    }
}