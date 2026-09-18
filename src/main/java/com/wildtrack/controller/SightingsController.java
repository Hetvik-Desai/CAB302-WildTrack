package com.wildtrack.controller;

import com.wildtrack.model.Sighting;
import com.wildtrack.model.User;
import com.wildtrack.service.SightingService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class SightingsController {

    @FXML private AnchorPane sightingListPane;
    @FXML private AnchorPane mapPane;
    @FXML private Button backButton;
    @FXML private Button logSightingButton;
    @FXML private TabPane sightingTabPane;
    @FXML private ComboBox<String> speciesFilterBox;
    @FXML private ComboBox<String> statusFilterBox;
    @FXML private ListView<Sighting> sightingListView;
    @FXML private SightingMapController sightingMapController;

    private SightingService sightingService;
    private User currentUser;

    public void init(SightingService sightingService, User currentUser) {
        this.sightingService = sightingService;
        this.currentUser = currentUser;
        loadSightings();
    }

    private void loadSightings() {
        boolean showMineOnly = sightingTabPane.getSelectionModel().getSelectedIndex() == 0;

        List<Sighting> sightings = showMineOnly
                ? sightingService.getSightingsByUser(currentUser.getUserId())
                : sightingService.getAllSightings();

        ObservableList<Sighting> items = FXCollections.observableArrayList(sightings);
        sightingListView.setItems(items);
    }

    @FXML
    public void initialize() {
        sightingTabPane.getSelectionModel().selectedIndexProperty()
                .addListener((obs, oldVal, newVal) -> loadSightings());

        sightingListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Sighting sighting, boolean empty) {
                super.updateItem(sighting, empty);

                if (empty || sighting == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Label nameLabel = new Label("Species #" + sighting.getSpeciesId());
                nameLabel.setStyle("-fx-font-weight: bold;");

                Label statusLabel = new Label(sighting.getStatus());
                statusLabel.setStyle(statusStyle(sighting.getStatus()));

                Label dateLabel = new Label(sighting.getSightedAt());
                dateLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

                HBox topRow = new HBox(10, nameLabel, statusLabel);
                VBox card = new VBox(4, topRow, dateLabel);
                card.setStyle("-fx-padding: 8; -fx-border-color: lightgray; -fx-border-radius: 6; -fx-background-radius: 6;");

                setGraphic(card);
                setText(null);
            }
        });

        //Listener for sightingListView to call showSighting()
        sightingListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        sightingMapController.showSighting(
                                selected.getLatitude(), selected.getLongitude());
                    }
                });
    }

    private String statusStyle(String status) {
        return switch (status) {
            case "VERIFIED" -> "-fx-text-fill: green;";
            case "PENDING" -> "-fx-text-fill: orange;";
            case "FLAGGED", "REJECTED" -> "-fx-text-fill: red;";
            default -> "-fx-text-fill: gray;";
        };
    }

    @FXML
    private void handleLogSighting(ActionEvent event) {
        // TODO: open the log-sighting form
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
}