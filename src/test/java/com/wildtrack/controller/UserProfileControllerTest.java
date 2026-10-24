package com.wildtrack.controller;

import com.wildtrack.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for UserProfileController: the profile summary text and the dashboard path for each role.
 */
class UserProfileControllerTest {

    // Checks an Explorer's details are formatted correctly for display
    @Test
    void buildProfileSummary_formatsExplorerProfileForDisplay() {
        User user = new User(
                7,
                "Alex Thompson",
                "email@gmail.com",
                "hashed-password",
                User.Role.EXPLORER,
                true,
                "2024-08-12",
                "2024-08-12"
        );

        UserProfileController.ProfileSummary summary = UserProfileController.buildProfileSummary(user);

        assertEquals("Alex Thompson", summary.fullName());
        assertEquals("email@gmail.com", summary.email());
        assertEquals("Explorer", summary.roleLabel());
        assertEquals("Explore species, log sightings", summary.roleDescription());
        assertEquals("12 Aug 2024", summary.memberSince());
        assertEquals("Australia", summary.basedIn());
        assertEquals("+61 431 123 123", summary.phone());
    }

    // Explorer users should go back to the Explorer dashboard
    @Test
    void dashboardPath_returnsExplorerDashboardForExplorer() {
        assertEquals(
                "/com/wildtrack/fxml/explorer-dashboard.fxml",
                UserProfileController.dashboardPathFor(User.Role.EXPLORER)
        );
    }

    // Researcher users should go back to the Researcher dashboard
    @Test
    void dashboardPath_returnsResearcherDashboardForResearcher() {
        assertEquals(
                "/com/wildtrack/fxml/researcher-dashboard.fxml",
                UserProfileController.dashboardPathFor(User.Role.RESEARCHER)
        );
    }
}
