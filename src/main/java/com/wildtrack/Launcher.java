package com.wildtrack;

/**
 * Entry point so the app can be run from the IDE's run button.
 * Launching App via the run button fails because it extends Application and
 * JavaFX modules are not on the module path.
 *
 * This launcher delegates startup to the JavaFX application.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}