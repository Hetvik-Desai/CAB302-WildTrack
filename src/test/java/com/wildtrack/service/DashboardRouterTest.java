package com.wildtrack.service;

import com.wildtrack.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardRouterTest {

    @Test
    void explorerGoesToExplorerDashboard() {
        assertEquals("explorer-dashboard.fxml",
                DashboardRouter.dashboardFxmlFor(User.Role.EXPLORER));
    }

    @Test
    void researcherGoesToResearcherDashboard() {
        assertEquals("researcher-dashboard.fxml",
                DashboardRouter.dashboardFxmlFor(User.Role.RESEARCHER));
    }

    @Test
    void adminGoesToAdminDashboard() {
        assertEquals("admin-dashboard.fxml",
                DashboardRouter.dashboardFxmlFor(User.Role.ADMIN));
    }

    @Test
    void missingRoleIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> DashboardRouter.dashboardFxmlFor(null));
    }
}