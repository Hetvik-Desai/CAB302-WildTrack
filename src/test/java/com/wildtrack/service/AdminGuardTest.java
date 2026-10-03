package com.wildtrack.service;

import com.wildtrack.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for the shared Admin-only check used by SpeciesService and DataIntegrityService.
 */
class AdminGuardTest {

    private User makeUser(User.Role role, boolean active) {
        User user = new User();
        user.setUserId(1);
        user.setUsername("tester");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    @Test
    void activeAdminIsAllowed() {
        assertDoesNotThrow(() -> AdminGuard.requireActiveAdmin(makeUser(User.Role.ADMIN, true)));
    }

    @Test
    void explorerIsRejected() {
        assertThrows(SecurityException.class,
                () -> AdminGuard.requireActiveAdmin(makeUser(User.Role.EXPLORER, true)));
    }

    @Test
    void researcherIsRejected() {
        assertThrows(SecurityException.class,
                () -> AdminGuard.requireActiveAdmin(makeUser(User.Role.RESEARCHER, true)));
    }

    @Test
    void nullUserIsRejected() {
        assertThrows(SecurityException.class, () -> AdminGuard.requireActiveAdmin(null));
    }

    @Test
    void userWithNoRoleIsRejected() {
        assertThrows(SecurityException.class, () -> AdminGuard.requireActiveAdmin(new User()));
    }

    @Test
    void disabledAdminIsRejected() {
        assertThrows(SecurityException.class,
                () -> AdminGuard.requireActiveAdmin(makeUser(User.Role.ADMIN, false)));
    }

    @Test
    void rejectionMessageHasNoTechnicalDetail() {
        SecurityException e = assertThrows(SecurityException.class, () -> AdminGuard.requireActiveAdmin(null));

        assertFalse(e.getMessage().isBlank());
        assertFalse(e.getMessage().contains("Exception"));
        assertFalse(e.getMessage().contains("com.wildtrack"));
    }
}