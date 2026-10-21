package com.wildtrack.controller;

import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import com.wildtrack.service.SpeciesService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class SpeciesListController {

    @FXML
    private FlowPane speciesFlowPane;

    @FXML
    private Button backButton;

    @FXML
    private NavBarController navBarController;

    private SpeciesService speciesService;
    private User currentUser;

    public void init(SpeciesService speciesService, User currentUser) {
        this.speciesService = speciesService;
        this.currentUser = currentUser;
        navBarController.setUser(currentUser, "Species");
        loadSpeciesCards();
    }

    private void loadSpeciesCards() {
        List<Species> allSpecies = speciesService.getAllSpecies();

        for (Species species : allSpecies) {
            speciesFlowPane.getChildren().add(createSpeciesCard(species));
        }
    }

    private StackPane createSpeciesCard(Species species) {
        double cardWidth = 370;
        double cardHeight = 240;
        double overlayHeight = 90;

        ImageView imageView = new ImageView();
        imageView.setFitWidth(cardWidth);
        imageView.setFitHeight(cardHeight);

        imageView.setPreserveRatio(true);

        try {
            String imagePath = speciesService.getMainPhotoPath(species);
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            imageView.setImage(image);

            if (image != null && !image.isError()) {
                double imgWidth = image.getWidth();
                double imgHeight = image.getHeight();

                double targetRatio = cardWidth / cardHeight;
                double imgRatio = imgWidth / imgHeight;

                double cropWidth = imgWidth;
                double cropHeight = imgHeight;

                if (imgRatio > targetRatio) {
                    cropWidth = imgHeight * targetRatio;
                }
                else {
                    cropHeight = imgWidth / targetRatio;
                }

                double cropX = (imgWidth - cropWidth) / 2;
                double cropY = (imgHeight - cropHeight) / 2;

                imageView.setViewport(new javafx.geometry.Rectangle2D(cropX, cropY, cropWidth, cropHeight));
            }
        } catch (Exception e) {
            System.err.println("Error loading image for " + species.getCommonName() + ": " + e.getMessage());
        }

        Rectangle cardClip = new Rectangle(cardWidth, cardHeight);
        cardClip.setArcWidth(20);
        cardClip.setArcHeight(20);

        Rectangle darkOverlay = new Rectangle(cardWidth, overlayHeight);
        darkOverlay.setFill(Color.rgb(15, 20, 15, 0.85));
        StackPane.setAlignment(darkOverlay, Pos.BOTTOM_CENTER);

        Label nameLabel = new Label(species.getCommonName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        String statusText = species.getConservationStatus() != null
                ? species.getConservationStatus()
                : "Status unavailable";
        Label statusLabel = new Label(statusText);
        statusLabel.setStyle("-fx-text-fill: " + statusColor(species.getConservationStatus())
                + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox darkTextBox = new VBox(3, nameLabel, statusLabel);
        darkTextBox.setMaxWidth(cardWidth);
        darkTextBox.setMaxHeight(overlayHeight);
        darkTextBox.setAlignment(Pos.BOTTOM_LEFT);

        StackPane.setAlignment(darkTextBox, Pos.BOTTOM_LEFT);
        StackPane.setMargin(darkTextBox, new Insets(0, 0, 20, 20));

        StackPane card = new StackPane(imageView, darkOverlay, darkTextBox);
        card.setPrefSize(cardWidth, cardHeight);
        card.setClip(cardClip);
        card.setStyle("-fx-cursor: hand;");

        card.setOnMouseClicked(event -> openSpeciesProfile(species.getSpeciesId()));

        return card;
    }

    private void openSpeciesProfile(int speciesId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/species-profile.fxml"));
            Parent root = loader.load();

            SpeciesProfileController controller = loader.getController();
            controller.init(speciesService, currentUser, speciesId);

            Stage stage = (Stage) speciesFlowPane.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - Species Profile");
        } catch (IOException e) {
            e.printStackTrace();
        }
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
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String statusColor(String status) {
        if (status == null) {
            return "#dddddd";
        }
        return switch (status.toLowerCase().trim()) {
            case "least concern" -> "#6fcf6f";
            case "near threatened" -> "#c5e063";
            case "vulnerable" -> "#ffd23f";
            case "endangered" -> "#ff9f43";
            case "critically endangered" -> "#ff6b6b";
            default -> "#dddddd";
        };
    }
}