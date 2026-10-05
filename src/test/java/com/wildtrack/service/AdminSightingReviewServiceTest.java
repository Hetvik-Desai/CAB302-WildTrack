package com.wildtrack.service;

import com.wildtrack.dao.SightingDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.Sighting;
import com.wildtrack.model.SightingReviewItem;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TDD red-phase tests for US-A08 - Review submitted sightings.
 *
 * These tests intentionally describe behaviour that has not been implemented yet.
 *
 * Acceptance criteria covered:
 * - Admins can access submitted sightings.
 * - Each sighting contains enough review information.
 * - Different submissions can be distinguished from each other.
 * - The submitting user can be identified where appropriate.
 * - A submitted sighting can be assigned a moderation status.
 */
class AdminSightingReviewServiceTest {

    private FakeSightingDAO sightingDAO;
    private FakeUserDAO userDAO;
    private FakeSpeciesDAO speciesDAO;
    private AdminSightingReviewService service;

    @BeforeEach
    void setUp() {
        sightingDAO = new FakeSightingDAO();
        userDAO = new FakeUserDAO();
        speciesDAO = new FakeSpeciesDAO();
        service = new AdminSightingReviewService(sightingDAO, userDAO, speciesDAO);

        userDAO.save(user(1, "maya", User.Role.EXPLORER, true));
        userDAO.save(user(2, "liam", User.Role.EXPLORER, true));
        speciesDAO.save(species(10, "Humpback whale"));
        speciesDAO.save(species(11, "Arctic tern"));
    }

    // ---------------------------------------------------------------------
    // US-A08 AC: Admin can access submitted sightings
    // ---------------------------------------------------------------------

    @Test
    void getReviewQueue_activeAdmin_returnsOnlySubmittedSightingsWaitingForReview() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        sightingDAO.save(sighting(102, 2, 11, 64.14, -21.94, "2026-09-22", "Flying north", "PENDING"));
        sightingDAO.save(sighting(103, 1, 10, -28.00, 153.40, "2026-09-23", "Already reviewed", "VERIFIED"));

        List<SightingReviewItem> queue = service.getReviewQueue(admin());

