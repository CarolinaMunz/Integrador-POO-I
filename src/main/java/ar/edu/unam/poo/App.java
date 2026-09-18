package ar.edu.unam.poo;

import ar.edu.unam.poo.service.DataInitializerService;
import ar.edu.unam.poo.util.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de JavaFX para el Sistema de Gestión Veterinaria.
 */
public class App extends Application {

    @Override
    public void init() throws Exception {
        super.init();
        // Inicializar persistencia y datos de muestra si es necesario
        try {
            DataInitializerService initializer = new DataInitializerService();
            initializer.inicializarSiEsNecesario();
        } catch (Exception e) {
            System.err.println("Advertencia al inicializar datos base: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1150, 750);

        primaryStage.setTitle("VetCare - Sistema de Gestión Veterinaria");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(650);

        primaryStage.setOnCloseRequest(event -> {
            // Cerrar conexión JPA al salir
            JpaUtil.close();
        });

        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        JpaUtil.close();
        super.stop();
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
