package com.wildtrack.service;

import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for US-A04 / US-A11: duplicate-name checks must also count deactivated species.
 * Species 1 is active, species 2 has been deactivated.
 */
class SpeciesServiceDuplicateNameTest {

    private InMemorySpeciesDAO dao;
    private SpeciesService service;

    @BeforeEach
    void setUp() {
        dao = new InMemorySpeciesDAO();
        dao.stored.add(makeSpecies(1, "Humpback whale", "Megaptera novaeangliae", true));
        dao.stored.add(makeSpecies(2, "Blue whale", "Balaenoptera musculus", false));
        service = new SpeciesService(dao);
    }

    private Species makeSpecies(int id, String commonName, String scientificName, boolean active) {
        return new Species(id, commonName, scientificName, null, null, null, null, active);
    }

    @Test
    void createIsRejectedWhenCommonNameMatchesDeactivatedSpecies() {
        Species duplicate = makeSpecies(0, "BLUE WHALE", "Something different", true);

        assertThrows(IllegalArgumentException.class, () -> service.createSpecies(duplicate));
        assertTrue(dao.inserted.isEmpty());
    }

    @Test
    void createIsRejectedWhenScientificNameMatchesDeactivatedSpecies() {
        Species duplicate = makeSpecies(0, "Something different", "balaenoptera musculus", true);

        assertThrows(IllegalArgumentException.class, () -> service.createSpecies(duplicate));
        assertTrue(dao.inserted.isEmpty());
    }

    @Test
    void updateIsRejectedWhenRenamedToDeactivatedSpeciesName() {
        Species renamed = makeSpecies(1, "blue whale", "Megaptera novaeangliae", true);

        assertThrows(IllegalArgumentException.class, () -> service.updateSpecies(renamed));
        assertTrue(dao.updated.isEmpty());
    }

    // The next three already pass today. They guard against the fix breaking normal behaviour.

    @Test
    void createIsStillRejectedWhenNameMatchesActiveSpecies() {
        Species duplicate = makeSpecies(0, "humpback whale", "Something different", true);

        assertThrows(IllegalArgumentException.class, () -> service.createSpecies(duplicate));
        assertTrue(dao.inserted.isEmpty());
    }

    @Test
    void createIsAcceptedWhenNamesAreUnique() {
        service.createSpecies(makeSpecies(0, "Orca", "Orcinus orca", true));

        assertEquals(1, dao.inserted.size());
    }

    @Test
    void updateIsAcceptedWhenSpeciesKeepsItsOwnName() {
        service.updateSpecies(makeSpecies(1, "Humpback whale", "Megaptera novaeangliae", true));

        assertEquals(1, dao.updated.size());
    }

    // In-memory fake: findAll() hides deactivated species like the real DAO does
    private static class InMemorySpeciesDAO implements SpeciesDAO {
        final List<Species> stored = new ArrayList<>();
        final List<Species> inserted = new ArrayList<>();
        final List<Species> updated = new ArrayList<>();

        @Override
        public Optional<Species> findById(int id) {
            return stored.stream().filter(s -> s.getSpeciesId() == id && s.isActive()).findFirst();
        }

        @Override
        public List<Species> findAll() {
            return stored.stream().filter(Species::isActive).toList();
        }

        @Override
        public List<Species> findAllIncludingInactive() {
            return new ArrayList<>(stored);
        }

        @Override public void insert(Species species) { inserted.add(species); }
        @Override public void update(Species species) { updated.add(species); }
        @Override public void deactivate(int speciesId) { }
    }
}