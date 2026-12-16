package com.example.aquasur_et.controller;

import com.example.aquasur_et.dao.ClienteDAO;
import com.example.aquasur_et.dao.OrdenServicioDAO;
import com.example.aquasur_et.model.Cliente;
import com.example.aquasur_et.model.EstadoOrden;
import com.example.aquasur_et.model.OrdenServicio;
import com.example.aquasur_et.repository.AquaSurRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class AquaSurController {

    @FXML private TextField txtBuscarOrden;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenServicio> tableOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colOrdenCodigo;
    @FXML private TableColumn<OrdenServicio, String> colOrdenCliente;
    @FXML private TableColumn<OrdenServicio, String> colOrdenFecha;
    @FXML private TableColumn<OrdenServicio, String> colOrdenTipo;
    @FXML private TableColumn<OrdenServicio, String> colOrdenModalidad;
    @FXML private TableColumn<OrdenServicio, String> colOrdenEstado;
    @FXML private TableColumn<OrdenServicio, String> colOrdenTotal;
    @FXML private Label lblCantidadOrdenes;
    @FXML private Label lblTotalOrdenes;
    @FXML private Button btnModificarOrden;
    @FXML private Button btnEliminarOrden;
    @FXML private Button btnEntregarOrden;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombres;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Button btnGuardarCliente;
    @FXML private TextField txtBuscarCliente;
    @FXML private TableView<Cliente> tableClientes;
    @FXML private TableColumn<Cliente, String> colCliRut;
    @FXML private TableColumn<Cliente, String> colCliNombres;
    @FXML private TableColumn<Cliente, String> colCliApellidos;
    @FXML private TableColumn<Cliente, String> colCliTelefono;
    @FXML private TableColumn<Cliente, String> colCliCorreo;

    private AquaSurRepository repository = new AquaSurRepository(new ClienteDAO(), new OrdenServicioDAO());

    private ObservableList<Cliente> listaClientes;
    private FilteredList<Cliente> clientesFiltrados;
    private Cliente clienteEditable;

    private ObservableList<OrdenServicio> listaOrdenes;
    private FilteredList<OrdenServicio> ordenesFiltradas;

    private NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        this.colCliRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        this.colCliNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        this.colCliApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        this.colCliTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        this.colCliCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        this.colOrdenCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        this.colOrdenCliente.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCliente().getNombreCompleto()));
        this.colOrdenFecha.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFechaIngreso().format(this.formatoFecha)));
        this.colOrdenTipo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTipoServicio() + " (" + cellData.getValue().getDetalleServicio() + ")"));
        this.colOrdenModalidad.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getModalidad().toString()));
        this.colOrdenEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEstado().toString()));
        this.colOrdenTotal.setCellValueFactory(cellData ->
                new SimpleStringProperty(this.formatoMoneda.format(cellData.getValue().calcularTotal())));

        this.cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "PENDIENTE", "ENTREGADA"));
        this.cmbFiltroEstado.getSelectionModel().selectFirst();

        try {
            this.listaClientes = FXCollections.observableArrayList(this.repository.listarClientes());
            this.clientesFiltrados = new FilteredList<>(this.listaClientes, c -> true);
            this.tableClientes.setItems(this.clientesFiltrados);

            this.listaOrdenes = FXCollections.observableArrayList(this.repository.listarOrdenes());
            this.ordenesFiltradas = new FilteredList<>(this.listaOrdenes, o -> true);
            this.tableOrdenes.setItems(this.ordenesFiltradas);
            actualizarResumenOrdenes();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Carga de datos", "Imposible cargar los datos\n" + e.getMessage());
        }

        this.tableOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            actualizarBotonesOrden(actual);
        });

        this.txtBuscarCliente.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            this.clientesFiltrados.setPredicate(c -> {
                if (filtro.isEmpty()) return true;
                return c.getRut().toLowerCase().contains(filtro)
                        || c.getNombres().toLowerCase().contains(filtro)
                        || c.getApellidos().toLowerCase().contains(filtro);
            });
        });

        this.txtBuscarOrden.textProperty().addListener((obs, oldVal, newVal) -> filtrarOrdenes());
        this.cmbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> filtrarOrdenes());

        actualizarBotonesOrden(null);
    }

    private void filtrarOrdenes() {
        String filtro = this.txtBuscarOrden.getText() == null ? "" : this.txtBuscarOrden.getText().trim().toLowerCase();
        String estado = this.cmbFiltroEstado.getValue();

        this.ordenesFiltradas.setPredicate(orden -> {
            boolean coincideTexto = filtro.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(filtro)
                    || orden.getCliente().getNombreCompleto().toLowerCase().contains(filtro);

            boolean coincideEstado = estado == null
                    || estado.equals("Todos")
                    || orden.getEstado().name().equals(estado);

            return coincideTexto && coincideEstado;
        });

        actualizarResumenOrdenes();
    }

    private void actualizarResumenOrdenes() {
        int cantidad = this.ordenesFiltradas.size();
        int total = 0;
        for (OrdenServicio o : this.ordenesFiltradas) {
            total += o.calcularTotal();
        }
        this.lblCantidadOrdenes.setText(cantidad + " órdenes visualizadas");
        this.lblTotalOrdenes.setText("Total: " + this.formatoMoneda.format(total));
    }

    private void actualizarBotonesOrden(OrdenServicio orden) {
        if (orden == null) {
            this.btnModificarOrden.setDisable(true);
            this.btnEliminarOrden.setDisable(true);
            this.btnEntregarOrden.setDisable(true);
        } else {
            boolean pendiente = orden.getEstado() == EstadoOrden.PENDIENTE;
            this.btnModificarOrden.setDisable(!pendiente);
            this.btnEliminarOrden.setDisable(!pendiente);
            this.btnEntregarOrden.setDisable(!pendiente);
        }
    }

    @FXML
    void handleNuevaOrden(ActionEvent event) {
        if (this.listaClientes.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Debe registrar al menos un cliente primero.");
            return;
        }
        abrirFormularioOrden(null);
    }

    @FXML
    void handleModificarOrden(ActionEvent event) {
        OrdenServicio seleccionada = this.tableOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Seleccione una orden para modificar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoOrden.ENTREGADA) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "No se puede modificar una orden entregada.");
            return;
        }
        abrirFormularioOrden(seleccionada);
    }

    private void abrirFormularioOrden(OrdenServicio ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/aquasur_et/orden-form.fxml"));
            Parent root = loader.load();

            OrdenFormController controller = loader.getController();
            controller.cargarDatos(this.listaClientes, this.listaOrdenes, ordenEditar);

            Stage stage = new Stage();
            stage.setTitle(ordenEditar == null ? "Nueva orden" : "Modificar orden " + ordenEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isGuardado()) {
                this.listaOrdenes.setAll(this.repository.listarOrdenes());
                filtrarOrdenes();
            }
        } catch (IOException | SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Órdenes", "Error al abrir el formulario:\n" + e.getMessage());
        }
    }

    @FXML
    void handleVerDetalleOrden(ActionEvent event) {
        OrdenServicio seleccionada = this.tableOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Seleccione una orden para ver su detalle.");
            return;
        }

        String info = "Código: " + seleccionada.getCodigo() + "\n"
                + "Cliente: " + seleccionada.getCliente().toString() + "\n"
                + "Fecha: " + seleccionada.getFechaIngreso().format(this.formatoFecha) + "\n"
                + "Servicio: " + seleccionada.getTipoServicio() + " (" + seleccionada.getDetalleServicio() + ")\n"
                + "Modalidad: " + seleccionada.getModalidad() + "\n"
                + "Estado: " + seleccionada.getEstado() + "\n\n"
                + "Valor base: " + this.formatoMoneda.format(seleccionada.calcularValorBase()) + "\n"
                + "Descuento: -" + this.formatoMoneda.format(seleccionada.calcularDescuento()) + "\n"
                + "Recargo exprés: +" + this.formatoMoneda.format(seleccionada.calcularRecargo()) + "\n"
                + "Valor final: " + this.formatoMoneda.format(seleccionada.calcularTotal());

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de orden", info);
    }

    @FXML
    void handleEliminarOrden(ActionEvent event) {
        OrdenServicio seleccionada = this.tableOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Seleccione una orden para eliminar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoOrden.ENTREGADA) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "No se puede eliminar una orden entregada.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Desea eliminar la orden " + seleccionada.getCodigo() + "?");

        Optional<ButtonType> res = alerta.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                this.repository.eliminarOrden(seleccionada);
                this.listaOrdenes.remove(seleccionada);
                actualizarResumenOrdenes();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de órdenes", "Orden eliminada exitosamente.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Gestión de órdenes", "Error al eliminar:\n" + e.getMessage());
            }
        }
    }

    @FXML
    void handleEntregarOrden(ActionEvent event) {
        OrdenServicio seleccionada = this.tableOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Seleccione una orden para entregar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Entrega de orden");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Confirma marcar la orden " + seleccionada.getCodigo() + " como entregada? Esta acción no se puede deshacer.");

        Optional<ButtonType> res = alerta.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                seleccionada.marcarComoEntregada();
                this.repository.actualizarOrden(seleccionada);
                this.tableOrdenes.refresh();
                actualizarBotonesOrden(seleccionada);
                filtrarOrdenes();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de órdenes", "Orden marcada como entregada.");
            } catch (IllegalStateException | SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Gestión de órdenes", e.getMessage());
            }
        }
    }

    @FXML
    void handleLimpiarFiltrosOrden(ActionEvent event) {
        this.txtBuscarOrden.clear();
        this.cmbFiltroEstado.getSelectionModel().selectFirst();
    }

    @FXML
    void handleGuardarCliente(ActionEvent event) {
        try {
            String rut = this.txtRut.getText() == null ? "" : this.txtRut.getText().trim().toUpperCase();

            Cliente cli = new Cliente();
            cli.setRut(rut);
            cli.setNombres(this.txtNombres.getText());
            cli.setApellidos(this.txtApellidos.getText());
            cli.setTelefono(this.txtTelefono.getText());
            cli.setCorreo(this.txtCorreo.getText());

            if (this.clienteEditable == null) {
                if (this.repository.buscarPorRut(cli.getRut()) != null) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Clientes", "Ya existe un cliente con el RUT " + cli.getRut());
                    return;
                }
                this.repository.guardarCliente(cli);
                this.listaClientes.add(cli);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de clientes", "Cliente registrado exitosamente.");
            } else {
                this.repository.actualizarCliente(cli);
                int indice = this.listaClientes.indexOf(this.clienteEditable);
                if (indice >= 0) {
                    this.listaClientes.set(indice, cli);
                }
                this.listaOrdenes.setAll(this.repository.listarOrdenes());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de clientes", "Cliente actualizado exitosamente.");
            }

            handleLimpiarCliente(null);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Gestión de clientes", "Error en base de datos:\n" + e.getMessage());
        }
    }

    @FXML
    void handleEditarCliente(ActionEvent event) {
        Cliente seleccionado = this.tableClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Clientes", "Seleccione un cliente para editar.");
            return;
        }

        this.clienteEditable = seleccionado;
        this.txtRut.setText(seleccionado.getRut());
        this.txtRut.setEditable(false);
        this.txtNombres.setText(seleccionado.getNombres());
        this.txtApellidos.setText(seleccionado.getApellidos());
        this.txtTelefono.setText(seleccionado.getTelefono());
        this.txtCorreo.setText(seleccionado.getCorreo());
        this.btnGuardarCliente.setText("Guardar");
    }

    @FXML
    void handleEliminarCliente(ActionEvent event) {
        Cliente seleccionado = this.tableClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Clientes", "Seleccione un cliente para eliminar.");
            return;
        }

        for (OrdenServicio o : this.listaOrdenes) {
            if (o.getCliente().getRut().equalsIgnoreCase(seleccionado.getRut())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Clientes", "No se puede eliminar un cliente con órdenes asociadas.");
                return;
            }
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Desea eliminar al cliente " + seleccionado.getNombreCompleto() + "?");

        Optional<ButtonType> res = alerta.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                this.repository.eliminarCliente(seleccionado);
                this.listaClientes.remove(seleccionado);
                if (this.clienteEditable != null && this.clienteEditable.equals(seleccionado)) {
                    handleLimpiarCliente(null);
                }
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de clientes", "Cliente eliminado exitosamente.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Gestión de clientes", "Error al eliminar:\n" + e.getMessage());
            }
        }
    }

    @FXML
    void handleLimpiarCliente(ActionEvent event) {
        this.txtRut.setText("");
        this.txtRut.setEditable(true);
        this.txtNombres.setText("");
        this.txtApellidos.setText("");
        this.txtTelefono.setText("");
        this.txtCorreo.setText("");
        this.clienteEditable = null;
        this.btnGuardarCliente.setText("Registrar");
        this.txtRut.requestFocus();
    }

    @FXML
    void handleLimpiarFiltroCliente(ActionEvent event) {
        this.txtBuscarCliente.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}