package com.wildtrack.dao;

import com.wildtrack.model.Species;

import java.util.List;
import java.util.Optional;

public interface SpeciesDAO {

    Optional<Species> findById(int id);

    List<Species> findAll();

    void insert(Species species);

    void update(Species species);
}