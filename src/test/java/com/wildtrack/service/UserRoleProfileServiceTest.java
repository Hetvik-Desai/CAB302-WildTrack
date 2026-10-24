package com.wildtrack.service;

import com.wildtrack.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests for UserRoleProfileService: the label, description and icon shown for each user role.
 */
class UserRoleProfileServiceTest {

    // The service used by all tests
    private final UserRoleProfileService service = new UserRoleProfileService();

    @Test
    void profileForRoleReturnsOnePresentationForTheAssignedRole() {
        UserRoleProfileService.RolePresentation profile = service.profileFor(User.Role.RESEARCHER);

        assertEquals("Researcher", profile.label());
        assertEquals("Analyse data, compare migration", profile.description());
        assertEquals("🔬", profile.icon());
    }

    @Test
    void profileForEachRoleHasItsOwnLabelAndDescription() {
        assertEquals("Explorer", service.profileFor(User.Role.EXPLORER).label());
        assertEquals("Researcher", service.profileFor(User.Role.RESEARCHER).label());
        assertEquals("Admin", service.profileFor(User.Role.ADMIN).label());
    }

    @Test
    void profileForMissingRoleReturnsSafeDefault() {
        assertNotNull(service.profileFor(null));
        assertEquals("User", service.profileFor(null).label());
    }
}
