package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.MovieTag;

import java.util.List;
import java.util.Map;

public interface TagPersistence {
    List<MovieTag> getAllTags();
    Map<Long, List<MovieTag>> getGenreFromMovie(List<Long> movieIds);
}