        assertEquals(2, queue.size());
        assertEquals(List.of(102, 101), queue.stream().map(SightingReviewItem::getSightingId).toList(),
                "Newest pending submissions should be reviewed first, without mixing in already moderated rows.");
    }

    @Test
    void getReviewQueue_nonAdminUser_isDenied() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));

        SecurityException exception = assertThrows(SecurityException.class,
                () -> service.getReviewQueue(user(99, "researcher", User.Role.RESEARCHER, true)));

        assertFalse(exception.getMessage().isBlank());
        assertFalse(exception.getMessage().contains("Exception"),
                "User-facing access messages should not expose technical wording.");
    }

    // ---------------------------------------------------------------------
    // US-A08 AC: Sightings provide enough information for review
    // ---------------------------------------------------------------------

    @Test
    void getReviewQueue_eachItemContainsReviewDetailsAndSubmittingUser() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));

        SightingReviewItem item = service.getReviewQueue(admin()).get(0);

        assertEquals(101, item.getSightingId());
        assertEquals("maya", item.getSubmittedByUsername());
        assertEquals("Humpback whale", item.getSpeciesCommonName());
        assertEquals(-27.47, item.getLatitude());
        assertEquals(153.03, item.getLongitude());
        assertEquals("2026-09-20", item.getSightedAt());
        assertEquals("Near Brisbane River", item.getDescription());
        assertEquals("PENDING", item.getStatus());
    }

    @Test
    void getReviewQueue_multipleItemsKeepSeparateSubmissionIdentities() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        sightingDAO.save(sighting(102, 2, 11, 64.14, -21.94, "2026-09-22", "Flying north", "PENDING"));

        List<SightingReviewItem> queue = service.getReviewQueue(admin());

        assertEquals(102, queue.get(0).getSightingId());
        assertEquals("liam", queue.get(0).getSubmittedByUsername());
        assertEquals("Arctic tern", queue.get(0).getSpeciesCommonName());

        assertEquals(101, queue.get(1).getSightingId());
        assertEquals("maya", queue.get(1).getSubmittedByUsername());
        assertEquals("Humpback whale", queue.get(1).getSpeciesCommonName());
    }

    // ---------------------------------------------------------------------
    // US-A08 AC: Sightings can receive an appropriate moderation status
    // ---------------------------------------------------------------------

    @Test
    void assignModerationStatus_activeAdmin_updatesOnlyTheSelectedSighting() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        sightingDAO.save(sighting(102, 2, 11, 64.14, -21.94, "2026-09-22", "Flying north", "PENDING"));

        service.assignModerationStatus(admin(), 101, "VERIFIED");

        assertEquals("VERIFIED", sightingDAO.findById(101).orElseThrow().getStatus());
        assertEquals("PENDING", sightingDAO.findById(102).orElseThrow().getStatus(),
                "Moderating one submission must not accidentally change another one.");
    }

    @Test
    void assignModerationStatus_rejectsStatusOutsideTheModerationWorkflow() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));

        assertThrows(IllegalArgumentException.class,
                () -> service.assignModerationStatus(admin(), 101, "ARCHIVED"));

        assertEquals("PENDING", sightingDAO.findById(101).orElseThrow().getStatus(),
                "Invalid status values should leave the submitted sighting unchanged.");
    }

    private static User admin() {
        return user(50, "admin", User.Role.ADMIN, true);
    }

    private static User user(int id, String username, User.Role role, boolean active) {
        return new User(id, username, username + "@wildtrack.test", "not-a-real-hash", role, active, "now", "now");
    }

    private static Species species(int id, String commonName) {
        return new Species(id, commonName, null, null, null, null, null, true);
    }

    private static Sighting sighting(int id, int userId, int speciesId, double latitude, double longitude,
                                    String sightedAt, String description, String status) {
        return new Sighting(id, userId, speciesId, latitude, longitude, sightedAt, description, status);
    }

    /**
     * Small in-memory SightingDAO test double. It behaves like the real DAO where
     * this test needs persistence, but avoids touching the real SQLite database.
     */
    private static class FakeSightingDAO implements SightingDAO {
        private final Map<Integer, Sighting> sightings = new HashMap<>();

        void save(Sighting sighting) {
            sightings.put(sighting.getSightingId(), sighting);
        }

        @Override
        public Optional<Sighting> findById(int id) {
            return Optional.ofNullable(sightings.get(id));
        }

        @Override
        public List<Sighting> findAll() {
            return sightings.values().stream()
                    .sorted(Comparator.comparing(Sighting::getSightedAt).reversed())
                    .toList();
        }

        @Override
        public List<Sighting> findByUserId(int userId) {
            return sightings.values().stream()
                    .filter(sighting -> sighting.getUserId() == userId)
                    .sorted(Comparator.comparing(Sighting::getSightedAt).reversed())
                    .toList();
        }

        @Override
        public void insert(Sighting sighting) {
            save(sighting);
        }

        @Override
        public void update(Sighting sighting) {
            save(sighting);
        }

        @Override
        public void delete(int sightingId) {
            sightings.remove(sightingId);
        }
    }

    /** In-memory UserDAO test double used to attach usernames to review rows. */
    private static class FakeUserDAO implements UserDAO {
        private final Map<Integer, User> users = new HashMap<>();

        void save(User user) {
            users.put(user.getUserId(), user);
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return users.values().stream().filter(user -> user.getUsername().equals(username)).findFirst();
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return users.values().stream().filter(user -> user.getEmail().equals(email)).findFirst();
        }

        @Override
        public Optional<User> findById(int userId) {
            return Optional.ofNullable(users.get(userId));
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(users.values());
        }

        @Override
        public User insert(User user) {
            save(user);
            return user;
        }

        @Override
        public boolean updateRole(int userId, User.Role newRole) {
            User user = users.get(userId);
            if (user == null) {
                return false;
            }
            user.setRole(newRole);
            return true;
        }

        @Override
        public void setActive(int userId, boolean active) {
            users.get(userId).setActive(active);
        }
    }

    /** In-memory SpeciesDAO test double used to attach species names to review rows. */
    private static class FakeSpeciesDAO implements SpeciesDAO {
        private final Map<Integer, Species> species = new HashMap<>();

        void save(Species speciesRecord) {
            species.put(speciesRecord.getSpeciesId(), speciesRecord);
        }

        @Override
        public Optional<Species> findById(int id) {
            return Optional.ofNullable(species.get(id));
        }

        @Override
        public List<Species> findAll() {
            return species.values().stream().filter(Species::isActive).toList();
        }

        @Override
        public List<Species> findAllIncludingInactive() {
            return new ArrayList<>(species.values());
        }

        @Override
        public void insert(Species speciesRecord) {
            save(speciesRecord);
        }

        @Override
        public void update(Species speciesRecord) {
            save(speciesRecord);
        }

        @Override
        public void deactivate(int speciesId) {
            species.get(speciesId).setActive(false);
        }
    }
}
