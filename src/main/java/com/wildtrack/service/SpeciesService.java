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

    // Only an active Admin may deactivate a species (US-A04). The check lives in
    // the service so it can be unit tested, not just in the controller.
    public void deactivateSpecies(User actingUser, int speciesId) {
        AdminGuard.requireActiveAdmin(actingUser);
        if (speciesId <= 0) throw new IllegalArgumentException("Select a species record to deactivate.");
        speciesDAO.deactivate(speciesId);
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

        // Case-insensitive check against every other species, including deactivated
        // ones, for a matching common or scientific name. existing.getSpeciesId() !=
        // species.getSpeciesId() excludes the record being edited from
        // matching itself.
        for (Species existing : speciesDAO.findAllIncludingInactive()) {   // CHANGED: was findAll()
            boolean sameCommonName = existing.getCommonName() != null
                    && existing.getCommonName().equalsIgnoreCase(species.getCommonName());
            boolean sameScientificName = existing.getScientificName() != null
                    && existing.getScientificName().equalsIgnoreCase(species.getScientificName());
            if (existing.getSpeciesId() != species.getSpeciesId() && (sameCommonName || sameScientificName)) {
                throw new IllegalArgumentException(   // CHANGED: message
                        "A species with that common or scientific name already exists (it may be deactivated).");
            }
        }
        species.setDescription(blankToNull(species.getDescription()));
        species.setFunFacts(blankToNull(species.getFunFacts()));
        species.setConservationStatus(blankToNull(species.getConservationStatus()));
        species.setConservationNotes(blankToNull(species.getConservationNotes()));
    }

    public static final int GALLERY_SIZE = 3;

    private static final String IMAGE_BASE = "/com/wildtrack/images/species/";

    public String getMainPhotoPath(Species species) {
        String slug = toSlug(species.getCommonName());
        return IMAGE_BASE + slug + "/" + slug + ".jpg";
    }

    public String getGalleryPhotoPath(Species species, int number) {
        if (number < 1 || number > GALLERY_SIZE) {
            throw new IllegalArgumentException("Gallery photo number must be 1 to " + GALLERY_SIZE);
        }
        String slug = toSlug(species.getCommonName());
        return IMAGE_BASE + slug + "/" + slug + "-gallery-" + number + ".jpg";
    }

    public boolean photoExists(String resourcePath) {
        return getClass().getResource(resourcePath) != null;
    }

    private String toSlug(String name) {
        return name.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-");
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
