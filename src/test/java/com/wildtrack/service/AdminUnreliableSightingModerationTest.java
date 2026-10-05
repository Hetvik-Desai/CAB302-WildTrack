package com.wildtrack.service;

import com.wildtrack.dao.SightingDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.Sighting;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * TDD red-phase tests for US-A10 - Flag or reject unreliable sightings.
 *
 * This user story focuses on the quality-control decision after an Admin decides a submitted sighting is
 * unreliable. These tests deliberately describe the next behaviour before the
 * production code exists, so they should fail during the red phase.
 *
 * Acceptance criteria covered:
 * - I can flag a sighting during moderation.
 * - I can reject a sighting where appropriate.
 * - The system records the sighting's resulting status.
 * - Rejected/flagged data is handled appropriately by migration analysis.
 * - The action does not affect unrelated sightings.
 */
class AdminUnreliableSightingModerationTest {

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
        speciesDAO.save(species(10, "Humpback whale"));
    }

    // ---------------------------------------------------------------------
    // US-A10 AC: Admin can flag a sighting during moderation
    // ---------------------------------------------------------------------

    @Test
    void flagSighting_activeAdmin_recordsFlaggedStatusForOnlySelectedSighting() {
        sightingDAO.save(sighting(101, "PENDING"));
        sightingDAO.save(sighting(102, "PENDING"));

        invokeRequiredMethod(service, "flagSighting",
                new Class<?>[]{User.class, int.class}, admin(), 101);

        assertEquals("FLAGGED", sightingDAO.findById(101).orElseThrow().getStatus(),
                "Flagging should persist the selected sighting's new moderation status.");
        assertEquals("PENDING", sightingDAO.findById(102).orElseThrow().getStatus(),
                "Flagging one unreliable sighting must not change a different sighting.");
    }

    // ---------------------------------------------------------------------
    // US-A10 AC: Admin can reject a sighting where appropriate
    // ---------------------------------------------------------------------

    @Test
    void rejectSighting_activeAdmin_recordsRejectedStatusForOnlySelectedSighting() {
        sightingDAO.save(sighting(101, "PENDING"));
        sightingDAO.save(sighting(102, "PENDING"));

        invokeRequiredMethod(service, "rejectSighting",
                new Class<?>[]{User.class, int.class}, admin(), 101);

        assertEquals("REJECTED", sightingDAO.findById(101).orElseThrow().getStatus(),
                "Rejecting should persist the selected sighting's final moderation status.");
        assertEquals("PENDING", sightingDAO.findById(102).orElseThrow().getStatus(),
                "Rejecting one unreliable sighting must not change unrelated sightings.");
    }

    // ---------------------------------------------------------------------
    // US-A10 AC: Flagged/rejected data is handled by migration analysis
    // ---------------------------------------------------------------------

    @Test
    void analyzeSightings_ignoresFlaggedAndRejectedSightingsSoUnreliableDataCannotCreateAlerts() {
        MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer();
        List<Sighting> sightings = List.of(
                sighting(201, -27.47, 153.03, "10-01-2024", "VERIFIED"),
                sighting(202, -27.48, 153.04, "11-01-2025", "VERIFIED"),
                sighting(203, 64.14, -21.94, "25-03-2025", "FLAGGED"),
                sighting(204, 51.50, -0.12, "01-04-2025", "REJECTED")
        );

        @SuppressWarnings("unchecked")
        List<MigrationAlert> alerts = (List<MigrationAlert>) invokeRequiredMethod(analyzer, "analyzeSightings",
                new Class<?>[]{int.class, String.class, List.class}, 10, "Humpback whale", sightings);

        assertTrue(alerts.isEmpty(),
                "Migration analysis should use verified sightings only, otherwise unreliable rows can create false alerts.");
    }

    private static Object invokeRequiredMethod(Object target, String methodName, Class<?>[] parameterTypes, Object... arguments) {
        try {
            Method method = target.getClass().getMethod(methodName, parameterTypes);
            return method.invoke(target, arguments);
        } catch (NoSuchMethodException e) {
            fail("US-A10 red phase: expected " + target.getClass().getSimpleName()
                    + "." + methodName + " to exist for the story-level behaviour.");
            return null;
        } catch (IllegalAccessException e) {
            fail("US-A10 red phase: " + methodName + " exists but is not accessible to the test.");
            return null;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            fail("US-A10 red phase: " + methodName + " failed unexpectedly: " + cause.getMessage());
            return null;
        }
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

    private static Sighting sighting(int id, String status) {
        return sighting(id, -27.47, 153.03, "10-01-2026", status);
    }

    private static Sighting sighting(int id, double latitude, double longitude, String sightedAt, String status) {
        return new Sighting(id, 1, 10, latitude, longitude, sightedAt, "Submitted sighting", status);
    }

    /** Small in-memory SightingDAO so the tests can check status persistence without SQLite. */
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
            return new ArrayList<>(sightings.values());
        }

        @Override
        public List<Sighting> findByUserId(int userId) {
            return sightings.values().stream()
                    .filter(sighting -> sighting.getUserId() == userId)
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

    /** In-memory UserDAO used only to satisfy the Admin review service constructor. */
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

    /** In-memory SpeciesDAO used only to satisfy the Admin review service constructor. */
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
