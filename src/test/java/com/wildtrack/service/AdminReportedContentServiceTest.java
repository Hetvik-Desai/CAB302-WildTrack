package com.wildtrack.service;

import com.wildtrack.dao.ReportDAO;
import com.wildtrack.dao.SightingDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.Report;
import com.wildtrack.model.ReportReviewItem;
import com.wildtrack.model.Sighting;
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
 * TDD red-phase tests for US-A09 - Moderate reported content.
 *
 * These tests intentionally describe the next slice of behaviour before the
 * production classes exist. They should fail now, giving a clear red phase for
 * Sprint 5 development.
 *
 * Acceptance criteria covered:
 * - Admins can view reported submissions.
 * - Each report identifies the relevant content.
 * - Admins can review the submitted information before taking action.
 * - Admins can resolve a report using an appropriate moderation outcome.
 * - A report's status is updated after resolution.
 * - A report cannot remain both unresolved and resolved.
 */
class AdminReportedContentServiceTest {

    private FakeReportDAO reportDAO;
    private FakeSightingDAO sightingDAO;
    private FakeUserDAO userDAO;
    private FakeSpeciesDAO speciesDAO;
    private AdminReportedContentService service;

    @BeforeEach
    void setUp() {
        reportDAO = new FakeReportDAO();
        sightingDAO = new FakeSightingDAO();
        userDAO = new FakeUserDAO();
        speciesDAO = new FakeSpeciesDAO();
        service = new AdminReportedContentService(reportDAO, sightingDAO, userDAO, speciesDAO);

        userDAO.save(user(1, "maya", User.Role.EXPLORER, true));
        userDAO.save(user(2, "liam", User.Role.EXPLORER, true));
        userDAO.save(user(3, "noor", User.Role.RESEARCHER, true));
        speciesDAO.save(species(10, "Humpback whale"));
        speciesDAO.save(species(11, "Arctic tern"));
    }

    // ---------------------------------------------------------------------
    // US-A09 AC: Admin can view reported submissions
    // ---------------------------------------------------------------------

    @Test
    void getOpenReports_activeAdmin_returnsOnlyUnresolvedReportsNewestFirst() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        sightingDAO.save(sighting(102, 2, 11, 64.14, -21.94, "2026-09-22", "Flying north", "FLAGGED"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));
        reportDAO.save(report(202, 102, null, "System duplicate warning", "OPEN", null, null, "2026-09-23", null));
        reportDAO.save(report(203, 101, 2, "Already handled", "RESOLVED", "DISMISSED", "Valid sighting", "2026-09-20", "2026-09-24"));

        List<ReportReviewItem> queue = service.getOpenReports(admin());

