package com.wildtrack.service;

import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for US-A04: only an active Admin can deactivate a species.
 * Uses a recording fake DAO so no database is needed.
 */
class SpeciesServiceDeactivationTest {

    private RecordingSpeciesDAO dao;
    private SpeciesService service;

    @BeforeEach
    void setUp() {
        dao = new RecordingSpeciesDAO();
        service = new SpeciesService(dao);
    }

    private User makeUser(User.Role role, boolean active) {
        User user = new User();
        user.setUserId(1);
        user.setUsername("tester");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    @Test
    void adminCanDeactivateSpecies() {
        service.deactivateSpecies(makeUser(User.Role.ADMIN, true), 5);

        assertEquals(List.of(5), dao.deactivatedIds);
    }

    @Test
    void explorerCannotDeactivateSpecies() {
        User explorer = makeUser(User.Role.EXPLORER, true);

        assertThrows(SecurityException.class, () -> service.deactivateSpecies(explorer, 5));
        assertTrue(dao.deactivatedIds.isEmpty());
    }

    @Test
    void researcherCannotDeactivateSpecies() {
        User researcher = makeUser(User.Role.RESEARCHER, true);

        assertThrows(SecurityException.class, () -> service.deactivateSpecies(researcher, 5));
        assertTrue(dao.deactivatedIds.isEmpty());
    }

    @Test
    void nullUserCannotDeactivateSpecies() {
        assertThrows(SecurityException.class, () -> service.deactivateSpecies(null, 5));
        assertTrue(dao.deactivatedIds.isEmpty());
    }

    @Test
    void disabledAdminAccountCannotDeactivateSpecies() {
        User disabledAdmin = makeUser(User.Role.ADMIN, false);

        assertThrows(SecurityException.class, () -> service.deactivateSpecies(disabledAdmin, 5));
        assertTrue(dao.deactivatedIds.isEmpty());
    }

    @Test
    void invalidSpeciesIdIsRejectedBeforeReachingTheDao() {
        User admin = makeUser(User.Role.ADMIN, true);

        assertThrows(IllegalArgumentException.class, () -> service.deactivateSpecies(admin, 0));
        assertThrows(IllegalArgumentException.class, () -> service.deactivateSpecies(admin, -3));
        assertTrue(dao.deactivatedIds.isEmpty());
    }

    // Simple fake that just remembers which ids were deactivated
    private static class RecordingSpeciesDAO implements SpeciesDAO {
        final List<Integer> deactivatedIds = new ArrayList<>();

        @Override public Optional<Species> findById(int id) { return Optional.empty(); }
        @Override public List<Species> findAll() { return new ArrayList<>(); }
        @Override public List<Species> findAllIncludingInactive() { return findAll(); }   // NEW
        @Override public void insert(Species species) { }
        @Override public void update(Species species) { }
        @Override public void deactivate(int speciesId) { deactivatedIds.add(speciesId); }
    }
}