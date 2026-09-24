package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.exception.CancelacionInvalidaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.model.TipoEstado;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.service.ClienteService;
import ar.edu.unam.poo.service.ServicioService;
import ar.edu.unam.poo.service.TurnoService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class TurnosController implements Initializable {

    @FXML
    private DatePicker dpFechaTurnos;
    @FXML
    private Label lblResumenFecha;
    @FXML
    private Label lblCantidadTurnos;

    @FXML
    private TableView<Turno> tblTurnos;
    @FXML
    private TableColumn<Turno, String> colTurnoHora;
    @FXML
    private TableColumn<Turno, String> colTurnoMascota;
    @FXML
    private TableColumn<Turno, String> colTurnoCliente;
    @FXML
    private TableColumn<Turno, String> colTurnoVeterinario;
    @FXML
    private TableColumn<Turno, String> colTurnoServicios;
    @FXML
    private TableColumn<Turno, String> colTurnoDuracion;
    @FXML
    private TableColumn<Turno, String> colTurnoPrecio;
    @FXML
    private TableColumn<Turno, Void> colTurnoEstado;

    @FXML
    private Button btnConfirmar;
    @FXML
    private Button btnAtender;
    @FXML
    private Button btnCancelar;

    private final TurnoService turnoService = new TurnoService();
    private final ClienteService clienteService = new ClienteService();
    private final VeterinarioService veterinarioService = new VeterinarioService();
    private final ServicioService servicioService = new ServicioService();

    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dpFechaTurnos.setValue(LocalDate.now());
        configurarTabla();
        cargarTurnos();

        tblTurnos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, turno) -> {
            actualizarEstadoBotones(turno);
        });
    }

    private void configurarTabla() {
        colTurnoHora
                .setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFechaHora().format(timeFmt)));

        colTurnoMascota.setCellValueFactory(cell -> {
            Mascota m = cell.getValue().getMascota();
            return new SimpleStringProperty(
                    m != null ? m.getNombre() + " (" + m.getEspecie().getDescripcion() + ")" : "");
        });

        colTurnoCliente.setCellValueFactory(cell -> {
            Mascota m = cell.getValue().getMascota();
            return new SimpleStringProperty(
                    (m != null && m.getCliente() != null) ? m.getCliente().getNombreCompleto() : "");
        });

        colTurnoVeterinario.setCellValueFactory(cell -> {
            Veterinario v = cell.getValue().getVeterinario();
            return new SimpleStringProperty(v != null ? v.getNombreCompleto() : "");
        });

        colTurnoServicios.setCellValueFactory(cell -> {
            String nombres = cell.getValue().getDetalles().stream()
                    .map(DetalleServicio::toString)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(nombres);
        });

        colTurnoDuracion
                .setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDuracionTotal() + " min"));

        colTurnoPrecio.setCellValueFactory(cell -> new SimpleStringProperty("$" + cell.getValue().getPrecioTotal()));

        colTurnoEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Turno t = getTableRow().getItem();
                    Label badge = new Label(t.getEstado().getEtiqueta());
                    badge.getStyleClass().add("badge");
                    switch (t.getEstado()) {
                        case PENDIENTE -> badge.getStyleClass().add("badge-pendiente");
                        case CONFIRMADO -> badge.getStyleClass().add("badge-confirmado");
                        case ATENDIDO -> badge.getStyleClass().add("badge-atendido");
                        case CANCELADO -> badge.getStyleClass().add("badge-cancelado");
                    }
                    setGraphic(badge);
                }
            }
        });
    }

    private void actualizarEstadoBotones(Turno turno) {
        if (turno == null) {
            btnConfirmar.setDisable(true);
            btnAtender.setDisable(true);
            btnCancelar.setDisable(true);
            return;
        }

        btnConfirmar.setDisable(turno.getEstado() != TipoEstado.PENDIENTE);
        btnAtender.setDisable(turno.getEstado() != TipoEstado.CONFIRMADO);
        btnCancelar.setDisable(turno.getEstado() == TipoEstado.CANCELADO || turno.getEstado() == TipoEstado.ATENDIDO);
    }

    public void cargarTurnos() {
        LocalDate fecha = dpFechaTurnos.getValue();
        if (fecha == null)
            fecha = LocalDate.now();

        List<Turno> turnos = turnoService.listarTurnosPorFecha(fecha);
        tblTurnos.setItems(FXCollections.observableArrayList(turnos));

        lblResumenFecha.setText("Turnos para el " + fecha.format(dateFmt));
        lblCantidadTurnos.setText(turnos.size() + " turno(s)");
        actualizarEstadoBotones(null);
    }

    @FXML
    public void handleCambioFecha() {
        cargarTurnos();
    }

    @FXML
    public void handleHoy() {
        dpFechaTurnos.setValue(LocalDate.now());
        cargarTurnos();
    }

    @FXML
    public void handleRefrescar() {
        cargarTurnos();
    }

    @FXML
    public void handleConfirmarTurno() {
        Turno t = tblTurnos.getSelectionModel().getSelectedItem();
        if (t == null)
            return;

        try {
            turnoService.confirmarTurno(t.getId());
            cargarTurnos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Turno Confirmado", "El turno ha sido confirmado.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void handleAtenderTurno() {
        Turno t = tblTurnos.getSelectionModel().getSelectedItem();
        if (t == null)
            return;

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Atender Turno #" + t.getId());
        dialog.setHeaderText("Registrar informe clínico para " + t.getMascota().getNombre());

        ButtonType btnFinalizar = new ButtonType("Finalizar Atención", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnFinalizar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextArea txtDiag = new TextArea();
        txtDiag.setPromptText("Diagnóstico médico del paciente...");
        txtDiag.setPrefRowCount(3);

        TextArea txtTrat = new TextArea();
        txtTrat.setPromptText("Tratamiento, medicamentos o indicaciones...");
        txtTrat.setPrefRowCount(3);

        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observaciones generales o dosis aplicadas...");
        txtObs.setPrefRowCount(2);

        grid.add(new Label("Diagnóstico:"), 0, 0);
        grid.add(txtDiag, 1, 0);
        grid.add(new Label("Tratamiento:"), 0, 1);
        grid.add(txtTrat, 1, 1);
        grid.add(new Label("Observaciones:"), 0, 2);
        grid.add(txtObs, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnFinalizar) {
                return new String[] { txtDiag.getText(), txtTrat.getText(), txtObs.getText() };
            }
            return null;
        });

        Optional<String[]> res = dialog.showAndWait();
        res.ifPresent(datos -> {
            try {
                turnoService.atenderTurno(t.getId(), datos[0], datos[1], datos[2]);
                cargarTurnos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Atención Registrada",
                        "El turno ha sido marcado como ATENDIDO e incorporado al Historial Médico.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleCancelarTurno() {
        Turno t = tblTurnos.getSelectionModel().getSelectedItem();
        if (t == null)
            return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Está seguro de cancelar el turno de " + t.getMascota().getNombre() + "?\n" +
                        "Recuerde que debe realizarse con más de 24 horas de antelación.",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Cancelación");
        confirm.setHeaderText(null);

        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.YES) {
            try {
                turnoService.cancelarTurno(t.getId());
                cargarTurnos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Turno Cancelado",
                        "El turno fue CANCELADO y el horario quedó disponible.");
            } catch (CancelacionInvalidaException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cancelación Rechazada", e.getMessage());
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    public void handleNuevoTurno() {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Programar Nuevo Turno");
        dialog.setHeaderText("Complete los datos para agendar el turno veterinario");

        ButtonType btnAgendar = new ButtonType("Agendar Turno", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAgendar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15, 20, 15, 20));

        // Mascotas activas
        List<Mascota> mascotas = clienteService.listarMascotasActivas();
        ComboBox<Mascota> cbMascota = new ComboBox<>(FXCollections.observableArrayList(mascotas));
        cbMascota.setPromptText("Seleccione mascota...");
        cbMascota.setPrefWidth(320);

        // Veterinarios
        List<Veterinario> todosVeterinarios = veterinarioService.listarVeterinarios();
        ComboBox<Veterinario> cbVet = new ComboBox<>(FXCollections.observableArrayList(todosVeterinarios));
        cbVet.setPromptText("Seleccione veterinario...");
        cbVet.setPrefWidth(320);

        Label lblInfoVet = new Label("Seleccione servicios para ver veterinarios habilitados.");
        lblInfoVet.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        VBox boxVetWrapper = new VBox(4, cbVet, lblInfoVet);

        // Fecha y Hora
        DatePicker dpFecha = new DatePicker(LocalDate.now());
        ComboBox<String> cbHora = new ComboBox<>();
        for (int h = 8; h <= 19; h++) {
            cbHora.getItems().add(String.format("%02d:00", h));
            cbHora.getItems().add(String.format("%02d:30", h));
        }
        cbHora.setValue("10:00");

        // Servicios seleccionables
        List<Servicio> todosServicios = servicioService.listarServicios();
        VBox boxServicios = new VBox(6);
        List<CheckBox> checkBoxes = new ArrayList<>();
        Label lblTotalesEstimados = new Label("Duración estimada: 0 min | Total: $0.00");
        lblTotalesEstimados.setStyle("-fx-font-weight: bold; -fx-text-fill: #0d9488;");

        Runnable actualizarFiltroVeterinarios = () -> {
            int dur = 0;
            BigDecimal precio = BigDecimal.ZERO;
            List<Servicio> seleccionados = new ArrayList<>();
            for (CheckBox chk : checkBoxes) {
                if (chk.isSelected()) {
                    Servicio serv = (Servicio) chk.getUserData();
                    seleccionados.add(serv);
                    dur += serv.getDuracion();
                    precio = precio.add(serv.getPrecio());
                }
            }
            lblTotalesEstimados.setText("Duración estimada: " + dur + " min | Total: $" + precio);

            List<Veterinario> habilitados = todosVeterinarios.stream()
                    .filter(v -> v.brindaTodosLosServicios(seleccionados))
                    .toList();

            Veterinario actual = cbVet.getValue();
            cbVet.setItems(FXCollections.observableArrayList(habilitados));

            if (actual != null && habilitados.contains(actual)) {
                cbVet.setValue(actual);
            } else {
                cbVet.setValue(null);
            }

            if (seleccionados.isEmpty()) {
                lblInfoVet.setText("Mostrando todos los veterinarios activos.");
                lblInfoVet.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
            } else if (habilitados.isEmpty()) {
                lblInfoVet.setText("⚠️ Ningún profesional brinda la combinación de servicios seleccionada.");
                lblInfoVet.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: bold;");
            } else {
                lblInfoVet.setText("Veterinarios habilitados para estos servicios: " + habilitados.size());
                lblInfoVet.setStyle("-fx-font-size: 11px; -fx-text-fill: #0d9488;");
            }
        };

        for (Servicio s : todosServicios) {
            CheckBox cb = new CheckBox(s.getNombre() + " ($" + s.getPrecio() + ", " + s.getDuracion() + " min)");
            cb.setUserData(s);
            cb.setOnAction(e -> actualizarFiltroVeterinarios.run());
            checkBoxes.add(cb);
            boxServicios.getChildren().add(cb);
        }

        actualizarFiltroVeterinarios.run();

        grid.add(new Label("Mascota:"), 0, 0);
        grid.add(cbMascota, 1, 0);
        grid.add(new Label("Servicios Requeridos:"), 0, 1);
        grid.add(new ScrollPane(boxServicios), 1, 1);
        grid.add(new Label("Resumen Servicios:"), 0, 2);
        grid.add(lblTotalesEstimados, 1, 2);
        grid.add(new Label("Veterinario Habilitado:"), 0, 3);
        grid.add(boxVetWrapper, 1, 3);
        grid.add(new Label("Fecha:"), 0, 4);
        grid.add(dpFecha, 1, 4);
        grid.add(new Label("Hora:"), 0, 5);
        grid.add(cbHora, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnAgendar) {
                try {
                    Mascota masc = cbMascota.getValue();
                    Veterinario vet = cbVet.getValue();
                    LocalDate f = dpFecha.getValue();
                    String h = cbHora.getValue();

                    List<Servicio> seleccionados = new ArrayList<>();
                    for (CheckBox chk : checkBoxes) {
                        if (chk.isSelected()) {
                            seleccionados.add((Servicio) chk.getUserData());
                        }
                    }

                    if (masc == null || f == null || h == null) {
                        throw new ReglaNegocioException("Debe completar los datos de mascota, fecha y hora.");
                    }

                    if (seleccionados.isEmpty()) {
                        throw new ReglaNegocioException("Debe seleccionar al menos un servicio para agendar el turno.");
                    }

                    if (vet == null) {
                        throw new ReglaNegocioException("Debe seleccionar un profesional habilitado para los servicios elegidos.");
                    }

                    String[] partes = h.split(":");
                    LocalDateTime fechaHora = f.atTime(Integer.parseInt(partes[0]), Integer.parseInt(partes[1]));

                    turnoService.agendarTurno(masc.getNroFicha(), vet.getId(), fechaHora, seleccionados);
                    return true;
                } catch (ReglaNegocioException | NumberFormatException ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error al Agendar Turno", ex.getMessage());
                    return false;
                }
            }
            return false;
        });

        Optional<Boolean> guardado = dialog.showAndWait();
        if (guardado.orElse(false)) {
            cargarTurnos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Turno Agendado", "El turno ha sido agendado exitosamente.");
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
