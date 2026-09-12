package com.wildtrack.service;

import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.Species;

import java.util.List;
import java.util.Optional;

public class SpeciesService {

    private final SpeciesDAO speciesDAO;

    public SpeciesService(SpeciesDAO speciesDAO) {
        this.speciesDAO = speciesDAO;
    }

    public Optional<Species> getSpeciesProfile(int speciesId) {
        return speciesDAO.findById(speciesId);
    }

    public List<Species> getAllSpecies() {
        return speciesDAO.findAll();
    }
}