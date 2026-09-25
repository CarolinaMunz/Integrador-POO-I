package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.HistorialMedico;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.service.ClienteService;
import ar.edu.unam.poo.service.HistorialService;
import ar.edu.unam.poo.util.JpaUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class HistorialController implements Initializable {

    @FXML
    private TextField txtBuscarCliente;
    @FXML
    private ComboBox<Cliente> cbClientes;
    @FXML
    private ComboBox<Mascota> cbMascotas;

    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;
    @FXML
    private Label lblInfoMascota;
    @FXML
    private Label lblCantidadAtenciones;

    @FXML
    private TableView<HistorialMedico> tblHistorial;
    @FXML
    private TableColumn<HistorialMedico, String> colHistFecha;
    @FXML
    private TableColumn<HistorialMedico, String> colHistVeterinario;
    @FXML
    private TableColumn<HistorialMedico, String> colHistServicios;

    // Panel de Detalle del Turno
    @FXML
    private Label lblDetalleTurnoId;
    @FXML
    private Label lblDetalleFechaHora;
    @FXML
    private Label lblDetalleVeterinario;
    @FXML
    private Label lblDetalleMascota;
    @FXML
    private Label lblDetalleCliente;
    @FXML
    private Label lblDetalleDuracionPrecio;
    @FXML
    private Label lblDetalleEstado;
    @FXML
    private Label lblDetalleServiciosLista;

    // Panel de Detalle Clínico
    @FXML
    private TextArea txtDiagnostico;
    @FXML
    private TextArea txtTratamiento;
    @FXML
    private TextArea txtObservaciones;

    private final HistorialService historialService = new HistorialService();
    private final ClienteService clienteService = new ClienteService();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private List<Cliente> listaTodosClientes = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTabla();
        configurarConverters();
        cargarClientes();

        tblHistorial.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, hist) -> {
            mostrarDetalleRegistro(hist);
        });

        tblHistorial.setRowFactory(tv -> {
            TableRow<HistorialMedico> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    mostrarDetalleRegistro(row.getItem());
                }
            });
            return row;
        });

        limpiarDetalle();
    }

    private void configurarTabla() {
        colHistFecha.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getFechaAtencion() != null
                        ? cell.getValue().getFechaAtencion().format(dtf) : "-"));

        colHistVeterinario.setCellValueFactory(cell -> {
            Turno t = cell.getValue().getTurno();
            return new SimpleStringProperty(
                    t != null && t.getVeterinario() != null ? t.getVeterinario().getNombreCompleto() : "N/D");
        });

        colHistServicios.setCellValueFactory(cell -> {
            Turno t = cell.getValue().getTurno();
            if (t == null) return new SimpleStringProperty("-");
            String servicios = t.getDetalles().stream()
                    .map(DetalleServicio::toString)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(servicios);
        });
    }

    private void configurarConverters() {
        cbClientes.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c != null ? c.getNombreCompleto() + " (DNI: " + c.getDni() + ")" : "";
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });

        cbMascotas.setConverter(new StringConverter<>() {
            @Override
            public String toString(Mascota m) {
                if (m == null) return "";
                String especie = m.getEspecie() != null ? m.getEspecie().getDescripcion() : "";
                String raza = (m.getRaza() != null && !m.getRaza().isBlank()) ? ", " + m.getRaza() : "";
                return m.getNombre() + " (" + especie + raza + ")";
            }

            @Override
            public Mascota fromString(String string) {
                return null;
            }
        });
    }

    private void cargarClientes() {
        listaTodosClientes = clienteService.listarClientes();
        cbClientes.setItems(FXCollections.observableArrayList(listaTodosClientes));
    }

    @FXML
    public void handleBuscarCliente() {
        String filtro = txtBuscarCliente.getText() == null ? "" : txtBuscarCliente.getText().trim().toLowerCase();
        List<Cliente> filtrados = listaTodosClientes.stream()
                .filter(c -> (c.getDni() != null && c.getDni().toLowerCase().contains(filtro))
                        || c.getNombreCompleto().toLowerCase().contains(filtro))
                .toList();

        cbClientes.setItems(FXCollections.observableArrayList(filtrados));

        if (!filtrados.isEmpty() && !filtro.isEmpty()) {
            Optional<Cliente> exacto = filtrados.stream()
                    .filter(c -> c.getDni() != null && c.getDni().trim().equalsIgnoreCase(filtro))
                    .findFirst();
            if (exacto.isPresent()) {
                cbClientes.setValue(exacto.get());
                handleSeleccionCliente();
            } else if (filtrados.size() == 1) {
                cbClientes.setValue(filtrados.get(0));
                handleSeleccionCliente();
            }
        }
    }

    @FXML
    public void handleSeleccionCliente() {
        Cliente cli = cbClientes.getValue();
        if (cli == null) {
            cbMascotas.getItems().clear();
            cbMascotas.setDisable(true);
            cbMascotas.setPromptText("Primero seleccione cliente...");
            lblInfoMascota.setText("Seleccione un cliente y su mascota para consultar el historial clínico completo.");
            tblHistorial.setItems(FXCollections.observableArrayList());
            lblCantidadAtenciones.setText("0 registros");
            limpiarDetalle();
            return;
        }

        List<Mascota> mascotasCli = clienteService.listarMascotasPorCliente(cli.getId());
        cbMascotas.setItems(FXCollections.observableArrayList(mascotasCli));

        if (mascotasCli.isEmpty()) {
            cbMascotas.setDisable(true);
            cbMascotas.setPromptText("Sin mascotas registradas");
            lblInfoMascota.setText("⚠️ El cliente " + cli.getNombreCompleto() + " no posee mascotas registradas.");
            tblHistorial.setItems(FXCollections.observableArrayList());
            lblCantidadAtenciones.setText("0 registros");
            limpiarDetalle();
        } else {
            cbMascotas.setDisable(false);
            cbMascotas.setPromptText("Seleccione una mascota...");
            cbMascotas.setValue(mascotasCli.get(0));
            handleSeleccionMascota();
        }
    }

    @FXML
    public void handleSeleccionMascota() {
        Mascota m = cbMascotas.getValue();
        if (m != null) {
            String duenoStr = (m.getCliente() != null ? m.getCliente().getNombreCompleto() : "N/D");
            String telStr = (m.getCliente() != null && m.getCliente().getTelefono() != null ? " | Tel: " + m.getCliente().getTelefono() : "");
            lblInfoMascota.setText("🐾 Mascota: " + m.getNombre() + " (" + m.getEspecie().getDescripcion() + ", " +
                    m.getRaza() + ") | Edad: " + m.calcularEdad() + " años | Dueño: " + duenoStr + telStr);

            cargarHistorial(m.getNroFicha());
        } else {
            lblInfoMascota.setText("Seleccione una mascota para consultar su historial clínico completo.");
            tblHistorial.setItems(FXCollections.observableArrayList());
            lblCantidadAtenciones.setText("0 registros");
            limpiarDetalle();
        }
    }

    public void seleccionarMascota(Mascota mascota) {
        if (mascota == null) return;

        // 1. Cargar clientes si la lista estuviera vacía
        if (listaTodosClientes.isEmpty()) {
            cargarClientes();
        }

        // 2. Seleccionar el dueño en cbClientes
        if (mascota.getCliente() != null) {
            Long cliId = mascota.getCliente().getId();
            Cliente matchingCliente = listaTodosClientes.stream()
                    .filter(c -> c.getId().equals(cliId))
                    .findFirst()
                    .orElse(mascota.getCliente());

            cbClientes.setValue(matchingCliente);

            // 3. Cargar mascotas del cliente
            List<Mascota> mascotasCli = clienteService.listarMascotasPorCliente(cliId);
            cbMascotas.setItems(FXCollections.observableArrayList(mascotasCli));
            cbMascotas.setDisable(false);

            // 4. Seleccionar la mascota específica
            Mascota matchMasc = mascotasCli.stream()
                    .filter(m -> m.getNroFicha().equals(mascota.getNroFicha()))
                    .findFirst()
                    .orElse(mascota);

            cbMascotas.setValue(matchMasc);
            handleSeleccionMascota();
        }
    }

    private void cargarHistorial(Long nroFicha) {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();

        List<HistorialMedico> lista = historialService.obtenerHistorialFiltrado(nroFicha, desde, hasta, null);
        tblHistorial.getSelectionModel().clearSelection();
        tblHistorial.setItems(FXCollections.observableArrayList(lista));
        lblCantidadAtenciones.setText(lista.size() + " atención(es) registrada(s)");

        if (!lista.isEmpty()) {
            tblHistorial.getSelectionModel().select(0);
            mostrarDetalleRegistro(lista.get(0));
        } else {
            limpiarDetalle();
        }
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

    @FXML
    public void handleRefrescar() {
        try {
            if (JpaUtil.getEntityManagerFactory().getCache() != null) {
                JpaUtil.getEntityManagerFactory().getCache().evictAll();
            }
        } catch (Exception ignored) {
        }
        cargarClientes();
        Mascota m = cbMascotas.getValue();
        if (m != null) {
            cargarHistorial(m.getNroFicha());
        }
    }

    private void mostrarDetalleRegistro(HistorialMedico h) {
        if (h != null) {
            Turno t = h.getTurno();

            // 1. Datos del Turno Registrado
            if (t != null) {
                lblDetalleTurnoId.setText("Turno #" + t.getId() + " (Registro Historial #" + h.getId() + ")");
                lblDetalleFechaHora.setText(t.getFechaHora() != null ? t.getFechaHora().format(dtf) : "-");

                Veterinario vet = t.getVeterinario();
                if (vet != null) {
                    String esp = vet.getEspecialidades() != null && !vet.getEspecialidades().isEmpty()
                            ? " (" + vet.getEspecialidades().stream().map(Enum::name).collect(Collectors.joining(", ")) + ")" : "";
                    lblDetalleVeterinario.setText("Dr. " + vet.getNombreCompleto() + " - Matrícula: " + vet.getMatricula() + esp);
                } else {
                    lblDetalleVeterinario.setText("N/D");
                }

                Mascota m = t.getMascota();
                if (m != null) {
                    lblDetalleMascota.setText(m.getNombre() + " (" + m.getEspecie().getDescripcion() + ", " + m.getRaza() + ")");
                    Cliente cli = m.getCliente();
                    lblDetalleCliente.setText(cli != null ? cli.getNombreCompleto() + " (DNI: " + cli.getDni() + " | Tel: " + cli.getTelefono() + ")" : "N/D");
                } else {
                    lblDetalleMascota.setText("-");
                    lblDetalleCliente.setText("-");
                }

                lblDetalleDuracionPrecio.setText(t.getDuracionTotal() + " min  |  Total: $" + t.getPrecioTotal());
                lblDetalleEstado.setText(t.getEstado() != null ? t.getEstado().getEtiqueta() : "ATENDIDO");

                // Desglose de servicios
                if (t.getDetalles() != null && !t.getDetalles().isEmpty()) {
                    StringBuilder sbServs = new StringBuilder();
                    for (DetalleServicio ds : t.getDetalles()) {
                        sbServs.append("• ").append(ds.toString()).append("\n");
                    }
                    lblDetalleServiciosLista.setText(sbServs.toString().trim());
                } else {
                    lblDetalleServiciosLista.setText("Sin servicios detallados.");
                }
            } else {
                lblDetalleTurnoId.setText("Registro Historial #" + h.getId());
                lblDetalleFechaHora.setText(h.getFechaAtencion() != null ? h.getFechaAtencion().format(dtf) : "-");
                lblDetalleVeterinario.setText("N/D");
                lblDetalleMascota.setText(h.getMascota() != null ? h.getMascota().getNombre() : "-");
                lblDetalleCliente.setText("-");
                lblDetalleDuracionPrecio.setText("-");
                lblDetalleEstado.setText("ATENDIDO");
                lblDetalleServiciosLista.setText("-");
            }

            // 2. Informe Clínico
            txtDiagnostico.setText(h.getDiagnostico() != null && !h.getDiagnostico().isBlank()
                    ? h.getDiagnostico() : "Sin diagnóstico registrado.");
            txtTratamiento.setText(h.getTratamiento() != null && !h.getTratamiento().isBlank()
                    ? h.getTratamiento() : "Sin tratamiento registrado.");
            txtObservaciones.setText(h.getObservaciones() != null && !h.getObservaciones().isBlank()
                    ? h.getObservaciones() : "Sin observaciones registradas.");
        } else {
            limpiarDetalle();
        }
    }

    private void limpiarDetalle() {
        lblDetalleTurnoId.setText("Turno #--");
        lblDetalleFechaHora.setText("-");
        lblDetalleVeterinario.setText("-");
        lblDetalleMascota.setText("-");
        lblDetalleCliente.setText("-");
        lblDetalleDuracionPrecio.setText("-");
        lblDetalleEstado.setText("-");
        lblDetalleServiciosLista.setText("Seleccione una atención médica en la tabla para ver el desglose.");

        txtDiagnostico.setText("");
        txtDiagnostico.setPromptText("Seleccione una atención médica para ver el diagnóstico.");
        txtTratamiento.setText("");
        txtTratamiento.setPromptText("Seleccione una atención médica para ver el tratamiento.");
        txtObservaciones.setText("");
        txtObservaciones.setPromptText("Aquí aparecerán observaciones y vacunas aplicadas.");
    }
}
