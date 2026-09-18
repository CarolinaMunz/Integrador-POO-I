package ar.edu.unam.poo.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private StackPane contentPane;
    @FXML
    private Button btnClientes;
    @FXML
    private Button btnTurnos;
    @FXML
    private Button btnHistorial;
    @FXML
    private Button btnVacunacion;
    @FXML
    private Button btnVeterinarios;

    private static MainController instance;

    public static MainController getInstance() {
        return instance;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        instance = this;
        mostrarClientes();
    }

    @FXML
    public void mostrarClientes() {
        cargarVista("/view/ClientesView.fxml", btnClientes);
    }

    @FXML
    public void mostrarTurnos() {
        cargarVista("/view/TurnosView.fxml", btnTurnos);
    }

    @FXML
    public void mostrarHistorial() {
        cargarVista("/view/HistorialView.fxml", btnHistorial);
    }

    @FXML
    public void mostrarVacunacion() {
        cargarVista("/view/VacunacionView.fxml", btnVacunacion);
    }

    @FXML
    public void mostrarVeterinariosServicios() {
        cargarVista("/view/VeterinariosServiciosView.fxml", btnVeterinarios);
    }

    private void cargarVista(String fxmlPath, Button botonActivo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent vista = loader.load();
            contentPane.getChildren().setAll(vista);

            actualizarBotonActivo(botonActivo);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al cargar la vista " + fxmlPath + ": " + e.getMessage());
        }
    }

    private void actualizarBotonActivo(Button botonActivo) {
        Button[] botones = { btnClientes, btnTurnos, btnHistorial, btnVacunacion, btnVeterinarios };
        for (Button b : botones) {
            if (b != null) {
                b.getStyleClass().remove("active");
            }
        }
        if (botonActivo != null && !botonActivo.getStyleClass().contains("active")) {
            botonActivo.getStyleClass().add("active");
        }
    }
}
