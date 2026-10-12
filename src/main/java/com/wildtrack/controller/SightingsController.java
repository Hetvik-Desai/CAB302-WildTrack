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
import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.service.SpeciesService;
import javafx.scene.Node;
import java.util.ArrayList;
import com.wildtrack.model.Species;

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
    @FXML private NavBarController navBarController;

    private SightingService sightingService;
    private User currentUser;
    private List<Node> originalListContent;
    private SpeciesService speciesService;

    public void init(SightingService sightingService, User currentUser) {
        this.sightingService = sightingService;
        this.currentUser = currentUser;
        this.speciesService = new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance()));
        navBarController.setUser(currentUser, "Sightings");
        setupFilters();
        loadSightings();
    }

    private void loadSightings() {
        boolean showMineOnly = sightingTabPane.getSelectionModel().getSelectedIndex() == 0;

        List<Sighting> sightings = showMineOnly
                ? sightingService.getSightingsByUser(currentUser.getUserId())
                : sightingService.getAllSightings();

        String selectedSpecies = speciesFilterBox.getValue();
        if (selectedSpecies != null && !selectedSpecies.equals("All species")) {
            sightings = sightings.stream()
                    .filter(s -> speciesService.getSpeciesProfile(s.getSpeciesId())
                            .map(sp -> sp.getCommonName().equals(selectedSpecies))
                            .orElse(false))
                    .collect(Collectors.toList());
        }

        String selectedStatus = statusFilterBox.getValue();
        if (selectedStatus != null && !selectedStatus.equals("All statuses")) {
            sightings = sightings.stream()
                    .filter(s -> selectedStatus.equals(s.getStatus()))
                    .collect(Collectors.toList());
        }

        ObservableList<Sighting> items = FXCollections.observableArrayList(sightings);
        sightingListView.setItems(items);
    }

    @FXML
    public void initialize() {
        originalListContent = new ArrayList<>(sightingListPane.getChildren());

        sightingTabPane.getSelectionModel().selectedIndexProperty()
                .addListener((obs, oldVal, newVal) -> loadSightings());

        sightingListView.setCellFactory(list -> createSightingCell());

        sightingListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        sightingMapController.showSighting(
                                selected.getLatitude(), selected.getLongitude());
                    }
                });
    }

    private ListCell<Sighting> createSightingCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Sighting sighting, boolean empty) {
                super.updateItem(sighting, empty);

                if (empty || sighting == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                setGraphic(buildSightingCard(sighting));
                setText(null);
            }
        };
    }

    private VBox buildSightingCard(Sighting sighting) {
        String speciesName = speciesService.getSpeciesProfile(sighting.getSpeciesId())
                .map(Species::getCommonName)
                .orElse("Unknown species");

        Label nameLabel = new Label(speciesName);
        nameLabel.setStyle("-fx-font-weight: bold;");

        Label statusLabel = new Label(sighting.getStatus());
        statusLabel.setStyle(statusStyle(sighting.getStatus()));

        Label dateLabel = new Label(sighting.getSightedAt());
        dateLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        HBox topRow = new HBox(10, nameLabel, statusLabel);
        HBox headerRow = new HBox(10, topRow);

        if (sighting.getUserId() == currentUser.getUserId()) {
            Button deleteButton = new Button("Delete");
            deleteButton.setStyle("-fx-font-size: 11px; -fx-text-fill: #cc0000;");
            deleteButton.setOnAction(e -> handleDelete(sighting));
            headerRow.getChildren().add(deleteButton);
        }

        VBox card = new VBox(4, headerRow, dateLabel);
        card.setStyle("-fx-padding: 8; -fx-border-color: lightgray; -fx-border-radius: 6; -fx-background-radius: 6;");
        return card;
    }

    private String statusStyle(String status) {
        return switch (status) {
            case "VERIFIED" -> "-fx-text-fill: green;";
            case "PENDING" -> "-fx-text-fill: orange;";
            case "FLAGGED", "REJECTED" -> "-fx-text-fill: red;";
            default -> "-fx-text-fill: gray;";
        };
    }

    private void setupFilters() {
        statusFilterBox.getItems().setAll("All statuses", "VERIFIED", "PENDING", "FLAGGED", "REJECTED");
        statusFilterBox.setValue("All statuses");
        statusFilterBox.setOnAction(e -> loadSightings());

        speciesFilterBox.getItems().add("All species");
        for (Species species : speciesService.getAllSpecies()) {
            speciesFilterBox.getItems().add(species.getCommonName());
        }
        speciesFilterBox.setValue("All species");
        speciesFilterBox.setOnAction(e -> loadSightings());
    }

    private void handleDelete(Sighting sighting) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this sighting record?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                sightingService.deleteSighting(sighting.getSightingId());
                loadSightings();
            }
        });
    }

    @FXML
    private void handleLogSighting(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/log-sighting.fxml"));
            Parent formRoot = loader.load();

            LogSightingController controller = loader.getController();
            controller.init(speciesService, sightingService, currentUser.getUserId(), this::showSightingList);

            AnchorPane.setTopAnchor(formRoot, 0.0);
            AnchorPane.setBottomAnchor(formRoot, 0.0);
            AnchorPane.setLeftAnchor(formRoot, 0.0);
            AnchorPane.setRightAnchor(formRoot, 0.0);

            sightingListPane.getChildren().setAll(formRoot);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showSightingList() {
        sightingListPane.getChildren().setAll(originalListContent);
        loadSightings();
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