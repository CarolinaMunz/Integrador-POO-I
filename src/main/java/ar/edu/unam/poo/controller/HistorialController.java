package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.service.ClienteService;
import ar.edu.unam.poo.service.HistorialService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class HistorialController implements Initializable {

    @FXML
    private ComboBox<Mascota> cbMascotas;
    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;
    @FXML
    private Label lblInfoMascota;

    @FXML
    private TableView<HistorialMedico> tblHistorial;
    @FXML
    private TableColumn<HistorialMedico, String> colHistFecha;
    @FXML
    private TableColumn<HistorialMedico, String> colHistVeterinario;
    @FXML
    private TableColumn<HistorialMedico, String> colHistServicios;

    @FXML
    private TextArea txtDiagnostico;
    @FXML
    private TextArea txtTratamiento;
    @FXML
    private TextArea txtObservaciones;

    private final HistorialService historialService = new HistorialService();
    private final ClienteService clienteService = new ClienteService();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTabla();
        cargarMascotas();

        tblHistorial.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, hist) -> {
            mostrarDetalleRegistro(hist);
        });
    }

    private void configurarTabla() {
        colHistFecha
                .setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFechaAtencion().format(dtf)));

        colHistVeterinario.setCellValueFactory(cell -> {
            Turno t = cell.getValue().getTurno();
            return new SimpleStringProperty(
                    t != null && t.getVeterinario() != null ? t.getVeterinario().getNombreCompleto() : "");
        });

        colHistServicios.setCellValueFactory(cell -> {
            Turno t = cell.getValue().getTurno();
            if (t == null)
                return new SimpleStringProperty("");
            String servicios = t.getDetalles().stream()
                    .map(DetalleServicio::toString)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(servicios);
        });
    }

    private void cargarMascotas() {
        List<Mascota> mascotas = clienteService.listarMascotasActivas();
        cbMascotas.setItems(FXCollections.observableArrayList(mascotas));
    }

    public void seleccionarMascota(Mascota mascota) {
        if (mascota == null) {
            return;
        }
        Mascota match = cbMascotas.getItems().stream()
                .filter(m -> m.getNroFicha() != null && m.getNroFicha().equals(mascota.getNroFicha()))
                .findFirst()
                .orElse(null);

        if (match != null) {
            cbMascotas.setValue(match);
        } else {
            cbMascotas.getItems().add(mascota);
            cbMascotas.setValue(mascota);
        }
        handleSeleccionMascota();
    }

    @FXML
    public void handleSeleccionMascota() {
        Mascota m = cbMascotas.getValue();
        if (m != null) {
            lblInfoMascota.setText("Mascota: " + m.getNombre() + " (" + m.getEspecie().getDescripcion() + ", " +
                    m.getRaza() + ") | Edad: " + m.calcularEdad() + " años | Dueño: " +
                    (m.getCliente() != null ? m.getCliente().getNombreCompleto() : "N/D"));

            cargarHistorial(m.getNroFicha());
        } else {
            lblInfoMascota.setText("Seleccione una mascota para consultar su historial clínico completo.");
            tblHistorial.setItems(FXCollections.observableArrayList());
            limpiarDetalle();
        }
    }

    private void cargarHistorial(Long nroFicha) {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();

        List<HistorialMedico> lista = historialService.obtenerHistorialFiltrado(nroFicha, desde, hasta, null);
        tblHistorial.setItems(FXCollections.observableArrayList(lista));
        limpiarDetalle();
    }

    @FXML
    public void handleFiltrar() {
        Mascota m = cbMascotas.getValue();
        if (m != null) {
            cargarHistorial(m.getNroFicha());
        }
    }

    @FXML
    public void handleLimpiarFiltros() {
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        Mascota m = cbMascotas.getValue();
        if (m != null) {
            cargarHistorial(m.getNroFicha());
        }
    }

    private void mostrarDetalleRegistro(HistorialMedico h) {
        if (h != null) {
            txtDiagnostico.setText(h.getDiagnostico() != null ? h.getDiagnostico() : "Sin diagnóstico registrado.");
            txtTratamiento.setText(h.getTratamiento() != null ? h.getTratamiento() : "Sin tratamiento registrado.");
            txtObservaciones.setText(h.getObservaciones() != null ? h.getObservaciones() : "");
        } else {
            limpiarDetalle();
        }
    }

    private void limpiarDetalle() {
        txtDiagnostico.setText("");
        txtDiagnostico.setPromptText("Seleccione una atención para ver el diagnóstico.");
        txtTratamiento.setText("");
        txtTratamiento.setPromptText("Seleccione una atención para ver el tratamiento.");
        txtObservaciones.setText("");
        txtObservaciones.setPromptText("Aquí aparecerán observaciones y vacunas aplicadas.");
    }
}
