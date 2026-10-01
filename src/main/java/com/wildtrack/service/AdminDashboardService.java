package com.wildtrack.service;

import com.wildtrack.model.User;

import java.util.List;

/**
 * Decides who may open the Admin dashboard and which sections it shows (US-A01).
 *
 * RED-PHASE: this only exists so the test class compiles. Every method
 * deliberately returns a "do nothing" answer so the tests fail on their
 * assertions. The real logic is added one test at a time (green phase).
 *
 * @author M5 (Hetvik)
 */
public class AdminDashboardService {

    /** Why a dashboard request was granted or refused. */
    public enum AccessOutcome {
        GRANTED,
        NOT_LOGGED_IN,
        INACTIVE,
        NOT_ADMIN
    }

    /** Result of an access check, in the same style as LoginController.AuthResult. */
    public static class AccessResult {
        public final AccessOutcome outcome;
        public final String message;

        public AccessResult(AccessOutcome outcome, String message) {
            this.outcome = outcome;
            this.message = message;
        }
    }

    /** The areas an Admin can navigate to from the dashboard. */
    public enum AdminSection {
        USER_MANAGEMENT("Manage users and roles"),
        SPECIES_MANAGEMENT("Manage species and migration data"),
        CONTENT_MANAGEMENT("Review sightings and reports");

        private final String label;

        AdminSection(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** Full access check with an outcome and a user-facing message. */
    public AccessResult checkAccess(User user) {
        return new AccessResult(AccessOutcome.NOT_ADMIN, "");
    }

    /** Convenience wrapper: true only if checkAccess would grant access. */
    public boolean canAccess(User user) {
        return false;
    }

    /** Sections the given user may see on the dashboard (empty if access is denied). */
    public List<AdminSection> getNavigationSections(User user) {
        return List.of();
    }
}