package com.example.aquasur_et.controller;

import com.example.aquasur_et.dao.ClienteDAO;
import com.example.aquasur_et.dao.OrdenServicioDAO;
import com.example.aquasur_et.model.CategoriaPrenda;
import com.example.aquasur_et.model.Cliente;
import com.example.aquasur_et.model.EstadoOrden;
import com.example.aquasur_et.model.LavadoPeso;
import com.example.aquasur_et.model.LavadoSeco;
import com.example.aquasur_et.model.Modalidad;
import com.example.aquasur_et.model.OrdenServicio;
import com.example.aquasur_et.repository.AquaSurRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class OrdenFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtFecha;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private TextField txtEstado;

    @FXML private VBox boxLavadoPeso;
    @FXML private TextField txtPesoKg;

    @FXML private VBox boxLavadoSeco;
    @FXML private ComboBox<CategoriaPrenda> cmbCategoria;
    @FXML private TextField txtCantidadPrendas;

    @FXML private Label lblValorBase;
    @FXML private Label lblDescuento;
    @FXML private Label lblRecargo;
    @FXML private Label lblValorFinal;

    private AquaSurRepository repository = new AquaSurRepository(new ClienteDAO(), new OrdenServicioDAO());
    private NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private List<OrdenServicio> ordenesExistentes;
    private OrdenServicio ordenEditable;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        this.cmbTipoServicio.setItems(FXCollections.observableArrayList("Lavado por peso", "Lavado en seco"));
        this.cmbTipoServicio.getSelectionModel().selectFirst();

        this.cmbModalidad.setItems(FXCollections.observableArrayList(Modalidad.values()));
        this.cmbModalidad.getSelectionModel().selectFirst();

        this.cmbCategoria.setItems(FXCollections.observableArrayList(CategoriaPrenda.values()));
        this.cmbCategoria.getSelectionModel().selectFirst();

        this.cmbTipoServicio.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean esPeso = "Lavado por peso".equals(newVal);
            this.boxLavadoPeso.setVisible(esPeso);
            this.boxLavadoPeso.setManaged(esPeso);
            this.boxLavadoSeco.setVisible(!esPeso);
            this.boxLavadoSeco.setManaged(!esPeso);
            actualizarCalculo();
        });

        this.cmbModalidad.valueProperty().addListener((obs, o, n) -> actualizarCalculo());
        this.cmbCategoria.valueProperty().addListener((obs, o, n) -> actualizarCalculo());
        this.txtPesoKg.textProperty().addListener((obs, o, n) -> actualizarCalculo());
        this.txtCantidadPrendas.textProperty().addListener((obs, o, n) -> actualizarCalculo());
    }

    public void cargarDatos(ObservableList<Cliente> clientes, List<OrdenServicio> ordenes, OrdenServicio editar) {
        this.cmbCliente.setItems(clientes);
        this.ordenesExistentes = ordenes;
        this.ordenEditable = editar;

        if (editar == null) {
            this.lblTituloFormulario.setText("Nueva orden");
            this.txtFecha.setText(LocalDate.now().format(this.formatoFecha));
            this.txtEstado.setText(EstadoOrden.PENDIENTE.name());
            this.cmbCliente.getSelectionModel().selectFirst();
        } else {
            this.lblTituloFormulario.setText("Modificar orden " + editar.getCodigo());
            this.txtCodigo.setText(editar.getCodigo());
            this.txtCodigo.setEditable(false);
            this.txtFecha.setText(editar.getFechaIngreso().format(this.formatoFecha));
            this.txtEstado.setText(editar.getEstado().name());
            this.cmbModalidad.setValue(editar.getModalidad());

            for (Cliente c : clientes) {
                if (c.getRut().equalsIgnoreCase(editar.getCliente().getRut())) {
                    this.cmbCliente.setValue(c);
                    break;
                }
            }

            this.cmbTipoServicio.setDisable(true);
            if (editar instanceof LavadoPeso) {
                LavadoPeso lp = (LavadoPeso) editar;
                this.cmbTipoServicio.setValue("Lavado por peso");
                this.txtPesoKg.setText(String.valueOf(lp.getPesoKg()));
            } else if (editar instanceof LavadoSeco) {
                LavadoSeco ls = (LavadoSeco) editar;
                this.cmbTipoServicio.setValue("Lavado en seco");
                this.cmbCategoria.setValue(ls.getCategoriaPrenda());
                this.txtCantidadPrendas.setText(String.valueOf(ls.getCantidadPrendas()));
            }
            actualizarCalculo();
        }
    }

    private void actualizarCalculo() {
        try {
            OrdenServicio orden = crearOrden(true);
            this.lblValorBase.setText(this.formatoMoneda.format(orden.calcularValorBase()));
            this.lblDescuento.setText("-" + this.formatoMoneda.format(orden.calcularDescuento()));
            this.lblRecargo.setText("+" + this.formatoMoneda.format(orden.calcularRecargo()));
            this.lblValorFinal.setText(this.formatoMoneda.format(orden.calcularTotal()));
        } catch (Exception e) {
            this.lblValorBase.setText("$0");
            this.lblDescuento.setText("$0");
            this.lblRecargo.setText("$0");
            this.lblValorFinal.setText("$0");
        }
    }

    private OrdenServicio crearOrden(boolean vistaPrevia) {
        String codigo = this.txtCodigo.getText() == null ? "" : this.txtCodigo.getText().trim().toUpperCase();
        if (!vistaPrevia && codigo.isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        Cliente cliente = this.cmbCliente.getValue();
        if (!vistaPrevia && cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        Modalidad modalidad = this.cmbModalidad.getValue();
        LocalDate fecha = this.ordenEditable != null ? this.ordenEditable.getFechaIngreso() : LocalDate.now();
        EstadoOrden estado = this.ordenEditable != null ? this.ordenEditable.getEstado() : EstadoOrden.PENDIENTE;

        if ("Lavado por peso".equals(this.cmbTipoServicio.getValue())) {
            double peso;
            try {
                peso = Double.parseDouble(this.txtPesoKg.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ingrese un peso válido.");
            }
            return new LavadoPeso(codigo, cliente, fecha, modalidad, estado, peso);
        } else {
            CategoriaPrenda categoria = this.cmbCategoria.getValue();
            int cantidad;
            try {
                cantidad = Integer.parseInt(this.txtCantidadPrendas.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ingrese una cantidad entera válida.");
            }
            return new LavadoSeco(codigo, cliente, fecha, modalidad, estado, categoria, cantidad);
        }
    }

    @FXML
    void handleGuardar(ActionEvent event) {
        try {
            OrdenServicio orden = crearOrden(false);

            if (this.ordenEditable == null) {
                for (OrdenServicio o : this.ordenesExistentes) {
                    if (o.getCodigo().equalsIgnoreCase(orden.getCodigo())) {
                        mostrarAlerta(Alert.AlertType.WARNING, "Órdenes", "Ya existe una orden con el código " + orden.getCodigo());
                        return;
                    }
                }
                this.repository.guardarOrden(orden);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de órdenes", "Orden registrada exitosamente.");
            } else {
                this.repository.actualizarOrden(orden);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Gestión de órdenes", "Orden actualizada exitosamente.");
            }

            this.guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Gestión de órdenes", "Error al guardar:\n" + e.getMessage());
        }
    }

    @FXML
    void handleCancelar(ActionEvent event) {
        this.guardado = false;
        cerrarVentana();
    }

    public boolean isGuardado() {
        return this.guardado;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) this.txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}