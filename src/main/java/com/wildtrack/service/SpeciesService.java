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

    public void createSpecies(Species species) {
        validateSpecies(species);
        species.setActive(true);
        speciesDAO.insert(species);
    }

    public void updateSpecies(Species species) {
        if (species.getSpeciesId() <= 0) throw new IllegalArgumentException("Select a species record to edit.");
        validateSpecies(species);
        speciesDAO.update(species);
    }

    public void deactivateSpecies(int speciesId) {
        if (speciesId <= 0) throw new IllegalArgumentException("Select a species record to deactivate.");
        speciesDAO.deactivate(speciesId);
    }

    private void validateSpecies(Species species) {
        if (species == null) throw new IllegalArgumentException("Enter the species details.");
        if (species.getCommonName() == null || species.getCommonName().isBlank())
            throw new IllegalArgumentException("Common name is required.");
        if (species.getScientificName() == null || species.getScientificName().isBlank())
            throw new IllegalArgumentException("Scientific name is required.");
        species.setCommonName(species.getCommonName().trim());
        species.setScientificName(species.getScientificName().trim());
        for (Species existing : speciesDAO.findAll()) {
            boolean sameCommonName = existing.getCommonName() != null
                    && existing.getCommonName().equalsIgnoreCase(species.getCommonName());
            boolean sameScientificName = existing.getScientificName() != null
                    && existing.getScientificName().equalsIgnoreCase(species.getScientificName());
            if (existing.getSpeciesId() != species.getSpeciesId() && (sameCommonName || sameScientificName)) {
                throw new IllegalArgumentException("A species with that common or scientific name already exists.");
            }
        }
        species.setDescription(blankToNull(species.getDescription()));
        species.setFunFacts(blankToNull(species.getFunFacts()));
        species.setConservationStatus(blankToNull(species.getConservationStatus()));
        species.setConservationNotes(blankToNull(species.getConservationNotes()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
