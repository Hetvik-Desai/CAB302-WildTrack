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
 */
public class AdminReportedContentService {

    private static final String OPEN_STATUS = "OPEN";
    private static final String RESOLVED_STATUS = "RESOLVED";
    private static final String DISMISSED_OUTCOME = "DISMISSED";
    private static final String SIGHTING_REJECTED_OUTCOME = "SIGHTING_REJECTED";
    private static final Set<String> RESOLUTION_OUTCOMES = Set.of(DISMISSED_OUTCOME, SIGHTING_REJECTED_OUTCOME);

    private final ReportDAO reportDAO;
    private final SightingDAO sightingDAO;
    private final UserDAO userDAO;
    private final SpeciesDAO speciesDAO;

    public AdminReportedContentService(ReportDAO reportDAO, SightingDAO sightingDAO, UserDAO userDAO, SpeciesDAO speciesDAO) {
        this.reportDAO = reportDAO;
        this.sightingDAO = sightingDAO;
        this.userDAO = userDAO;
        this.speciesDAO = speciesDAO;
    }

    /**
     * Returns open reports with the submitted content details an Admin needs
     * before choosing an outcome.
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
     */
    public void resolveReport(User adminUser, int reportId, String outcome, String notes) {
        AdminGuard.requireActiveAdmin(adminUser);

        if (!RESOLUTION_OUTCOMES.contains(outcome)) {
            throw new IllegalArgumentException("Resolution outcome must be DISMISSED or SIGHTING_REJECTED.");
        }

        Report report = reportDAO.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report could not be found."));

        if (!OPEN_STATUS.equals(report.getStatus())) {
            throw new IllegalStateException("Report has already been resolved.");
        }

        if (SIGHTING_REJECTED_OUTCOME.equals(outcome)) {
            Sighting sighting = sightingDAO.findById(report.getSightingId())
                    .orElseThrow(() -> new IllegalArgumentException("Reported sighting could not be found."));
            sighting.setStatus("REJECTED");
            sightingDAO.update(sighting);
        }

        report.setStatus(RESOLVED_STATUS);
        report.setResolutionOutcome(outcome);
        report.setResolutionNotes(notes);
        report.setResolvedAt(LocalDateTime.now().toString());
        reportDAO.update(report);
    }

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

    private String reporterNameFor(Integer userId) {
        if (userId == null) {
            return "System/anonymous";
        }
        return usernameFor(userId);
    }

    private String usernameFor(int userId) {
        Optional<User> user = userDAO.findById(userId);
        return user.map(User::getUsername).orElse("Unknown user");
    }

    private String speciesNameFor(int speciesId) {
        Optional<Species> species = speciesDAO.findById(speciesId);
        return species.map(Species::getCommonName).orElse("Unknown species");
    }
}
