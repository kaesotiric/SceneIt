package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import java.util.ArrayList;
import java.util.List;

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
}
