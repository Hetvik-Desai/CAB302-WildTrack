package com.wildtrack.dao;

import com.wildtrack.model.Sighting;

import java.util.List;
import java.util.Optional;

public interface SightingDAO {
    Optional<Sighting> findById(int id);
    List<Sighting> findAll();
    List<Sighting> findByUserId(int userId);
    void insert(Sighting sighting);
    void update(Sighting sighting);
    void delete(int sightingId);
}