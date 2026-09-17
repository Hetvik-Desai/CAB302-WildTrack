package com.wildtrack.service;

import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.Species;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesServiceTest {

    private final SpeciesService speciesService =
            new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance()));

    @Test
    void getSpeciesProfile_withValidId_returnsSpecies() {
        Optional<Species> result = speciesService.getSpeciesProfile(3); // Humpback Whale
        assertTrue(result.isPresent());
        assertEquals("Humpback Whale", result.get().getCommonName());
    }

    @Test
    void getSpeciesProfile_withUnknownId_returnsEmpty() {
        Optional<Species> result = speciesService.getSpeciesProfile(999);
        assertTrue(result.isEmpty());
    }

    @Test
    void getSpeciesProfile_withMissingConservationStatus_returnsNullStatus() {
        // Grey Wolf (species_id 4) has NULL conservation_status in seed data
        Optional<Species> result = speciesService.getSpeciesProfile(4);
        assertTrue(result.isPresent());
        assertNull(result.get().getConservationStatus());
    }

    @Test
    void getAllSpecies_returnsNonEmptyList() {
        List<Species> allSpecies = speciesService.getAllSpecies();
        assertFalse(allSpecies.isEmpty());
    }
}