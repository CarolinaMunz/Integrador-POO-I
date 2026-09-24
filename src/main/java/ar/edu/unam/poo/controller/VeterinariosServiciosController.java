package ar.edu.unam.poo.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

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
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class VeterinariosServiciosController implements Initializable {

    @FXML
    private TableView<Veterinario> tblVeterinarios;
    @FXML
    private TableColumn<Veterinario, String> colVetMatricula;
    @FXML
    private TableColumn<Veterinario, String> colVetNombre;
    @FXML
    private TableColumn<Veterinario, String> colVetDni;
    @FXML
    private TableColumn<Veterinario, String> colVetTelefono;
    @FXML
    private TableColumn<Veterinario, String> colVetEmail;
    @FXML
    private TableColumn<Veterinario, String> colVetEspecialidades;
    @FXML
    private TableColumn<Veterinario, String> colVetServicios;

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
        if (colVetDni != null) {
            colVetDni.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDni()));
        }
        if (colVetTelefono != null) {
            colVetTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        }
        if (colVetEmail != null) {
            colVetEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        }
        colVetEspecialidades.setCellValueFactory(cell -> {
            String esp = cell.getValue().getEspecialidades().stream()
                    .map(Especialidad::getDescripcion)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(esp.isEmpty() ? "General" : esp);
        });
        if (colVetServicios != null) {
            colVetServicios.setCellValueFactory(cell -> {
                String servs = cell.getValue().getServicios().stream()
                        .map(Servicio::getNombre)
                        .collect(Collectors.joining(", "));
                return new SimpleStringProperty(servs.isEmpty() ? "Ninguno asignado" : servs);
            });
        }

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
    public void handleEditarVeterinario() {
        Veterinario veterinarioSeleccionado = tblVeterinarios.getSelectionModel().getSelectedItem();
        if (veterinarioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar un veterinario para editar.");
            return;
        }

        mostrarDialogoVeterinario(veterinarioSeleccionado, "Editar Veterinario", "Actualizar datos del profesional");
    }

    @FXML
    public void handleNuevoVeterinario() {
        mostrarDialogoVeterinario(null, "Nuevo Veterinario", "Alta de profesional médico veterinario");
    }

    private void mostrarDialogoVeterinario(Veterinario veterinarioAEditar, String titulo, String header) {
        Dialog<Veterinario> dialog = new Dialog<>();
        dialog.setTitle(titulo);
        dialog.setHeaderText(header);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 30, 10, 10));

        TextField txtNombre = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getNombre() : "");
        TextField txtApellido = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getApellido() : "");
        TextField txtDni = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getDni() : "");
        TextField txtTelefono = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getTelefono() : "");
        TextField txtEmail = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getEmail() : "");
        TextField txtMatricula = new TextField(veterinarioAEditar != null ? veterinarioAEditar.getMatricula() : "");

        VBox boxEspecialidades = new VBox(4);
        List<CheckBox> checkBoxesEsp = new ArrayList<>();
        for (Especialidad e : Especialidad.values()) {
            CheckBox cb = new CheckBox(e.getDescripcion());
            cb.setUserData(e);
            if (veterinarioAEditar != null && veterinarioAEditar.getEspecialidades().contains(e)) {
                cb.setSelected(true);
            }
            checkBoxesEsp.add(cb);
            boxEspecialidades.getChildren().add(cb);
        }

        VBox boxServicios = new VBox(4);
        List<CheckBox> checkBoxesServ = new ArrayList<>();
        List<Servicio> todosLosServicios = servicioService.listarServicios();
        for (Servicio s : todosLosServicios) {
            CheckBox cb = new CheckBox(s.getNombre() + " ($" + s.getPrecio() + ")");
            cb.setUserData(s);
            if (veterinarioAEditar != null && veterinarioAEditar.brindaServicio(s)) {
                cb.setSelected(true);
            }
            checkBoxesServ.add(cb);
            boxServicios.getChildren().add(cb);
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
        grid.add(new Label("Servicios que Brinda:"), 0, 7);
        grid.add(new ScrollPane(boxServicios), 1, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                Veterinario v = veterinarioAEditar != null ? veterinarioAEditar : new Veterinario();
                v.setNombre(txtNombre.getText().trim());
                v.setApellido(txtApellido.getText().trim());
                v.setDni(txtDni.getText().trim());
                v.setTelefono(txtTelefono.getText().trim());
                v.setEmail(txtEmail.getText().trim());
                v.setMatricula(txtMatricula.getText().trim());
                
                // Actualizar especialidades
                List<Especialidad> espActuales = new ArrayList<>(v.getEspecialidades());
                espActuales.forEach(v::removerEspecialidad);
                for (CheckBox chk : checkBoxesEsp) {
                    if (chk.isSelected()) {
                        v.agregarEspecialidad((Especialidad) chk.getUserData());
                    }
                }

                // Actualizar servicios que brinda
                v.limpiarServicios();
                for (CheckBox chk : checkBoxesServ) {
                    if (chk.isSelected()) {
                        v.agregarServicio((Servicio) chk.getUserData());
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
                String accion = veterinarioAEditar == null ? "registrado" : "actualizado";
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Veterinario " + accion + " correctamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleBajaVeterinario() {
        Veterinario veterinarioSeleccionado = tblVeterinarios.getSelectionModel().getSelectedItem();
        if (veterinarioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar un veterinario para darlo de baja.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea dar de baja lógica a " + veterinarioSeleccionado.getNombreCompleto() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Baja Lógica");
        Optional<ButtonType> response = confirm.showAndWait();
        if (response.isPresent() && response.get() == ButtonType.YES) {
            veterinarioService.darDeBajaVeterinario(veterinarioSeleccionado.getId());
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Baja realizada", "El veterinario fue dado de baja lógica.");
        }
    }

    @FXML
    public void handleNuevoServicio() {
        mostrarDialogoServicio(null, "Nuevo Servicio", "Configurar nuevo servicio en el catálogo");
    }

    @FXML
    public void handleEditarServicio() {
        Servicio servicioSeleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (servicioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar un servicio para editar.");
            return;
        }

        mostrarDialogoServicio(servicioSeleccionado, "Editar Servicio", "Actualizar información del servicio");
    }

    private void mostrarDialogoServicio(Servicio servicioAEditar, String titulo, String header) {
        Dialog<Servicio> dialog = new Dialog<>();
        dialog.setTitle(titulo);
        dialog.setHeaderText(header);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField txtNombre = new TextField(servicioAEditar != null ? servicioAEditar.getNombre() : "");
        TextField txtPrecio = new TextField(servicioAEditar != null ? servicioAEditar.getPrecio().toPlainString() : "10000.00");
        Spinner<Integer> spDuracion = new Spinner<>(5, 360, servicioAEditar != null ? servicioAEditar.getDuracion() : 30, 5);

        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList(
                "Consulta Médica", "Peluquería", "Guardería de Día", "Vacunación"));
        String tipoInicial = servicioAEditar == null ? "Consulta Médica" : (servicioAEditar instanceof Consulta ? "Consulta Médica" : servicioAEditar instanceof Peluqueria ? "Peluquería" : servicioAEditar instanceof Guarderia ? "Guardería de Día" : "Vacunación");
        cbTipo.setValue(tipoInicial);

        ComboBox<TipoVacuna> cbTipoVacuna = new ComboBox<>(
                FXCollections.observableArrayList(vacunacionService.listarTiposVacuna()));
        cbTipoVacuna.setDisable(!"Vacunación".equals(tipoInicial));
        if (servicioAEditar instanceof Vacunacion vac) {
            cbTipoVacuna.setValue(vac.getTipoVacuna());
        }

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

                Servicio servicio = servicioAEditar != null ? servicioAEditar : null;
                switch (tipo) {
                    case "Consulta Médica" -> {
                        if (servicio == null || !(servicio instanceof Consulta)) {
                            servicio = new Consulta(nombre, precio, duracion);
                        } else {
                            servicio.setNombre(nombre);
                            servicio.setPrecio(precio);
                            servicio.setDuracion(duracion);
                        }
                    }
                    case "Peluquería" -> {
                        if (servicio == null || !(servicio instanceof Peluqueria)) {
                            servicio = new Peluqueria(nombre, precio, duracion, "General");
                        } else {
                            servicio.setNombre(nombre);
                            servicio.setPrecio(precio);
                            servicio.setDuracion(duracion);
                        }
                    }
                    case "Guardería de Día" -> {
                        if (servicio == null || !(servicio instanceof Guarderia)) {
                            servicio = new Guarderia(nombre, precio, duracion, 10);
                        } else {
                            servicio.setNombre(nombre);
                            servicio.setPrecio(precio);
                            servicio.setDuracion(duracion);
                        }
                    }
                    case "Vacunación" -> {
                        if (servicio == null || !(servicio instanceof Vacunacion)) {
                            servicio = new Vacunacion(nombre, precio, duracion, cbTipoVacuna.getValue(), 1);
                        } else {
                            servicio.setNombre(nombre);
                            servicio.setPrecio(precio);
                            servicio.setDuracion(duracion);
                            ((Vacunacion) servicio).setTipoVacuna(cbTipoVacuna.getValue());
                        }
                    }
                }
                return servicio;
            }
            return null;
        });

        Optional<Servicio> res = dialog.showAndWait();
        res.ifPresent(s -> {
            try {
                servicioService.registrarServicio(s);
                cargarDatos();
                String accion = servicioAEditar == null ? "agregado" : "actualizado";
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Servicio " + accion + " en el catálogo exitosamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleBajaServicio() {
        Servicio servicioSeleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (servicioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar un servicio para darlo de baja.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea dar de baja lógica al servicio " + servicioSeleccionado.getNombre() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Baja Lógica");
        Optional<ButtonType> response = confirm.showAndWait();
        if (response.isPresent() && response.get() == ButtonType.YES) {
            servicioService.darDeBajaServicio(servicioSeleccionado.getId());
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Baja realizada", "El servicio fue dado de baja lógica.");
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
