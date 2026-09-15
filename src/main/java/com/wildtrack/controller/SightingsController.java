package com.wildtrack.controller;

import com.wildtrack.model.Sighting;
import com.wildtrack.model.User;
import com.wildtrack.service.SightingService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class SightingsController {

    @FXML
    private AnchorPane sightingListPane;

    @FXML
    private AnchorPane mapPane;

    @FXML
    private Button backButton;

    private SightingService sightingService;
    private User currentUser;

    public void init(SightingService sightingService, User currentUser) {
        this.sightingService = sightingService;
        this.currentUser = currentUser;
        loadSightings();
    }

    private void loadSightings() {
        List<Sighting> sightings = sightingService.getAllSightings();
        // TODO: populate sightingListPane with the list
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader;
            Parent root;

            if (currentUser.getRole() == User.Role.RESEARCHER) {
                loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/researcher-dashboard.fxml"));
                root = loader.load();
                ResearcherDashboardController controller = loader.getController();
                controller.setUser(currentUser);
            } else {
                loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/explorer-dashboard.fxml"));
                root = loader.load();
                ExplorerDashboardController controller = loader.getController();
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {

    }
}