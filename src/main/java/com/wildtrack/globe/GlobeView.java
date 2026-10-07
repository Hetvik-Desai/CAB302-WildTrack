package com.wildtrack.globe;
import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

public class GlobeView {

    private static final double RADIUS = 400;
    private final Group globeGroup;
    private final StackPane container;
    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private double anchorX, anchorY;
    private double anchorAngleX, anchorAngleY;
    private final Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
    private final Rotate rotateY =new Rotate(0, Rotate.Y_AXIS);

    /**
     * A rotatable and zoomable 3D globe built from a textured JavaFX sphere.
     * Markers are placed by converting latitude and longitude to a point on the
     * sphere's surface, and are added to the same group as the globe so they
     * rotate with it.
     */
    public GlobeView() {
        Sphere sphere = prepGlobe();

        //Creates group
        globeGroup = new Group(sphere);
        globeGroup.getTransforms().addAll(rotateX, rotateY);
        Group root3D = new Group(globeGroup);

        SubScene subScene = new SubScene(root3D, 600, 600, true, SceneAntialiasing.BALANCED);

        //Initial view
        camera.setTranslateZ(-2500);
        camera.setNearClip(0.1);
        camera.setFarClip(6000);
        subScene.setCamera(camera);

        //Ensures globe renders at correct size (not 600, 600 thats in the constructor)
        container = new StackPane(subScene);
        subScene.widthProperty().bind(container.widthProperty());
        subScene.heightProperty().bind(container.heightProperty());

        //Receives where the mouse press was + globes angle at that time
        container.setOnMousePressed(e -> {
            anchorX = e.getSceneX();
            anchorY = e.getSceneY();
            anchorAngleX = rotateX.getAngle();
            anchorAngleY = rotateY.getAngle();
        });

        //Drags globe
        container.setOnMouseDragged(e -> {
            rotateY.setAngle(anchorAngleY + (e.getSceneX() - anchorX) * 0.3);
            rotateX.setAngle(anchorAngleX - (e.getSceneY() - anchorY) * 0.3);
        });

        //Scroll control
        container.setOnScroll(e -> {
            double newZ = camera.getTranslateZ() + e.getDeltaY() * 2;
            if (newZ < -4000) newZ = -4000;
            if (newZ > -900) newZ = -900;
            camera.setTranslateZ(newZ);
        });
    }

    /**
     * Exposes the globe's root node so it can be added to a screen.
     *
     * @return the container holding the 3D subscene
     */
    public Parent getView() {
        return container;
    }

    /**
     * Places a marker on the globe at the given coordinates.
     * The vertical position is derived linearly from latitude rather than
     * using geometry. Using geometric positioning instead made markers
     * drift.
     *
     * @param lat latitude in degrees, -90 to 90
     * @param lon longitude in degrees, -180 to 180
     */
    public void showSighting(double lat, double lon) {
        //Derives marker lat by linear
        double y = -RADIUS * (lat / 90.0);
        //Finds a points, calculates radius
        double ringRadius = Math.sqrt(Math.max(0, RADIUS * RADIUS - y * y));
        double lonRad = Math.toRadians(lon + 180);

        //Builds marker and calculates orientation
        Sphere marker = new Sphere(10);
        marker.setMaterial(new PhongMaterial(Color.RED));
        marker.setTranslateX(-ringRadius * Math.sin(lonRad));
        marker.setTranslateY(y);
        marker.setTranslateZ(ringRadius * Math.cos(lonRad));

        globeGroup.getChildren().add(marker);
    }

    //Makes sphere and textures
    private Sphere prepGlobe() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseMap(new Image(getClass().getResourceAsStream("/Images/DayTexture.jpg")));
        Sphere sphere = new Sphere(RADIUS);
        sphere.setMaterial(material);
        return sphere;
    }

    /**
     * Removes every marker from the globe, leaving the sphere itself.
     */
    public void clearMarkers() {
        globeGroup.getChildren().removeIf(n -> n instanceof Sphere s && s.getRadius() < RADIUS);
    }
}