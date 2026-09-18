package ar.edu.unam.poo.controller;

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
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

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
    public void handleNuevaMascota() {
        if (clienteSeleccionado == null)
            return;

        Dialog<Mascota> dialog = new Dialog<>();
        dialog.setTitle("Nueva Mascota");
        dialog.setHeaderText("Registrar mascota para: " + clienteSeleccionado.getNombreCompleto());

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField();
        TextField txtRaza = new TextField();
        ComboBox<EspecieAnimal> cbEspecie = new ComboBox<>(FXCollections.observableArrayList(EspecieAnimal.values()));
        cbEspecie.setValue(EspecieAnimal.PERRO);
        DatePicker dpNacimiento = new DatePicker(LocalDate.now().minusYears(1));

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
                return new Mascota(
                        txtNombre.getText().trim(),
                        txtRaza.getText().trim(),
                        dpNacimiento.getValue(),
                        cbEspecie.getValue(),
                        clienteSeleccionado);
            }
            return null;
        });

        Optional<Mascota> resultado = dialog.showAndWait();
        resultado.ifPresent(m -> {
            try {
                clienteService.registrarMascota(clienteSeleccionado.getId(), m);
                actualizarMascotasDeCliente();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Mascota registrada exitosamente.");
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
            MainController.getInstance().mostrarHistorial();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
