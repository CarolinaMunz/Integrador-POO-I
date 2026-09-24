package ar.edu.unam.poo.controller;

import ar.edu.unam.poo.exception.CancelacionInvalidaException;
import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.DetalleServicio;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.model.Servicio;
import ar.edu.unam.poo.model.TipoEstado;
import ar.edu.unam.poo.model.TipoVacuna;
import ar.edu.unam.poo.model.Turno;
import ar.edu.unam.poo.model.Vacunacion;
import ar.edu.unam.poo.model.Veterinario;
import ar.edu.unam.poo.service.ClienteService;
import ar.edu.unam.poo.service.ServicioService;
import ar.edu.unam.poo.service.TurnoService;
import ar.edu.unam.poo.service.VeterinarioService;
import ar.edu.unam.poo.util.JpaUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class TurnosController implements Initializable {

    @FXML
    private Label lblMesAnio;
    @FXML
    private Label lblResumenMes;
    @FXML
    private GridPane gridCalendario;

    @FXML
    private Label lblResumenFecha;
    @FXML
    private Label lblCantidadTurnos;
    @FXML
    private TabPane tabPaneTurnos;
    @FXML
    private VBox vboxHorarios;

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
    private final DateTimeFormatter dateTimeFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private YearMonth mesActual;
    private LocalDate fechaSeleccionada;
    private boolean modoVerTodos = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        mesActual = YearMonth.now();
        fechaSeleccionada = LocalDate.now();

        configurarTabla();

        tblTurnos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, turno) -> {
            actualizarEstadoBotones(turno);
        });

        refrescarTodo();
    }

    private void configurarTabla() {
        colTurnoHora.setCellValueFactory(cell -> {
            Turno t = cell.getValue();
            if (t == null || t.getFechaHora() == null) return new SimpleStringProperty("");
            if (modoVerTodos) {
                return new SimpleStringProperty(t.getFechaHora().format(dateTimeFmt));
            } else {
                return new SimpleStringProperty(t.getFechaHora().format(timeFmt));
            }
        });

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

        colTurnoDuracion.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDuracionTotal() + " min"));

        colTurnoPrecio.setCellValueFactory(cell ->
                new SimpleStringProperty("$" + cell.getValue().getPrecioTotal()));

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

    public void refrescarTodo() {
        renderizarCalendario();
        if (modoVerTodos) {
            cargarTodosLosTurnos();
        } else {
            cargarTurnosPorFecha(fechaSeleccionada);
        }
        if (tblTurnos != null) {
            tblTurnos.refresh();
        }
    }

    private void renderizarCalendario() {
        if (gridCalendario == null) return;
        gridCalendario.getChildren().clear();

        String nombreMes = mesActual.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-ES"));
        nombreMes = Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1);
        lblMesAnio.setText(nombreMes + " " + mesActual.getYear());

        // Obtener turnos del mes para contabilizar y marcar días
        LocalDate inicioMes = mesActual.atDay(1);
        LocalDate finMes = mesActual.atEndOfMonth();
        List<Turno> turnosDelMes = turnoService.listarTurnosPorRango(inicioMes, finMes);

        Map<LocalDate, Long> turnosPorDia = turnosDelMes.stream()
                .filter(t -> t.getEstado() != TipoEstado.CANCELADO)
                .collect(Collectors.groupingBy(t -> t.getFechaHora().toLocalDate(), Collectors.counting()));

        int totalTurnosMes = turnosDelMes.size();
        lblResumenMes.setText(totalTurnosMes + " turno(s) en " + nombreMes);

        // Encabezados de días de la semana (Lunes a Domingo)
        String[] diasSemana = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
        for (int i = 0; i < 7; i++) {
            Label lblDia = new Label(diasSemana[i]);
            lblDia.getStyleClass().add("calendar-day-header");
            lblDia.setMaxWidth(Double.MAX_VALUE);
            lblDia.setAlignment(Pos.CENTER);
            gridCalendario.add(lblDia, i, 0);
        }

        // Determinar primer día de la semana (1 = Lunes, 7 = Domingo)
        int diaSemanaInicio = inicioMes.getDayOfWeek().getValue(); // 1 (Mon) to 7 (Sun)
        int columna = diaSemanaInicio - 1;
        int fila = 1;

        LocalDate hoy = LocalDate.now();

        for (int dia = 1; dia <= mesActual.lengthOfMonth(); dia++) {
            LocalDate fechaDia = mesActual.atDay(dia);
            long cantTurnos = turnosPorDia.getOrDefault(fechaDia, 0L);

            VBox btnContent = new VBox(2);
            btnContent.setAlignment(Pos.CENTER);

            Label lblNum = new Label(String.valueOf(dia));
            lblNum.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            btnContent.getChildren().add(lblNum);

            if (cantTurnos > 0) {
                Label lblCant = new Label(cantTurnos + (cantTurnos == 1 ? " turno" : " turnos"));
                lblCant.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");
                btnContent.getChildren().add(lblCant);
            }

            Button btnDia = new Button();
            btnDia.setGraphic(btnContent);
            btnDia.getStyleClass().add("calendar-day-btn");
            btnDia.setMaxWidth(Double.MAX_VALUE);
            btnDia.setPrefHeight(48);

            if (cantTurnos > 0) {
                btnDia.getStyleClass().add("has-turnos");
            }
            if (fechaDia.equals(hoy)) {
                btnDia.getStyleClass().add("today");
            }
            if (!modoVerTodos && fechaDia.equals(fechaSeleccionada)) {
                btnDia.getStyleClass().add("selected");
            }

            final LocalDate fechaFinal = fechaDia;
            btnDia.setOnAction(e -> {
                modoVerTodos = false;
                fechaSeleccionada = fechaFinal;
                refrescarTodo();
            });

            gridCalendario.add(btnDia, columna, fila);

            columna++;
            if (columna > 6) {
                columna = 0;
                fila++;
            }
        }
    }

    private void cargarTurnosPorFecha(LocalDate fecha) {
        if (fecha == null) fecha = LocalDate.now();
        modoVerTodos = false;

        List<Turno> turnos = turnoService.listarTurnosPorFecha(fecha);
        tblTurnos.setItems(FXCollections.observableArrayList(turnos));
        tblTurnos.refresh();

        lblResumenFecha.setText("Turnos para el " + fecha.format(dateFmt));
        lblCantidadTurnos.setText(turnos.size() + " turno(s)");
        actualizarEstadoBotones(null);

        renderizarDisponibilidadHoraria(fecha, turnos);
    }

    private void cargarTodosLosTurnos() {
        modoVerTodos = true;
        List<Turno> todos = turnoService.listarTodosLosTurnos();
        tblTurnos.setItems(FXCollections.observableArrayList(todos));
        tblTurnos.refresh();

        lblResumenFecha.setText("📋 Todos los Turnos Registrados (Sin filtro de fecha)");
        lblCantidadTurnos.setText(todos.size() + " turno(s) en total");
        actualizarEstadoBotones(null);

        renderizarDisponibilidadGeneral(todos);
    }

    private void renderizarDisponibilidadHoraria(LocalDate fecha, List<Turno> turnosDelDia) {
        if (vboxHorarios == null) return;
        vboxHorarios.getChildren().clear();

        Label lblTitulo = new Label("Horarios de Atención para el " + fecha.format(dateFmt) + ":");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e293b; -fx-padding: 0 0 6 0;");
        vboxHorarios.getChildren().add(lblTitulo);

        // Intervalos de 30 min de 08:00 a 19:30
        for (int hora = 8; hora <= 19; hora++) {
            for (int min = 0; min < 60; min += 30) {
                LocalTime slotTime = LocalTime.of(hora, min);
                String horaStr = String.format("%02d:%02d", hora, min);

                // Buscar turnos que coincidan con este horario
                List<Turno> turnosEnSlot = turnosDelDia.stream()
                        .filter(t -> t.getFechaHora().toLocalTime().getHour() == slotTime.getHour()
                                && t.getFechaHora().toLocalTime().getMinute() == slotTime.getMinute())
                        .toList();

                if (!turnosEnSlot.isEmpty()) {
                    for (Turno t : turnosEnSlot) {
                        HBox card = new HBox(12);
                        card.setAlignment(Pos.CENTER_LEFT);
                        card.getStyleClass().add("slot-card-occupied");
                        card.setStyle("-fx-padding: 8 12; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #cbd5e1; -fx-background-color: #f8fafc;");

                        Label lblHora = new Label("🕒 " + horaStr);
                        lblHora.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a; -fx-min-width: 70;");

                        VBox infoBox = new VBox(2);
                        HBox.setHgrow(infoBox, Priority.ALWAYS);

                        String nombreMascota = t.getMascota() != null ? t.getMascota().getNombre() : "Sin Mascota";
                        String nombreDueno = (t.getMascota() != null && t.getMascota().getCliente() != null)
                                ? t.getMascota().getCliente().getNombreCompleto() : "Sin Dueño";
                        String nombreVet = t.getVeterinario() != null ? t.getVeterinario().getNombreCompleto() : "Sin Profesional";
                        String servs = t.getDetalles().stream().map(DetalleServicio::toString).collect(Collectors.joining(", "));

                        Label lblDetalle = new Label("🐾 " + nombreMascota + " (" + nombreDueno + ") — 👨‍⚕️ " + nombreVet);
                        lblDetalle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");

                        Label lblServicios = new Label("Servicios: " + servs + " (" + t.getDuracionTotal() + " min | $" + t.getPrecioTotal() + ")");
                        lblServicios.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

                        infoBox.getChildren().addAll(lblDetalle, lblServicios);

                        Label badge = new Label(t.getEstado().getEtiqueta());
                        badge.getStyleClass().addAll("badge");
                        switch (t.getEstado()) {
                            case PENDIENTE -> badge.getStyleClass().add("badge-pendiente");
                            case CONFIRMADO -> badge.getStyleClass().add("badge-confirmado");
                            case ATENDIDO -> badge.getStyleClass().add("badge-atendido");
                            case CANCELADO -> badge.getStyleClass().add("badge-cancelado");
                        }

                        Button btnVer = new Button("Ver en Tabla");
                        btnVer.getStyleClass().add("btn-secondary");
                        btnVer.setStyle("-fx-font-size: 11px; -fx-padding: 4 8;");
                        btnVer.setOnAction(e -> {
                            tabPaneTurnos.getSelectionModel().select(0);
                            tblTurnos.getSelectionModel().select(t);
                            tblTurnos.scrollTo(t);
                        });

                        card.getChildren().addAll(lblHora, infoBox, badge, btnVer);
                        vboxHorarios.getChildren().add(card);
                    }
                } else {
                    // Slot disponible
                    HBox card = new HBox(12);
                    card.setAlignment(Pos.CENTER_LEFT);
                    card.getStyleClass().add("slot-card-available");
                    card.setStyle("-fx-padding: 6 12; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #d1fae5; -fx-background-color: #f0fdf4;");

                    Label lblHora = new Label("🕒 " + horaStr);
                    lblHora.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #065f46; -fx-min-width: 70;");

                    Label lblDisp = new Label("🟢 Horario Disponible");
                    lblDisp.setStyle("-fx-text-fill: #059669; -fx-font-weight: bold; -fx-font-size: 12px;");
                    HBox.setHgrow(lblDisp, Priority.ALWAYS);

                    Button btnAgendarSlot = new Button("+ Agendar a las " + horaStr);
                    btnAgendarSlot.getStyleClass().add("btn-primary");
                    btnAgendarSlot.setStyle("-fx-font-size: 11px; -fx-padding: 4 10;");
                    btnAgendarSlot.setOnAction(e -> handleNuevoTurnoConParametros(fecha, horaStr));

                    card.getChildren().addAll(lblHora, lblDisp, btnAgendarSlot);
                    vboxHorarios.getChildren().add(card);
                }
            }
        }
    }

    private void renderizarDisponibilidadGeneral(List<Turno> todos) {
        if (vboxHorarios == null) return;
        vboxHorarios.getChildren().clear();

        Label lblInfo = new Label("💡 Estás viendo el listado global de todos los turnos registrados (" + todos.size() + " en total).\n" +
                "Para consultar la grilla horaria por intervalos de 30 min y ver espacios libres, selecciona un día específico en el calendario de la izquierda.");
        lblInfo.setWrapText(true);
        lblInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-padding: 10; -fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 6; -fx-border-radius: 6;");

        vboxHorarios.getChildren().add(lblInfo);
    }

    @FXML
    public void handleMesAnterior() {
        mesActual = mesActual.minusMonths(1);
        refrescarTodo();
    }

    @FXML
    public void handleMesSiguiente() {
        mesActual = mesActual.plusMonths(1);
        refrescarTodo();
    }

    @FXML
    public void handleHoy() {
        modoVerTodos = false;
        mesActual = YearMonth.now();
        fechaSeleccionada = LocalDate.now();
        refrescarTodo();
    }

    @FXML
    public void handleVerTodos() {
        modoVerTodos = true;
        cargarTodosLosTurnos();
        renderizarCalendario();
    }

    @FXML
    public void handleRefrescar() {
        try {
            if (JpaUtil.getEntityManagerFactory().getCache() != null) {
                JpaUtil.getEntityManagerFactory().getCache().evictAll();
            }
        } catch (Exception ignored) {
        }
        refrescarTodo();
    }

    @FXML
    public void handleConfirmarTurno() {
        Turno t = tblTurnos.getSelectionModel().getSelectedItem();
        if (t == null) return;

        try {
            turnoService.confirmarTurno(t.getId());
            refrescarTodo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Turno Confirmado", "El turno ha sido confirmado.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void handleAtenderTurno() {
        Turno t = tblTurnos.getSelectionModel().getSelectedItem();
        if (t == null) return;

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
                return new String[]{txtDiag.getText(), txtTrat.getText(), txtObs.getText()};
            }
            return null;
        });

        Optional<String[]> res = dialog.showAndWait();
        res.ifPresent(datos -> {
            try {
                turnoService.atenderTurno(t.getId(), datos[0], datos[1], datos[2]);
                refrescarTodo();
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
        if (t == null) return;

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
                refrescarTodo();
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
        handleNuevoTurnoConParametros(null, null, fechaSeleccionada != null ? fechaSeleccionada : LocalDate.now(), "10:00");
    }

    public void handleNuevoTurnoConParametros(LocalDate fechaInicial, String horaInicial) {
        handleNuevoTurnoConParametros(null, null, fechaInicial, horaInicial);
    }

    public void handleNuevoTurnoParaMascotaYVacuna(Mascota preMascota, TipoVacuna preTipoVacuna) {
        handleNuevoTurnoConParametros(preMascota, preTipoVacuna, LocalDate.now(), "10:00");
    }

    public void handleNuevoTurnoConParametros(Mascota preMascota, TipoVacuna preTipoVacuna, LocalDate fechaInicial, String horaInicial) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Programar Nuevo Turno");
        dialog.setHeaderText(preMascota != null
                ? "Agendar turno de revacunación para " + preMascota.getNombre()
                : "Complete los datos para agendar el turno veterinario");

        ButtonType btnAgendar = new ButtonType("Agendar Turno", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAgendar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15, 20, 15, 20));

        // 1. Clientes y Búsqueda por DNI / Nombre
        List<Cliente> todosClientes = clienteService.listarClientes();
        TextField txtBuscarCliente = new TextField();
        txtBuscarCliente.setPromptText("🔍 Buscar por DNI o Nombre...");
        txtBuscarCliente.setPrefWidth(340);

        ComboBox<Cliente> cbCliente = new ComboBox<>(FXCollections.observableArrayList(todosClientes));
        cbCliente.setPromptText("Seleccione un cliente...");
        cbCliente.setPrefWidth(340);
        cbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c != null ? c.getNombreCompleto() + " (DNI: " + c.getDni() + ")" : "";
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });

        txtBuscarCliente.textProperty().addListener((obs, oldV, text) -> {
            String filtro = text == null ? "" : text.trim().toLowerCase();
            List<Cliente> filtrados = todosClientes.stream()
                    .filter(c -> (c.getDni() != null && c.getDni().toLowerCase().contains(filtro))
                            || c.getNombreCompleto().toLowerCase().contains(filtro))
                    .toList();
            cbCliente.setItems(FXCollections.observableArrayList(filtrados));
            if (!filtrados.isEmpty() && !filtro.isEmpty()) {
                Optional<Cliente> exacto = filtrados.stream()
                        .filter(c -> c.getDni() != null && c.getDni().trim().equalsIgnoreCase(filtro))
                        .findFirst();
                if (exacto.isPresent()) {
                    cbCliente.setValue(exacto.get());
                } else if (filtrados.size() == 1) {
                    cbCliente.setValue(filtrados.get(0));
                }
            }
        });

        VBox boxClienteWrapper = new VBox(4, txtBuscarCliente, cbCliente);

        // 2. Mascotas filtradas por el Cliente seleccionado
        ComboBox<Mascota> cbMascota = new ComboBox<>();
        cbMascota.setPromptText("Primero seleccione un cliente...");
        cbMascota.setPrefWidth(340);
        cbMascota.setDisable(true);
        cbMascota.setConverter(new StringConverter<>() {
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

        Label lblInfoMascotas = new Label("Seleccione un cliente para cargar sus mascotas.");
        lblInfoMascotas.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        VBox boxMascotaWrapper = new VBox(4, cbMascota, lblInfoMascotas);

        cbCliente.valueProperty().addListener((obs, oldCli, nuevoCli) -> {
            if (nuevoCli == null) {
                cbMascota.getItems().clear();
                cbMascota.setDisable(true);
                cbMascota.setPromptText("Primero seleccione un cliente...");
                lblInfoMascotas.setText("Seleccione un cliente para cargar sus mascotas.");
                lblInfoMascotas.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
            } else {
                List<Mascota> mascotasCli = clienteService.listarMascotasPorCliente(nuevoCli.getId()).stream()
                        .filter(Mascota::isActivo)
                        .toList();
                cbMascota.setItems(FXCollections.observableArrayList(mascotasCli));
                if (mascotasCli.isEmpty()) {
                    cbMascota.setDisable(true);
                    cbMascota.setPromptText("Sin mascotas activas");
                    lblInfoMascotas.setText("⚠️ Este cliente no tiene mascotas activas registradas.");
                    lblInfoMascotas.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: bold;");
                } else {
                    cbMascota.setDisable(false);
                    cbMascota.setPromptText("Seleccione una mascota...");
                    lblInfoMascotas.setText(mascotasCli.size() + " mascota(s) activa(s) encontrada(s).");
                    lblInfoMascotas.setStyle("-fx-font-size: 11px; -fx-text-fill: #0d9488;");

                    // Si venimos con preMascota, seleccionarla específicamente
                    if (preMascota != null) {
                        for (Mascota m : mascotasCli) {
                            if (m.getNroFicha().equals(preMascota.getNroFicha())) {
                                cbMascota.setValue(m);
                                break;
                            }
                        }
                    }
                    if (cbMascota.getValue() == null) {
                        cbMascota.setValue(mascotasCli.get(0));
                    }
                }
            }
        });

        // Preseleccionar Cliente y Mascota si vienen como parámetros
        if (preMascota != null && preMascota.getCliente() != null) {
            Long cliId = preMascota.getCliente().getId();
            for (Cliente c : todosClientes) {
                if (c.getId().equals(cliId)) {
                    cbCliente.setValue(c);
                    break;
                }
            }
            if (cbCliente.getValue() == null) {
                cbCliente.setValue(preMascota.getCliente());
            }
        }

        // 3. Veterinarios
        List<Veterinario> todosVeterinarios = veterinarioService.listarVeterinarios();
        ComboBox<Veterinario> cbVet = new ComboBox<>(FXCollections.observableArrayList(todosVeterinarios));
        cbVet.setPromptText("Seleccione veterinario...");
        cbVet.setPrefWidth(340);
        cbVet.setConverter(new StringConverter<>() {
            @Override
            public String toString(Veterinario v) {
                return v != null ? v.getNombreCompleto() + " (Mat: " + v.getMatricula() + ")" : "";
            }

            @Override
            public Veterinario fromString(String string) {
                return null;
            }
        });

        Label lblInfoVet = new Label("Seleccione servicios para ver veterinarios habilitados.");
        lblInfoVet.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        VBox boxVetWrapper = new VBox(4, cbVet, lblInfoVet);

        // 4. Fecha y Hora
        DatePicker dpFecha = new DatePicker(fechaInicial != null ? fechaInicial : LocalDate.now());
        dpFecha.setPrefWidth(340);
        ComboBox<String> cbHora = new ComboBox<>();
        cbHora.setPrefWidth(340);
        for (int h = 8; h <= 19; h++) {
            cbHora.getItems().add(String.format("%02d:00", h));
            cbHora.getItems().add(String.format("%02d:30", h));
        }
        cbHora.setValue(horaInicial != null ? horaInicial : "10:00");

        // 5. Servicios seleccionables
        List<Servicio> todosServicios = servicioService.listarServicios();
        VBox boxServicios = new VBox(6);
        boxServicios.setStyle("-fx-padding: 6;");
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
            } else if (!habilitados.isEmpty()) {
                cbVet.setValue(habilitados.get(0));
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

            // Si se pasa un preTipoVacuna, marcar la casilla de la vacuna correspondiente
            if (preTipoVacuna != null && s instanceof Vacunacion vac && vac.getTipoVacuna() != null) {
                if (vac.getTipoVacuna().getId().equals(preTipoVacuna.getId())) {
                    cb.setSelected(true);
                }
            }

            cb.setOnAction(e -> actualizarFiltroVeterinarios.run());
            checkBoxes.add(cb);
            boxServicios.getChildren().add(cb);
        }

        actualizarFiltroVeterinarios.run();

        grid.add(new Label("Cliente (DNI/Nombre):"), 0, 0);
        grid.add(boxClienteWrapper, 1, 0);

        grid.add(new Label("Mascota:"), 0, 1);
        grid.add(boxMascotaWrapper, 1, 1);

        grid.add(new Label("Servicios Requeridos:"), 0, 2);
        ScrollPane spServicios = new ScrollPane(boxServicios);
        spServicios.setPrefHeight(130);
        spServicios.setFitToWidth(true);
        grid.add(spServicios, 1, 2);

        grid.add(new Label("Resumen Servicios:"), 0, 3);
        grid.add(lblTotalesEstimados, 1, 3);

        grid.add(new Label("Veterinario Habilitado:"), 0, 4);
        grid.add(boxVetWrapper, 1, 4);

        grid.add(new Label("Fecha:"), 0, 5);
        grid.add(dpFecha, 1, 5);

        grid.add(new Label("Hora:"), 0, 6);
        grid.add(cbHora, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnAgendar) {
                try {
                    Cliente cli = cbCliente.getValue();
                    Mascota masc = cbMascota.getValue();
                    Veterinario vet = cbVet.getValue();
                    LocalDate f = dpFecha.getValue();
                    String h = cbHora.getValue();

                    if (cli == null) {
                        throw new ReglaNegocioException("Debe seleccionar un cliente.");
                    }

                    if (masc == null) {
                        throw new ReglaNegocioException("Debe seleccionar una mascota del cliente.");
                    }

                    List<Servicio> seleccionados = new ArrayList<>();
                    for (CheckBox chk : checkBoxes) {
                        if (chk.isSelected()) {
                            seleccionados.add((Servicio) chk.getUserData());
                        }
                    }

                    if (f == null || h == null) {
                        throw new ReglaNegocioException("Debe completar la fecha y hora del turno.");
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
            refrescarTodo();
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
