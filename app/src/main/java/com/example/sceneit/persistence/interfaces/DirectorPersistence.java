package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Director;

import java.util.List;

public interface DirectorPersistence {
    List<Director> getAllDirectors();
}
