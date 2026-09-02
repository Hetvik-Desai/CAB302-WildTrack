package com.wildtrack;

/**
 * Entry point so the app can be ran from the IDE's run button.
 * Launching App via run button fails because it extends Application and
 * JavaFX modules are not on the module path.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}