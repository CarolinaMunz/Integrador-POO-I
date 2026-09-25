package ar.edu.unam.poo.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import ar.edu.unam.poo.exception.ReglaNegocioException;
import ar.edu.unam.poo.model.Cliente;
import ar.edu.unam.poo.model.EspecieAnimal;
import ar.edu.unam.poo.model.Mascota;
import ar.edu.unam.poo.service.ClienteService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class ClientesController implements Initializable {

    @FXML
    private TextField txtBuscarCliente;
    @FXML
    private TableView<Cliente> tblClientes;
    @FXML
    private TableColumn<Cliente, String> colCliDni;
    @FXML
    private TableColumn<Cliente, String> colCliNombre;
    @FXML
    private TableColumn<Cliente, String> colCliTelefono;
    @FXML
    private TableColumn<Cliente, String> colCliEmail;

    @FXML
    private Label lblMascotasTitulo;
    @FXML
    private Label lblClienteSeleccionado;
    @FXML
    private Button btnNuevaMascota;
    @FXML
    private Button btnHistorialMascota;
    @FXML
    private Button btnBajaMascota;

    @FXML
    private TableView<Mascota> tblMascotas;
    @FXML
    private TableColumn<Mascota, String> colMasFicha;
    @FXML
    private TableColumn<Mascota, String> colMasNombre;
    @FXML
    private TableColumn<Mascota, String> colMasEspecie;
    @FXML
    private TableColumn<Mascota, String> colMasRaza;
    @FXML
    private TableColumn<Mascota, Number> colMasEdad;

    private final ClienteService clienteService = new ClienteService();
    private Cliente clienteSeleccionado;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTablas();
        cargarClientes();

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            clienteSeleccionado = newVal;
            actualizarMascotasDeCliente();
        });

        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean haySeleccion = newVal != null;
            btnHistorialMascota.setDisable(!haySeleccion);
            btnBajaMascota.setDisable(!haySeleccion);
        });
    }

    private void configurarTablas() {
        colCliDni.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDni()));
        colCliNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreCompleto()));
        colCliTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        if (colCliEmail != null) {
            colCliEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        }

        colMasFicha
                .setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getNroFicha())));
        colMasNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colMasEspecie.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getEspecie() != null ? cell.getValue().getEspecie().getDescripcion() : ""));
        colMasRaza.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRaza()));
        colMasEdad.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().calcularEdad()));
    }

    private void cargarClientes() {
        List<Cliente> lista = clienteService.listarClientes();
        tblClientes.setItems(FXCollections.observableArrayList(lista));
    }

    private void actualizarMascotasDeCliente() {
        if (clienteSeleccionado != null) {
            lblMascotasTitulo.setText("Mascotas de: " + clienteSeleccionado.getNombreCompleto());
            lblClienteSeleccionado.setText(
                    "DNI: " + clienteSeleccionado.getDni() + " | Contacto: " + clienteSeleccionado.getTelefono());
            btnNuevaMascota.setDisable(false);

            List<Mascota> mascotas = clienteService.listarMascotasPorCliente(clienteSeleccionado.getId());
            tblMascotas.setItems(FXCollections.observableArrayList(mascotas));
        } else {
            lblMascotasTitulo.setText("Mascotas del Cliente");
            lblClienteSeleccionado.setText("Seleccione un cliente para gestionar sus mascotas");
            btnNuevaMascota.setDisable(true);
            tblMascotas.setItems(FXCollections.observableArrayList());
        }
    }

    @FXML
    public void handleBuscarCliente() {
        String query = txtBuscarCliente.getText();
        List<Cliente> resultado = clienteService.buscarClientes(query);
        tblClientes.setItems(FXCollections.observableArrayList(resultado));
    }

    @FXML
    public void handleLimpiarBusqueda() {
        txtBuscarCliente.clear();
        cargarClientes();
    }

    @FXML
    public void handleNuevoCliente() {
        mostrarDialogoCliente(null);
    }

    @FXML
    public void handleEditarCliente() {
        if (clienteSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar un cliente para editar.");
            return;
        }
        mostrarDialogoCliente(clienteSeleccionado);
    }

    private void mostrarDialogoCliente(Cliente clienteAEditar) {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle(clienteAEditar == null ? "Nuevo Cliente" : "Editar Cliente");
        dialog.setHeaderText("Complete los datos del cliente");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField(clienteAEditar != null ? clienteAEditar.getNombre() : "");
        TextField txtApellido = new TextField(clienteAEditar != null ? clienteAEditar.getApellido() : "");
        TextField txtDni = new TextField(clienteAEditar != null ? clienteAEditar.getDni() : "");
        TextField txtTelefono = new TextField(clienteAEditar != null ? clienteAEditar.getTelefono() : "");
        TextField txtEmail = new TextField(clienteAEditar != null ? clienteAEditar.getEmail() : "");

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Apellido:"), 0, 1);
        grid.add(txtApellido, 1, 1);
        grid.add(new Label("DNI:"), 0, 2);
        grid.add(txtDni, 1, 2);
        grid.add(new Label("Teléfono:"), 0, 3);
        grid.add(txtTelefono, 1, 3);
        grid.add(new Label("Email:"), 0, 4);
        grid.add(txtEmail, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                Cliente c = clienteAEditar != null ? clienteAEditar : new Cliente();
                c.setNombre(txtNombre.getText().trim());
                c.setApellido(txtApellido.getText().trim());
                c.setDni(txtDni.getText().trim());
                c.setTelefono(txtTelefono.getText().trim());
                c.setEmail(txtEmail.getText().trim());
                return c;
            }
            return null;
        });

        Optional<Cliente> resultado = dialog.showAndWait();
        resultado.ifPresent(c -> {
            try {
                clienteService.registrarCliente(c);
                cargarClientes();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente guardado correctamente.");
            } catch (ReglaNegocioException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación", e.getMessage());
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar el cliente: " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleEditarMascota() {
        Mascota mascotaSeleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        if (mascotaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe seleccionar una mascota para editar.");
            return;
        }

        mostrarDialogoMascota(mascotaSeleccionada, "Editar Mascota", "Actualizar datos de la mascota");
    }

    @FXML
    public void handleNuevaMascota() {
        if (clienteSeleccionado == null)
            return;

        mostrarDialogoMascota(null, "Nueva Mascota", "Registrar mascota para: " + clienteSeleccionado.getNombreCompleto());
    }

    private void mostrarDialogoMascota(Mascota mascotaAEditar, String titulo, String header) {
        Dialog<Mascota> dialog = new Dialog<>();
        dialog.setTitle(titulo);
        dialog.setHeaderText(header);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField(mascotaAEditar != null ? mascotaAEditar.getNombre() : "");
        TextField txtRaza = new TextField(mascotaAEditar != null ? mascotaAEditar.getRaza() : "");
        ComboBox<EspecieAnimal> cbEspecie = new ComboBox<>(FXCollections.observableArrayList(EspecieAnimal.values()));
        cbEspecie.setValue(mascotaAEditar != null ? mascotaAEditar.getEspecie() : EspecieAnimal.PERRO);
        DatePicker dpNacimiento = new DatePicker(mascotaAEditar != null ? mascotaAEditar.getFechaNacimiento() : LocalDate.now().minusYears(1));

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Especie:"), 0, 1);
        grid.add(cbEspecie, 1, 1);
        grid.add(new Label("Raza:"), 0, 2);
        grid.add(txtRaza, 1, 2);
        grid.add(new Label("Fecha Nacimiento:"), 0, 3);
        grid.add(dpNacimiento, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                Mascota mascota = mascotaAEditar != null ? mascotaAEditar : new Mascota();
                mascota.setNombre(txtNombre.getText().trim());
                mascota.setRaza(txtRaza.getText().trim());
                mascota.setFechaNacimiento(dpNacimiento.getValue());
                mascota.setEspecie(cbEspecie.getValue());
                if (mascotaAEditar == null) {
                    mascota.setCliente(clienteSeleccionado);
                }
                return mascota;
            }
            return null;
        });

        Optional<Mascota> resultado = dialog.showAndWait();
        resultado.ifPresent(m -> {
            try {
                if (mascotaAEditar == null) {
                    clienteService.registrarMascota(clienteSeleccionado.getId(), m);
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Mascota registrada exitosamente.");
                } else {
                    clienteService.registrarMascota(m.getCliente().getId(), m);
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Mascota actualizada exitosamente.");
                }
                actualizarMascotasDeCliente();
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleBajaMascota() {
        Mascota m = tblMascotas.getSelectionModel().getSelectedItem();
        if (m == null)
            return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Está seguro de dar de baja lógica a " + m.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Baja Lógica");
        confirm.setHeaderText(null);
        Optional<ButtonType> resp = confirm.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.YES) {
            clienteService.darDeBajaMascota(m.getNroFicha());
            actualizarMascotasDeCliente();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Baja Realizada",
                    "La mascota ha sido dada de baja del sistema.");
        }
    }

    @FXML
    public void handleVerHistorial() {
        Mascota m = tblMascotas.getSelectionModel().getSelectedItem();
        if (m != null && MainController.getInstance() != null) {
            MainController.getInstance().mostrarHistorial(m);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
