package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Director;

import java.util.List;
import java.util.Map;

public interface DirectorPersistence {
    List<Director> getAllDirectors();
    Map<Long, List<Director>> getDirectorsFromMovie(List<Long> movieId);
}
