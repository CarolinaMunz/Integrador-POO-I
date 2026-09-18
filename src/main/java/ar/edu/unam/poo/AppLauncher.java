package ar.edu.unam.poo;

import javafx.application.Application;

/**
 * Lanzador para iniciar JavaFX eludiendo la comprobación de módulo JavaFX
 * al empaquetar en fat jar o ejecutar directamente.
 */
public class AppLauncher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
