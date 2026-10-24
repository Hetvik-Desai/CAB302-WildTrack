package com.wildtrack.service;

import com.wildtrack.model.User;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Decides who may open the Admin dashboard and which sections it shows (US-A01).
 *
 * Keeping this logic in a service (not the controller) means the access rules
 * can be unit tested without starting JavaFX, and every Admin screen can reuse
 * the same checks. The service has no database access: it only inspects the
 * User object already held in the session.
 *
 * @author M5 (Hetvik)
 */
public class AdminDashboardService {

    /**
     * Why a dashboard request was granted or refused. Using an enum instead of
     * strings or booleans lets callers and tests tell the failure reasons apart.
     */
    public enum AccessOutcome {
        /** The user is an active Admin. */
        GRANTED,
        /** No user is in the session (null). */
        NOT_LOGGED_IN,
        /** The account exists but has been deactivated. */
        INACTIVE,
        /** The account is active but has the Explorer or Researcher role. */
        NOT_ADMIN
    }

    /**
     * Result of an access check, in the same style as LoginController.AuthResult.
     * The message is written for the end user, so it does not expose technical
     * detail (US-S05).
     */
    public static class AccessResult {
        public final AccessOutcome outcome;
        public final String message;

        public AccessResult(AccessOutcome outcome, String message) {
            this.outcome = outcome;
            this.message = message;
        }
    }

    /**
     * The areas an Admin can navigate to from the dashboard. Each constant
     * carries the label shown in the UI, so the section list and its wording
     * are defined in one place.
     */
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

    /**
     * Full access check with an outcome and a user-facing message.
     *
     * The checks run from least to most specific: a missing user, then a
     * deactivated account, then the wrong role. The null check must stay first
     * because the later checks would otherwise throw a NullPointerException.
     *
     * @param user the session user, which may be null if nobody is logged in
     * @return an AccessResult describing whether access is granted and why
     */
    public AccessResult checkAccess(User user) {
        if (user == null) {
            return new AccessResult(
                    AccessOutcome.NOT_LOGGED_IN,
                    "Access denied. The administration dashboard is for Admins only."
            );
        }

        // A deactivated Admin must not keep access, even though their role is still ADMIN.
        if (!user.isActive()) {
            return new AccessResult(
                    AccessOutcome.INACTIVE,
                    "Access denied. The administration dashboard is for active Admins only."
            );
        }

        if (user.getRole() != User.Role.ADMIN) {
            return new AccessResult(
                    AccessOutcome.NOT_ADMIN,
                    "Access denied. The administration dashboard is for Admins only."
            );
        }

        return new AccessResult(
                AccessOutcome.GRANTED,
                "Access granted."
        );
    }

    /**
     * Convenience wrapper: true only if checkAccess would grant access.
     * Used by the controller when it only needs a yes/no answer.
     */
    public boolean canAccess(User user) {
        return checkAccess(user).outcome == AccessOutcome.GRANTED;
    }

    /**
     * Sections the given user may see on the dashboard (empty if access is denied).
     * Returning an empty list rather than null means callers can loop over the
     * result safely without a null check.
     */
    public List<AdminSection> getNavigationSections(User user) {
        if (!canAccess(user)) {
            return Collections.emptyList();
        }

        return Arrays.asList(AdminSection.values());
    }
}