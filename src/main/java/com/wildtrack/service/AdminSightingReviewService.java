package com.wildtrack.service;

import com.wildtrack.dao.SightingDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.Sighting;
import com.wildtrack.model.SightingReviewItem;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service for the Admin sighting review queue (US-A08).
 *
 * The controller should use this class instead of reading DAO rows directly so
 * access control, queue filtering and moderation status validation stay in one
 * testable place.
 */
public class AdminSightingReviewService {

    private static final String PENDING_STATUS = "PENDING";
    private static final Set<String> MODERATION_STATUSES = Set.of("VERIFIED", "FLAGGED", "REJECTED");

    private final SightingDAO sightingDAO;
    private final UserDAO userDAO;
    private final SpeciesDAO speciesDAO;

    public AdminSightingReviewService(SightingDAO sightingDAO, UserDAO userDAO, SpeciesDAO speciesDAO) {
        this.sightingDAO = sightingDAO;
        this.userDAO = userDAO;
        this.speciesDAO = speciesDAO;
    }

    /**
     * Returns pending submitted sightings with the user and species details an
     * Admin needs to review them. Already moderated sightings are not part of
     * this queue.
     */
    public List<SightingReviewItem> getReviewQueue(User adminUser) {
        AdminGuard.requireActiveAdmin(adminUser);

        return sightingDAO.findAll().stream()
                .filter(sighting -> PENDING_STATUS.equals(sighting.getStatus()))
                .sorted(Comparator.comparing(Sighting::getSightedAt).reversed())
                .map(this::toReviewItem)
                .toList();
    }

    /**
     * Assigns a final moderation status to one submitted sighting.
     *
     * Valid statuses match the existing sightings.status database constraint and
     * exclude PENDING, because this method is used when a review decision has
     * actually been made.
     */
    public void assignModerationStatus(User adminUser, int sightingId, String newStatus) {
        AdminGuard.requireActiveAdmin(adminUser);

        if (!MODERATION_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Moderation status must be VERIFIED, FLAGGED or REJECTED.");
        }

        Sighting sighting = sightingDAO.findById(sightingId)
                .orElseThrow(() -> new IllegalArgumentException("Sighting could not be found."));
        sighting.setStatus(newStatus);
        sightingDAO.update(sighting);
    }

    /**
     * Marks one unreliable sighting as flagged while keeping the row available
     * for later review. This story-level method keeps the controller readable
     * and makes US-A10's "flag" action explicit in tests and UI code.
     */
    public void flagSighting(User adminUser, int sightingId) {
        assignModerationStatus(adminUser, sightingId, "FLAGGED");
    }

    /**
     * Marks one unreliable sighting as rejected. Rejected sightings stay stored
     * for audit/history purposes, but analysis code can exclude them by status.
     */
    public void rejectSighting(User adminUser, int sightingId) {
        assignModerationStatus(adminUser, sightingId, "REJECTED");
    }

    private SightingReviewItem toReviewItem(Sighting sighting) {
        return new SightingReviewItem(
                sighting.getSightingId(),
                usernameFor(sighting.getUserId()),
                speciesNameFor(sighting.getSpeciesId()),
                sighting.getLatitude(),
                sighting.getLongitude(),
                sighting.getSightedAt(),
                sighting.getDescription(),
                sighting.getStatus()
        );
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
