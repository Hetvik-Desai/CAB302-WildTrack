package com.wildtrack.service;

import com.wildtrack.model.User;
import com.wildtrack.service.AdminDashboardService.AccessOutcome;
import com.wildtrack.service.AdminDashboardService.AccessResult;
import com.wildtrack.service.AdminDashboardService.AdminSection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for AdminDashboardService (US-A01 - Access the administration dashboard).
 *
 * The access and navigation decisions live in a plain service class rather than
 * in AdminDashboardController, because the controller is bound to JavaFX.
 *
 * Acceptance criteria covered:
 *   AC1 - an authenticated Admin gets the dashboard
 *   AC2 - Admin-only functionality is reachable from the dashboard
 *   AC3 - non-admin users cannot access the dashboard
 *   AC4 - clear navigation to species, users and content management
 */
class AdminDashboardServiceTest {

    private AdminDashboardService service;

    @BeforeEach
    void setUp() {
        service = new AdminDashboardService();
    }

    /** Builds a user with the given role and active flag. */
    private static User userWith(User.Role role, boolean active) {
        return new User(1, "test_user", "test@wildtrack.test", "not-a-real-hash",
                role, active, "now", "now");
    }

    // =====================================================================
    // AC1 - Admin can access the dashboard
    // =====================================================================

    @Test
    void canAccess_activeAdmin_returnsTrue() {
        assertTrue(service.canAccess(userWith(User.Role.ADMIN, true)));
    }

    @Test
    void checkAccess_activeAdmin_returnsGranted() {
        AccessResult result = service.checkAccess(userWith(User.Role.ADMIN, true));

        assertEquals(AccessOutcome.GRANTED, result.outcome);
    }

    // =====================================================================
    // AC3 - Everyone else is denied
    // =====================================================================

    @Test
    void canAccess_explorer_returnsFalse() {
        assertFalse(service.canAccess(userWith(User.Role.EXPLORER, true)));
    }

    @Test
    void canAccess_researcher_returnsFalse() {
        // Researchers have extra tools but must still not get admin access.
        assertFalse(service.canAccess(userWith(User.Role.RESEARCHER, true)));
    }

    @Test
    void canAccess_nullUser_returnsFalseWithoutThrowing() {
        // No logged-in session at all.
        assertFalse(service.canAccess(null));
    }

    @Test
    void canAccess_userWithNoRole_returnsFalse() {
        // A half-populated User (role never set) must be denied, not crash.
        assertFalse(service.canAccess(new User()));
    }

    @Test
    void canAccess_deactivatedAdmin_returnsFalse() {
        assertFalse(service.canAccess(userWith(User.Role.ADMIN, false)));
    }

    @Test
    void checkAccess_explorer_returnsNotAdminWithClearMessage() {
        AccessResult result = service.checkAccess(userWith(User.Role.EXPLORER, true));

        assertEquals(AccessOutcome.NOT_ADMIN, result.outcome);
        assertNotNull(result.message);
        assertFalse(result.message.isBlank(), "Denied users should be told why");
        // US-S05: no technical detail leaking to the user.
        assertFalse(result.message.contains("Exception"));
        assertFalse(result.message.contains("com.wildtrack"));
    }

    @Test
    void checkAccess_nullUser_returnsNotLoggedIn() {
        AccessResult result = service.checkAccess(null);

        assertEquals(AccessOutcome.NOT_LOGGED_IN, result.outcome);
        assertFalse(result.message.isBlank());
    }

    @Test
    void checkAccess_deactivatedAdmin_returnsInactive() {
        AccessResult result = service.checkAccess(userWith(User.Role.ADMIN, false));

        assertEquals(AccessOutcome.INACTIVE, result.outcome);
        assertFalse(result.message.isBlank());
    }

    // =====================================================================
    // AC2 + AC4 - Navigation for admins
    // =====================================================================

    @Test
    void getNavigationSections_admin_containsUsersSpeciesAndContent() {
        List<AdminSection> sections = service.getNavigationSections(userWith(User.Role.ADMIN, true));

        assertEquals(3, sections.size());
        assertTrue(sections.contains(AdminSection.USER_MANAGEMENT));     // AC2: US-A06/A07 live here
        assertTrue(sections.contains(AdminSection.SPECIES_MANAGEMENT));
        assertTrue(sections.contains(AdminSection.CONTENT_MANAGEMENT));
    }

    @Test
    void getNavigationSections_admin_everyLabelIsPresentAndUnique() {
        // "Clear navigation": no blank button text, and no two buttons that read the same.
        List<AdminSection> sections = service.getNavigationSections(userWith(User.Role.ADMIN, true));
        Set<String> seenLabels = new HashSet<>();

        for (AdminSection section : sections) {
            assertNotNull(section.getLabel());
            assertFalse(section.getLabel().isBlank());
            assertTrue(seenLabels.add(section.getLabel()), "Duplicate label: " + section.getLabel());
        }
    }

    // =====================================================================
    // AC3 - No navigation leaks to anyone else
    // =====================================================================

    @Test
    void getNavigationSections_explorer_returnsEmptyList() {
        assertTrue(service.getNavigationSections(userWith(User.Role.EXPLORER, true)).isEmpty());
    }

    @Test
    void getNavigationSections_researcher_returnsEmptyList() {
        assertTrue(service.getNavigationSections(userWith(User.Role.RESEARCHER, true)).isEmpty());
    }

    @Test
    void getNavigationSections_nullUser_returnsEmptyList() {
        assertTrue(service.getNavigationSections(null).isEmpty());
    }

    @Test
    void getNavigationSections_deactivatedAdmin_returnsEmptyList() {
        assertTrue(service.getNavigationSections(userWith(User.Role.ADMIN, false)).isEmpty());
    }

    // =====================================================================
    // Role changes take effect immediately (links to US-A07)
    // =====================================================================

    @Test
    void canAccess_adminDemotedToExplorer_losesAccessImmediately() {
        User user = userWith(User.Role.ADMIN, true);
        assertTrue(service.canAccess(user));

        user.setRole(User.Role.EXPLORER);

        // Same service instance, same User object: the decision must be re-evaluated
        // on every call, not cached from the first check.
        assertFalse(service.canAccess(user));
    }
}