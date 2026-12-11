package com.example.sceneit.persistence.stubs;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import java.util.ArrayList;
import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.people.credits.MovieCrew;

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
    // ==================== Discovery Queue ====================

    // Returns movies matching fav genres
    @Override
    public List<Movie> fetchMoviesByGenreIds(List<Long> genreIds, int page){

        List<Movie> movies = new ArrayList<>();

        if (page == 1){
            if (genreIds.contains(878L)){
                movies.add(createMovie(603, "The Matrix", List.of(28, 878)));
                movies.add(createMovie(157336, "Interstellar", List.of(878, 12)));
                movies.add(createMovie(27205, "Inception", List.of(28, 878)));
            }

            if (genreIds.contains(10749L)){
                movies.add(createMovie(597, "Titanic", List.of(10749, 18)));
            }

            if (genreIds.contains(27L)){
                movies.add(createMovie(439079, "The Nun", List.of(27)));
            }
        }

        return movies;
    }

    // Returns movies matching fav actors
    @Override
    public List<Movie> fetchMoviesByActorIds(List<Long> actorIds, int page){

        List<Movie> movies = new ArrayList<>();

        // Leonardo DiCaprio
        if (page == 1 && actorIds.contains(6193L)){
            movies.add(createMovie(27205, "Inception", List.of(28, 878)));
            movies.add(createMovie(597, "Titanic", List.of(10749, 18)));
        }

        return movies;
    }

    // Returns movies matching fav directors
    @Override
    public List<MovieCrew> fetchMoviesByDirectorId(long directorId){

        List<MovieCrew> movies = new ArrayList<>();

        // Christopher Nolan
        if (directorId == 525L){
            movies.add(createDirectorMovie(27205, "Inception", List.of(28, 878)));
            movies.add(createDirectorMovie(157336, "Interstellar", List.of(878, 12)));
            movies.add(createDirectorMovie(577922, "Tenet", List.of(28, 878)));
        }

        return movies;
    }

    // Returns related movies based on fav or reviewed movies
    @Override
    public List<Movie> fetchRecommendedMovies(long movieId, int page){

        List<Movie> movies = new ArrayList<>();

        if (page == 1){
            if (movieId == 27205L){
                movies.add(createMovie(157336, "Interstellar", List.of(878, 12)));
                movies.add(createMovie(577922, "Tenet", List.of(28, 878)));
            } else if (movieId == 157336L){
                movies.add(createMovie(27205, "Inception", List.of(28, 878)));
            }
        }

        return movies;
    }

    // Returns popular movies for fallback
    @Override
    public List<Movie> fetchPopularMovies(int page){

        List<Movie> movies = new ArrayList<>();

        if (page == 1){
            movies.add(createMovie(27205, "Inception", List.of(28, 878)));
            movies.add(createMovie(439079, "The Nun", List.of(27)));
            movies.add(createMovie(597, "Titanic", List.of(10749, 18)));
            movies.add(createMovie(603, "The Matrix", List.of(28, 878)));
        }

        return movies;
    }

    // ==================== Helper Methods ====================

    // Creates fake tmdb movie data w genre ids
    private Movie createMovie(int id, String title, List<Integer> genreIds){

        Movie movie = new Movie();

        movie.setId(id);
        movie.setTitle(title);
        movie.setOverview("Movie overview");
        movie.setPosterPath("/poster.jpg");
        movie.setVoteAverage(8.0);
        movie.setGenreIds(genreIds);

        return movie;
    }

    // Creates fake tmdb director movie data
    private MovieCrew createDirectorMovie(int id, String title, List<Integer> genreIds){

        MovieCrew movie = new MovieCrew();

        movie.setId(id);
        movie.setTitle(title);
        movie.setOverview("Movie overview");
        movie.setPosterPath("/poster.jpg");
        movie.setVoteAverage(8.0);
        movie.setGenreIds(genreIds);
        movie.setJob("Director");

        return movie;
    }
}
