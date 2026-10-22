package com.example.sceneit.persistence;

import android.util.ArrayMap;

import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TagPersistenceStub implements TagPersistence {
    public final List<MovieTag> tags;

    public TagPersistenceStub() {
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
    }

    @Override
    public List<MovieTag> getAllTags() {
        return tags;
    }

    //hardcoded until a database is made where we can search by movieId
    @Override
    public Map<Long, List<MovieTag>> getGenreFromMovie(List<Long> movieIds) {
        Map<Long, List<MovieTag>> movieGenres = new ArrayMap<>();
        for(long movieId: movieIds) {
            List<MovieTag> genres = new ArrayList<>();
            switch((int) movieId) {
                case 1:
                    genres.add(tags.get(0));
                    genres.add(tags.get(2));
                case 2:
                    genres.add(tags.get(0));
                    genres.add(tags.get(2));
                case 3:
                    genres.add(tags.get(6));
                    genres.add(tags.get(7));
                case 4:
                    genres.add(tags.get(3));
                    genres.add(tags.get(4));
            }
            movieGenres.put(movieId, genres);
        }
        return movieGenres;
    }
}
