package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.model.Consulta;
import ar.edu.unam.poo.model.Especialidad;
import ar.edu.unam.poo.model.Guarderia;
import ar.edu.unam.poo.model.Peluqueria;
import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Vacunacion;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.service.ServicioService;
import ar.edu.unam.poo.service.VacunacionService;
import ar.edu.unam.poo.service.VeterinarioService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class VeterinariosServiciosController implements Initializable {

    @FXML
    private TableView<Veterinario> tblVeterinarios;
    @FXML
    private TableColumn<Veterinario, String> colVetMatricula;
    @FXML
    private TableColumn<Veterinario, String> colVetNombre;
    @FXML
    private TableColumn<Veterinario, String> colVetEspecialidades;

    @FXML
    private TableView<Servicio> tblServicios;
    @FXML
    private TableColumn<Servicio, String> colSerNombre;
    @FXML
    private TableColumn<Servicio, String> colSerPrecio;
    @FXML
    private TableColumn<Servicio, String> colSerDuracion;
    @FXML
    private TableColumn<Servicio, String> colSerTipo;

    private final VeterinarioService veterinarioService = new VeterinarioService();
    private final ServicioService servicioService = new ServicioService();
    private final VacunacionService vacunacionService = new VacunacionService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTablas();
        cargarDatos();
    }

    private void configurarTablas() {
        colVetMatricula.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMatricula()));
        colVetNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreCompleto()));
        colVetEspecialidades.setCellValueFactory(cell -> {
            String esp = cell.getValue().getEspecialidades().stream()
                    .map(Especialidad::getDescripcion)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(esp.isEmpty() ? "General" : esp);
        });

        colSerNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colSerPrecio.setCellValueFactory(cell -> new SimpleStringProperty("$" + cell.getValue().getPrecio()));
        colSerDuracion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDuracion() + " min"));
        colSerTipo.setCellValueFactory(cell -> {
            Servicio s = cell.getValue();
            String tipo = "Servicio";
            if (s instanceof Consulta)
                tipo = "Consulta";
            else if (s instanceof Vacunacion)
                tipo = "Vacunación";
            else if (s instanceof Peluqueria)
                tipo = "Peluquería";
            else if (s instanceof Guarderia)
                tipo = "Guardería";
            return new SimpleStringProperty(tipo);
        });
    }

    private void cargarDatos() {
        tblVeterinarios.setItems(FXCollections.observableArrayList(veterinarioService.listarVeterinarios()));
        tblServicios.setItems(FXCollections.observableArrayList(servicioService.listarServicios()));
    }

    @FXML
    public void handleNuevoVeterinario() {
        Dialog<Veterinario> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Veterinario");
        dialog.setHeaderText("Alta de profesional médico veterinario");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField txtNombre = new TextField();
        TextField txtApellido = new TextField();
        TextField txtDni = new TextField();
        TextField txtTelefono = new TextField();
        TextField txtEmail = new TextField();
        TextField txtMatricula = new TextField();

        VBox boxEspecialidades = new VBox(4);
        List<CheckBox> checkBoxes = new ArrayList<>();
        for (Especialidad e : Especialidad.values()) {
            CheckBox cb = new CheckBox(e.getDescripcion());
            cb.setUserData(e);
            checkBoxes.add(cb);
            boxEspecialidades.getChildren().add(cb);
        }

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Apellido:"), 0, 1);
        grid.add(txtApellido, 1, 1);
        grid.add(new Label("Matrícula Profesional:"), 0, 2);
        grid.add(txtMatricula, 1, 2);
        grid.add(new Label("DNI:"), 0, 3);
        grid.add(txtDni, 1, 3);
        grid.add(new Label("Teléfono:"), 0, 4);
        grid.add(txtTelefono, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(txtEmail, 1, 5);
        grid.add(new Label("Especialidades:"), 0, 6);
        grid.add(boxEspecialidades, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                Veterinario v = new Veterinario(
                        txtNombre.getText().trim(),
                        txtApellido.getText().trim(),
                        txtDni.getText().trim(),
                        txtTelefono.getText().trim(),
                        txtEmail.getText().trim(),
                        txtMatricula.getText().trim());
                for (CheckBox chk : checkBoxes) {
                    if (chk.isSelected()) {
                        v.agregarEspecialidad((Especialidad) chk.getUserData());
                    }
                }
                return v;
            }
            return null;
        });

        Optional<Veterinario> res = dialog.showAndWait();
        res.ifPresent(v -> {
            try {
                veterinarioService.registrarVeterinario(v);
                cargarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Veterinario registrado correctamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleNuevoServicio() {
        Dialog<Servicio> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Servicio");
        dialog.setHeaderText("Configurar nuevo servicio en el catálogo");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField txtNombre = new TextField();
        TextField txtPrecio = new TextField("10000.00");
        Spinner<Integer> spDuracion = new Spinner<>(5, 360, 30, 5);

        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList(
                "Consulta Médica", "Peluquería", "Guardería de Día", "Vacunación"));
        cbTipo.setValue("Consulta Médica");

        ComboBox<TipoVacuna> cbTipoVacuna = new ComboBox<>(
                FXCollections.observableArrayList(vacunacionService.listarTiposVacuna()));
        cbTipoVacuna.setDisable(true);

        cbTipo.setOnAction(e -> {
            cbTipoVacuna.setDisable(!"Vacunación".equals(cbTipo.getValue()));
        });

        grid.add(new Label("Tipo de Servicio:"), 0, 0);
        grid.add(cbTipo, 1, 0);
        grid.add(new Label("Nombre Descriptivo:"), 0, 1);
        grid.add(txtNombre, 1, 1);
        grid.add(new Label("Precio Base ($):"), 0, 2);
        grid.add(txtPrecio, 1, 2);
        grid.add(new Label("Duración (minutos):"), 0, 3);
        grid.add(spDuracion, 1, 3);
        grid.add(new Label("Vacuna Asociada:"), 0, 4);
        grid.add(cbTipoVacuna, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                String tipo = cbTipo.getValue();
                String nombre = txtNombre.getText().trim();
                BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
                int duracion = spDuracion.getValue();

                switch (tipo) {
                    case "Consulta Médica" -> {
                        return new Consulta(nombre, precio, duracion);
                    }
                    case "Peluquería" -> {
                        return new Peluqueria(nombre, precio, duracion, "General");
                    }
                    case "Guardería de Día" -> {
                        return new Guarderia(nombre, precio, duracion, 10);
                    }
                    case "Vacunación" -> {
                        return new Vacunacion(nombre, precio, duracion, cbTipoVacuna.getValue(), 1);
                    }
                }
            }
            return null;
        });

        Optional<Servicio> res = dialog.showAndWait();
        res.ifPresent(s -> {
            try {
                servicioService.registrarServicio(s);
                cargarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Servicio agregado al catálogo exitosamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