        assertEquals(2, queue.size());
        assertEquals(List.of(202, 201), queue.stream().map(ReportReviewItem::getReportId).toList(),
                "Admins should see unresolved reports first without mixing in reports that already have a decision.");
    }

    @Test
    void getOpenReports_nonAdminUser_isDenied() {
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        SecurityException exception = assertThrows(SecurityException.class,
                () -> service.getOpenReports(user(99, "researcher", User.Role.RESEARCHER, true)));

        assertFalse(exception.getMessage().isBlank());
        assertFalse(exception.getMessage().contains("Exception"),
                "Access-control failures should stay readable for the UI and not expose implementation details.");
    }

    // ---------------------------------------------------------------------
    // US-A09 AC: Report identifies the relevant content and review details
    // ---------------------------------------------------------------------

    @Test
    void getOpenReports_eachReportIdentifiesReportedSightingAndReporter() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        ReportReviewItem item = service.getOpenReports(admin()).get(0);

        assertEquals(201, item.getReportId());
        assertEquals(101, item.getSightingId());
        assertEquals("noor", item.getReportedByUsername());
        assertEquals("Coordinates look unreliable", item.getReason());
        assertEquals("Humpback whale", item.getSpeciesCommonName());
        assertEquals("maya", item.getSubmittedByUsername());
        assertEquals(-27.47, item.getLatitude());
        assertEquals(153.03, item.getLongitude());
        assertEquals("2026-09-20", item.getSightedAt());
        assertEquals("Near Brisbane River", item.getSightingDescription());
        assertEquals("PENDING", item.getSightingStatus());
        assertEquals("OPEN", item.getReportStatus());
    }

    @Test
    void getOpenReports_anonymousOrSystemReportStillIdentifiesTheReportedContent() {
        sightingDAO.save(sighting(102, 2, 11, 64.14, -21.94, "2026-09-22", "Flying north", "FLAGGED"));
        reportDAO.save(report(202, 102, null, "System duplicate warning", "OPEN", null, null, "2026-09-23", null));

        ReportReviewItem item = service.getOpenReports(admin()).get(0);

        assertEquals(202, item.getReportId());
        assertEquals(102, item.getSightingId());
        assertEquals("System/anonymous", item.getReportedByUsername(),
                "Nullable reporter IDs should still be understandable in the Admin review queue.");
        assertEquals("Arctic tern", item.getSpeciesCommonName());
        assertEquals("liam", item.getSubmittedByUsername());
    }

    // ---------------------------------------------------------------------
    // US-A09 AC: Admin can resolve with an appropriate moderation outcome
    // ---------------------------------------------------------------------

    @Test
    void resolveReport_dismissOutcomeMarksReportResolvedWithoutChangingSighting() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        service.resolveReport(admin(), 201, "DISMISSED", "The sighting details match known migration data.");

        Report resolved = reportDAO.findById(201).orElseThrow();
        assertEquals("RESOLVED", resolved.getStatus());
        assertEquals("DISMISSED", resolved.getResolutionOutcome());
        assertEquals("The sighting details match known migration data.", resolved.getResolutionNotes());
        assertFalse(resolved.getResolvedAt().isBlank(), "A resolved report should record when the decision was made.");
        assertEquals("PENDING", sightingDAO.findById(101).orElseThrow().getStatus(),
                "Dismissing a report should not punish the content being reported.");
    }

    @Test
    void resolveReport_rejectSightingOutcomeMarksReportResolvedAndRejectsContent() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        service.resolveReport(admin(), 201, "SIGHTING_REJECTED", "Coordinates are outside the species range.");

        assertEquals("RESOLVED", reportDAO.findById(201).orElseThrow().getStatus());
        assertEquals("SIGHTING_REJECTED", reportDAO.findById(201).orElseThrow().getResolutionOutcome());
        assertEquals("REJECTED", sightingDAO.findById(101).orElseThrow().getStatus(),
                "Resolving a report as unreliable should also update the reported content.");
    }

    @Test
    void resolveReport_invalidOutcomeLeavesReportOpenAndContentUnchanged() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        assertThrows(IllegalArgumentException.class,
                () -> service.resolveReport(admin(), 201, "DELETE_CONTENT", "Remove it completely."));

        Report report = reportDAO.findById(201).orElseThrow();
        assertEquals("OPEN", report.getStatus());
        assertEquals("PENDING", sightingDAO.findById(101).orElseThrow().getStatus());
    }

    // ---------------------------------------------------------------------
    // US-A09 AC: A report cannot remain both unresolved and resolved
    // ---------------------------------------------------------------------

    @Test
    void resolveReport_onceResolved_isRemovedFromOpenQueue() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "OPEN", null, null, "2026-09-21", null));

        service.resolveReport(admin(), 201, "DISMISSED", "The report was reviewed and no issue was found.");

        assertTrue(service.getOpenReports(admin()).isEmpty(),
                "Resolved reports should not still appear in the unresolved review queue.");
        assertEquals("RESOLVED", reportDAO.findById(201).orElseThrow().getStatus());
    }

    @Test
    void resolveReport_alreadyResolvedReportCannotBeResolvedAgain() {
        sightingDAO.save(sighting(101, 1, 10, -27.47, 153.03, "2026-09-20", "Near Brisbane River", "PENDING"));
        reportDAO.save(report(201, 101, 3, "Coordinates look unreliable", "RESOLVED",
                "DISMISSED", "Handled earlier", "2026-09-21", "2026-09-24"));

        assertThrows(IllegalStateException.class,
                () -> service.resolveReport(admin(), 201, "SIGHTING_REJECTED", "Trying to change an old decision."));

        Report report = reportDAO.findById(201).orElseThrow();
        assertEquals("RESOLVED", report.getStatus());
        assertEquals("DISMISSED", report.getResolutionOutcome(),
                "The original resolution should remain the single source of truth.");
        assertEquals("PENDING", sightingDAO.findById(101).orElseThrow().getStatus());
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

    private static Report report(int id, int sightingId, Integer reportedByUserId, String reason, String status,
                                 String resolutionOutcome, String resolutionNotes, String createdAt,
                                 String resolvedAt) {
        return new Report(id, sightingId, reportedByUserId, reason, status,
                resolutionOutcome, resolutionNotes, createdAt, resolvedAt);
    }

    /**
     * Small in-memory ReportDAO test double. It gives the intended service a
     * simple persistence boundary while keeping the red-phase tests independent
     * from SQLite setup and seed data.
     */
    private static class FakeReportDAO implements ReportDAO {
        private final Map<Integer, Report> reports = new HashMap<>();

        void save(Report report) {
            reports.put(report.getReportId(), report);
        }

        @Override
        public Optional<Report> findById(int reportId) {
            return Optional.ofNullable(reports.get(reportId));
        }

        @Override
        public List<Report> findAll() {
            return reports.values().stream()
                    .sorted(Comparator.comparing(Report::getCreatedAt).reversed())
                    .toList();
        }

        @Override
        public void insert(Report report) {
            save(report);
        }

        @Override
        public void update(Report report) {
            save(report);
        }
    }

    /** In-memory SightingDAO test double used to inspect reported content updates. */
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

    /** In-memory UserDAO test double used for submitted-by and reported-by names. */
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

    /** In-memory SpeciesDAO test double used to attach species names to reports. */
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
