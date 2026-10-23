package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.MovieTag;

import java.util.List;
public interface TagPersistence {
    List<MovieTag> getAllTags();
}
