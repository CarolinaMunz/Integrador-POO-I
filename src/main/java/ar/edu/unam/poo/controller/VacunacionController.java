package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.service.AlertaVacunacion;
import ar.edu.unam.poo.service.VacunacionService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class VacunacionController implements Initializable {

    @FXML
    private RadioButton rbTodas;
    @FXML
    private RadioButton rbVencidas;
    @FXML
    private RadioButton rbProximas;
    @FXML
    private ToggleGroup tgAlertas;

    @FXML
    private Label lblTotalAlertas;
    @FXML
    private TableView<AlertaVacunacion> tblAlertas;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacMascota;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacDueño;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacContacto;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacNombre;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacUltimaFecha;
    @FXML
    private TableColumn<AlertaVacunacion, String> colVacVencimiento;
    @FXML
    private TableColumn<AlertaVacunacion, Void> colVacEstado;

    @FXML
    private Button btnAgendarTurno;

    private final VacunacionService vacunacionService = new VacunacionService();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tgAlertas = new ToggleGroup();
        rbTodas.setToggleGroup(tgAlertas);
        rbVencidas.setToggleGroup(tgAlertas);
        rbProximas.setToggleGroup(tgAlertas);

        configurarTabla();
        cargarAlertas();

        tblAlertas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, alerta) -> {
            btnAgendarTurno.setDisable(alerta == null);
        });
    }

    private void configurarTabla() {
        colVacMascota.setCellValueFactory(cell -> {
            Mascota m = cell.getValue().getMascota();
            return new SimpleStringProperty(
                    m != null ? m.getNombre() + " (" + m.getEspecie().getDescripcion() + ")" : "");
        });

        colVacDueño.setCellValueFactory(cell -> {
            Mascota m = cell.getValue().getMascota();
            return new SimpleStringProperty(
                    (m != null && m.getCliente() != null) ? m.getCliente().getNombreCompleto() : "");
        });

        colVacContacto.setCellValueFactory(cell -> {
            Mascota m = cell.getValue().getMascota();
            return new SimpleStringProperty((m != null && m.getCliente() != null) ? m.getCliente().getTelefono() : "");
        });

        colVacNombre.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTipoVacuna().getNombreComercial()));

        colVacUltimaFecha
                .setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFechaUltimaAplicacion() != null
                        ? cell.getValue().getFechaUltimaAplicacion().format(dtf)
                        : "N/D"));

        colVacVencimiento.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaVencimiento() != null ? cell.getValue().getFechaVencimiento().format(dtf)
                        : "N/D"));

        colVacEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    AlertaVacunacion a = getTableRow().getItem();
                    Label badge = new Label(a.getEstado());
                    badge.getStyleClass().add("badge");
                    if (a.isVencida()) {
                        badge.getStyleClass().add("badge-alerta");
                    } else if (a.isProximaAVencer()) {
                        badge.getStyleClass().add("badge-atencion");
                    }
                    setGraphic(badge);
                }
            }
        });
    }

    public void cargarAlertas() {
        List<AlertaVacunacion> todas = vacunacionService.obtenerAlertasVacunacion();

        List<AlertaVacunacion> filtradas;
        if (rbVencidas.isSelected()) {
            filtradas = todas.stream().filter(AlertaVacunacion::isVencida).collect(Collectors.toList());
        } else if (rbProximas.isSelected()) {
            filtradas = todas.stream().filter(AlertaVacunacion::isProximaAVencer).collect(Collectors.toList());
        } else {
            filtradas = todas;
        }

        tblAlertas.setItems(FXCollections.observableArrayList(filtradas));
        lblTotalAlertas.setText(filtradas.size() + " alerta(s) de vacunación activa(s)");
    }

    @FXML
    public void handleFiltrarAlertas() {
        cargarAlertas();
    }

    @FXML
    public void handleRefrescar() {
        cargarAlertas();
    }

    @FXML
    public void handleNuevaVacunacion() {
        Dialog<TipoVacuna> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Tipo de Vacuna");
        dialog.setHeaderText("Agregar vacuna al catálogo de la clínica");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej: Antirrábica Felina...");
        TextField txtEnfermedad = new TextField();
        txtEnfermedad.setPromptText("Ej: Rabia...");
        Spinner<Integer> spPeriodicidad = new Spinner<>(1, 60, 12);

        grid.add(new Label("Nombre Comercial:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Enfermedad que Previene:"), 0, 1);
        grid.add(txtEnfermedad, 1, 1);
        grid.add(new Label("Periodicidad (Meses):"), 0, 2);
        grid.add(spPeriodicidad, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                return new TipoVacuna(txtNombre.getText().trim(), txtEnfermedad.getText().trim(),
                        spPeriodicidad.getValue());
            }
            return null;
        });

        Optional<TipoVacuna> res = dialog.showAndWait();
        res.ifPresent(tv -> {
            try {
                vacunacionService.registrarTipoVacuna(tv);
                cargarAlertas();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Tipo de vacuna registrado exitosamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleAgendarTurno() {
        AlertaVacunacion alerta = tblAlertas.getSelectionModel().getSelectedItem();
        if (alerta != null && MainController.getInstance() != null) {
            MainController.getInstance().mostrarTurnos();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
