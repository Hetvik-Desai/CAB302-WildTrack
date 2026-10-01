package com.wildtrack.service;

import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Validates and persists species records managed by an Admin (US-A02, US-A03, US-A04/US-A05).
 * createSpecies() and updateSpecies() share validateSpecies(),
 * which also runs the duplicate-name check against existing records.
 */
public class SpeciesService {

    private final SpeciesDAO speciesDAO;

    public SpeciesService(SpeciesDAO speciesDAO) {
        this.speciesDAO = speciesDAO;
    }

    // Used by the Explorer-facing species profile screen (US-E04/US-E05).
    public Optional<Species> getSpeciesProfile(int speciesId) {
        return speciesDAO.findById(speciesId);
    }

    public List<Species> getAllSpecies() {
        return speciesDAO.findAll();
    }

    // New species are always created active - so setActive(true) happens unconditionally here
    public void createSpecies(Species species) {
        validateSpecies(species);
        species.setActive(true);
        speciesDAO.insert(species);
    }

    // Unlike createSpecies(), this requires an existing speciesId - editing a record
    // that hasn't been saved yet.
    public void updateSpecies(Species species) {
        if (species.getSpeciesId() <= 0) throw new IllegalArgumentException("Select a species record to edit.");
        validateSpecies(species);
        speciesDAO.update(species);
    }

    // Soft-delete: the DAO flips is_active rather than removing
    // the row, so linked migration/sighting records stay valid.
    public void deactivateSpecies(int speciesId) {
        if (speciesId <= 0) throw new IllegalArgumentException("Select a species record to deactivate.");
        speciesDAO.deactivate(speciesId);
    }

    // Only an active Admin may deactivate a species (US-A04). The check lives in
// the service so it can be unit tested, not just in the controller.
    public void deactivateSpecies(User actingUser, int speciesId) {
        requireActiveAdmin(actingUser);
        if (speciesId <= 0) throw new IllegalArgumentException("Select a species record to deactivate.");
        speciesDAO.deactivate(speciesId);
    }

    private void requireActiveAdmin(User user) {
        if (user == null || user.getRole() != User.Role.ADMIN || !user.isActive()) {
            throw new SecurityException("Only active administrators can manage species.");
        }
    }

    // Runs required-field checks, then a case-insensitive duplicate check
    // against every other existing species, then normalises free-text
    // fields (trim required names, blank-to-null optional fields)
    // once validation passes
    private void validateSpecies(Species species) {
        if (species == null) throw new IllegalArgumentException("Enter the species details.");
        if (species.getCommonName() == null || species.getCommonName().isBlank())
            throw new IllegalArgumentException("Common name is required.");
        if (species.getScientificName() == null || species.getScientificName().isBlank())
            throw new IllegalArgumentException("Scientific name is required.");
        species.setCommonName(species.getCommonName().trim());
        species.setScientificName(species.getScientificName().trim());

        // Case-insensitive check against every other species for a
        // matching common or scientific name. existing.getSpeciesId() !=
        // species.getSpeciesId() excludes the record being edited from
        // matching itself.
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
