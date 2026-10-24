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

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service for the Admin reported-content review queue (US-A09).
 *
 * It keeps report filtering, access control, review details and resolution
 * rules in one place so reports cannot accidentally remain both open and
 * resolved.
 *
 * Layering: the controller calls this service, and this service calls the DAOs.
 * The DAOs are passed in through the constructor (dependency injection), so
 * unit tests can supply fake DAOs and run without a real SQLite database.
 */
public class AdminReportedContentService {

    // Report statuses and resolution outcomes are defined once here so a typo
    // cannot create a status value the rest of the code does not recognise.
    private static final String OPEN_STATUS = "OPEN";
    private static final String RESOLVED_STATUS = "RESOLVED";
    private static final String DISMISSED_OUTCOME = "DISMISSED";
    private static final String SIGHTING_REJECTED_OUTCOME = "SIGHTING_REJECTED";

    /** The only outcomes an Admin may choose, used to reject any other input. */
    private static final Set<String> RESOLUTION_OUTCOMES = Set.of(DISMISSED_OUTCOME, SIGHTING_REJECTED_OUTCOME);

    private final ReportDAO reportDAO;
    private final SightingDAO sightingDAO;
    private final UserDAO userDAO;
    private final SpeciesDAO speciesDAO;

    /**
     * @param reportDAO   access to the reports table
     * @param sightingDAO access to sightings (to read details and reject them)
     * @param userDAO     used to turn user ids into usernames for display
     * @param speciesDAO  used to turn a species id into a common name for display
     */
    public AdminReportedContentService(ReportDAO reportDAO, SightingDAO sightingDAO, UserDAO userDAO, SpeciesDAO speciesDAO) {
        this.reportDAO = reportDAO;
        this.sightingDAO = sightingDAO;
        this.userDAO = userDAO;
        this.speciesDAO = speciesDAO;
    }

    /**
     * Returns open reports with the submitted content details an Admin needs
     * before choosing an outcome.
     *
     * The access check comes first so non-Admins never reach the data (US-S02).
     * Only OPEN reports are returned, so resolved reports leave the queue.
     * Results are sorted newest first. This is done again here rather than
     * relying on the DAO's ORDER BY, so the queue order does not depend on how
     * the DAO is implemented.
     *
     * @param adminUser the user making the request; must be an active Admin
     * @return open reports as review items, newest first
     */
    public List<ReportReviewItem> getOpenReports(User adminUser) {
        AdminGuard.requireActiveAdmin(adminUser);

        return reportDAO.findAll().stream()
                .filter(report -> OPEN_STATUS.equals(report.getStatus()))
                .sorted(Comparator.comparing(Report::getCreatedAt).reversed())
                .map(this::toReviewItem)
                .toList();
    }

    /**
     * Resolves one report with a controlled moderation outcome.
     *
     * DISMISSED closes only the report. SIGHTING_REJECTED closes the report and
     * marks the reported sighting as rejected because the content itself was
     * found inappropriate or unreliable.
     *
     * Validation runs before any data is changed, in this order: Admin check,
     * outcome check, report exists, report still open. This avoids ending up
     * with a half-applied change.
     *
     * @param adminUser the user resolving the report; must be an active Admin
     * @param reportId  id of the report to resolve
     * @param outcome   DISMISSED or SIGHTING_REJECTED
     * @param notes     optional Admin notes explaining the decision
     * @throws IllegalArgumentException if the outcome is invalid or the report or sighting is missing
     * @throws IllegalStateException    if the report has already been resolved
     */
    public void resolveReport(User adminUser, int reportId, String outcome, String notes) {
        AdminGuard.requireActiveAdmin(adminUser);

        if (!RESOLUTION_OUTCOMES.contains(outcome)) {
            throw new IllegalArgumentException("Resolution outcome must be DISMISSED or SIGHTING_REJECTED.");
        }

        Report report = reportDAO.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report could not be found."));

        // Blocks resolving the same report twice (US-A09 AC-06).
        if (!OPEN_STATUS.equals(report.getStatus())) {
            throw new IllegalStateException("Report has already been resolved.");
        }

        // Reject the sighting first. If the sighting cannot be found, the
        // exception stops the method before the report is marked RESOLVED, so
        // the report stays open and can be investigated.
        if (SIGHTING_REJECTED_OUTCOME.equals(outcome)) {
            Sighting sighting = sightingDAO.findById(report.getSightingId())
                    .orElseThrow(() -> new IllegalArgumentException("Reported sighting could not be found."));
            sighting.setStatus("REJECTED");
            sightingDAO.update(sighting);
        }

        // Status, outcome, notes and timestamp are all set together so a
        // resolved report always has a recorded decision and resolution time.
        report.setStatus(RESOLVED_STATUS);
        report.setResolutionOutcome(outcome);
        report.setResolutionNotes(notes);
        report.setResolvedAt(LocalDateTime.now().toString());
        reportDAO.update(report);
    }

    /**
     * Builds the read-only review item for one report by combining the report,
     * its sighting, and the display names for the people and species involved.
     *
     * @throws IllegalArgumentException if the sighting no longer exists
     */
    private ReportReviewItem toReviewItem(Report report) {
        Sighting sighting = sightingDAO.findById(report.getSightingId())
                .orElseThrow(() -> new IllegalArgumentException("Reported sighting could not be found."));

        return new ReportReviewItem(
                report.getReportId(),
                report.getSightingId(),
                reporterNameFor(report.getReportedByUserId()),
                report.getReason(),
                speciesNameFor(sighting.getSpeciesId()),
                usernameFor(sighting.getUserId()),
                sighting.getLatitude(),
                sighting.getLongitude(),
                sighting.getSightedAt(),
                sighting.getDescription(),
                sighting.getStatus(),
                report.getStatus()
        );
    }

    /**
     * Returns the reporter's display name. A null id means the report did not
     * come from a registered user, so a clear placeholder is shown instead of
     * leaving the field blank.
     */
    private String reporterNameFor(Integer userId) {
        if (userId == null) {
            return "System/anonymous";
        }
        return usernameFor(userId);
    }

    /**
     * Looks up a username by id. Falls back to "Unknown user" (for example if
     * the account was deleted) so the queue still loads instead of failing.
     */
    private String usernameFor(int userId) {
        Optional<User> user = userDAO.findById(userId);
        return user.map(User::getUsername).orElse("Unknown user");
    }

    /**
     * Looks up a species common name by id, with a placeholder if the species
     * record is missing, consistent with the missing-data approach in US-S04.
     */
    private String speciesNameFor(int speciesId) {
        Optional<Species> species = speciesDAO.findById(speciesId);
        return species.map(Species::getCommonName).orElse("Unknown species");
    }
}