package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.SqliteReportDAO;
import com.wildtrack.dao.SqliteSightingDAO;
import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.dao.SqliteUserDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.ReportReviewItem;
import com.wildtrack.model.SightingReviewItem;
import com.wildtrack.model.User;
import com.wildtrack.service.AdminReportedContentService;
import com.wildtrack.service.AdminSightingReviewService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Admin-only UI for the Sprint 5 moderation workflows.
 *
 * The controller deliberately delegates decisions to the two services: they
 * enforce the active-admin check and keep the valid moderation transitions in
 * one place.
 */
public class ContentModerationController {
    @FXML private Label statusLabel;
    @FXML private TableView<SightingReviewItem> sightingTable;
    @FXML private TableView<ReportReviewItem> reportTable;
    @FXML private TextArea resolutionNotesField;

    private final AdminSightingReviewService sightingReviewService = new AdminSightingReviewService(
            new SqliteSightingDAO(DatabaseConnection.getInstance()),
            new SqliteUserDAO(DatabaseConnection.getInstance()),
            new SqliteSpeciesDAO(DatabaseConnection.getInstance()));
    private final AdminReportedContentService reportedContentService = new AdminReportedContentService(
            new SqliteReportDAO(DatabaseConnection.getInstance()),
            new SqliteSightingDAO(DatabaseConnection.getInstance()),
            new SqliteUserDAO(DatabaseConnection.getInstance()),
            new SqliteSpeciesDAO(DatabaseConnection.getInstance()));

    private User currentUser;

    /** Called by the admin dashboard after loading this FXML screen. */
    public void setCurrentUser(User user) {
        currentUser = user;
        if (user == null || user.getRole() != User.Role.ADMIN || !user.isActive()) {
            sightingTable.setDisable(true);
            reportTable.setDisable(true);
            resolutionNotesField.setDisable(true);
            statusLabel.setText("Access denied. Content moderation is for active Admins only.");
            return;
        }
        refreshQueues();
    }

    @FXML
    private void handleVerifySighting() {
        updateSelectedSighting("VERIFIED");
    }

    @FXML
    private void handleFlagSighting() {
        updateSelectedSighting("FLAGGED");
    }

    @FXML
    private void handleRejectSighting() {
        updateSelectedSighting("REJECTED");
    }

    @FXML
    private void handleDismissReport() {
        resolveSelectedReport("DISMISSED");
    }

    @FXML
    private void handleRejectReportedSighting() {
        resolveSelectedReport("SIGHTING_REJECTED");
    }

    @FXML
    private void handleRefresh() {
        refreshQueues();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/wildtrack/fxml/admin-dashboard.fxml"));
            Parent root = loader.load();
            loader.<AdminDashboardController>getController().setUser(currentUser);

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - ADMIN");
        } catch (IOException e) {
            statusLabel.setText("Unable to return to the Admin dashboard. Please try again later.");
        }
    }

    private void updateSelectedSighting(String status) {
        SightingReviewItem selected = sightingTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a pending sighting first.");
            return;
        }
        try {
            sightingReviewService.assignModerationStatus(currentUser, selected.getSightingId(), status);
            statusLabel.setText("Sighting #" + selected.getSightingId() + " marked " + status.toLowerCase() + ".");
            refreshQueues();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to update the sighting. Please refresh and try again.");
        }
    }

    private void resolveSelectedReport(String outcome) {
        ReportReviewItem selected = reportTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an open report first.");
            return;
        }
        try {
            reportedContentService.resolveReport(currentUser, selected.getReportId(), outcome,
                    resolutionNotesField.getText().trim());
            statusLabel.setText("Report #" + selected.getReportId() + " resolved.");
            resolutionNotesField.clear();
            refreshQueues();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to resolve the report. Please refresh and try again.");
        }
    }

    /** Reload both queues after every action so resolved items disappear immediately. */
    private void refreshQueues() {
        try {
            sightingTable.setItems(FXCollections.observableArrayList(sightingReviewService.getReviewQueue(currentUser)));
            reportTable.setItems(FXCollections.observableArrayList(reportedContentService.getOpenReports(currentUser)));
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to load moderation queues. Please try again later.");
        }
    }
}
