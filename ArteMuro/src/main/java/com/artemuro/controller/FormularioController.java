package com.artemuro.controller;

import com.artemuro.exception.ReglaNegocioException;
import com.artemuro.exception.ValidacionException;
import com.artemuro.model.Cliente;
import com.artemuro.model.OrdenDecoracion;
import com.artemuro.model.Pintura;
import com.artemuro.model.Vinilo;
import com.artemuro.repository.ArteMuroRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private RadioButton rbClienteExistente;
    @FXML private RadioButton rbClienteNuevo;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private GridPane gridNuevoCliente;
    @FXML private TextField txtClienteCodigo;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteCorreo;

    @FXML private TextField txtOrdenCodigo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSectores;
    @FXML private RadioButton rbPintura;
    @FXML private RadioButton rbVinilo;

    @FXML private VBox panelPintura;
    @FXML private TextField txtMetrosCuadrados;
    @FXML private ComboBox<String> cmbSuperficie;

    @FXML private VBox panelVinilo;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbAcabado;

    @FXML private Label lblMensaje;

    private ArteMuroRepository repository;
    private OrdenDecoracion ordenEnEdicion;
    private Runnable onGuardadoExitoso;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.setValue("Pendiente");

        cmbSuperficie.setItems(FXCollections.observableArrayList("lisa", "rugosa"));
        cmbSuperficie.setValue("lisa");

        cmbMaterial.setItems(FXCollections.observableArrayList("papel", "PVC"));
        cmbMaterial.setValue("papel");

        cmbAcabado.setItems(FXCollections.observableArrayList("mate", "brillante"));
        cmbAcabado.setValue("mate");

        rbClienteExistente.selectedProperty().addListener((obs, oldVal, esExistente) -> actualizarModoCliente(esExistente));
        actualizarModoCliente(true);

        rbPintura.selectedProperty().addListener((obs, oldVal, esPintura) -> actualizarCamposTipo(esPintura));
        actualizarCamposTipo(true);
    }

    public void setRepository(ArteMuroRepository repository) {
        this.repository = repository;
    }

    public void setClientesDisponibles(List<Cliente> clientes) {
        if (clientes != null) {
            cmbClientes.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty()) {
                cmbClientes.getSelectionModel().selectFirst();
            }
        }
    }

    public void setOnGuardadoExitoso(Runnable callback) {
        this.onGuardadoExitoso = callback;
    }

    /**
     * Precarga una solicitud para edición bloqueando su código (RF4).
     */
    public void cargarOrdenParaEdicion(OrdenDecoracion orden) {
        this.ordenEnEdicion = orden;
        lblTituloFormulario.setText("Editar Solicitud: " + orden.getCodigo());

        txtOrdenCodigo.setText(orden.getCodigo());
        txtOrdenCodigo.setDisable(true); // RF4: código bloqueado en edición

        txtDescripcion.setText(orden.getDescripcion());
        txtSectores.setText(String.valueOf(orden.getCantidadSectores()));
        cmbEstado.setValue(orden.getEstado());

        rbClienteExistente.setSelected(true);
        rbClienteNuevo.setDisable(true);
        cmbClientes.setValue(orden.getCliente());
        cmbClientes.setDisable(true);

        if (orden instanceof Pintura p) {
            rbPintura.setSelected(true);
            rbVinilo.setDisable(true);
            txtMetrosCuadrados.setText(String.valueOf(p.getMetrosCuadrados()));
            cmbSuperficie.setValue(p.getTipoSuperficie());
        } else if (orden instanceof Vinilo v) {
            rbVinilo.setSelected(true);
            rbPintura.setDisable(true);
            cmbMaterial.setValue(v.getMaterial());
            cmbAcabado.setValue(v.getAcabado());
        }
    }

    private void actualizarModoCliente(boolean esExistente) {
        cmbClientes.setDisable(!esExistente);
        gridNuevoCliente.setDisable(esExistente);
    }

    private void actualizarCamposTipo(boolean esPintura) {
        panelPintura.setDisable(!esPintura);
        panelVinilo.setDisable(esPintura);
    }

    @FXML
    private void handleGuardar() {
        lblMensaje.getStyleClass().removeAll("etiqueta-error", "etiqueta-exito");

        try {
            Cliente cliente;
            boolean esClienteNuevo = rbClienteNuevo.isSelected();

            if (esClienteNuevo) {
                cliente = new Cliente(
                        txtClienteCodigo.getText(),
                        txtClienteNombre.getText(),
                        txtClienteCorreo.getText()
                );
            } else {
                cliente = cmbClientes.getValue();
                if (cliente == null) {
                    throw new ValidacionException("Debe seleccionar un cliente existente.");
                }
            }

            int sectores = parseEntero(txtSectores.getText(), "La cantidad de sectores debe ser un número entero.");
            String codigoOrden = txtOrdenCodigo.getText() != null ? txtOrdenCodigo.getText().trim() : "";
            String descripcion = txtDescripcion.getText();
            String estado = cmbEstado.getValue();

            OrdenDecoracion orden;
            if (rbPintura.isSelected()) {
                int metros = parseEntero(txtMetrosCuadrados.getText(), "Los metros cuadrados deben ser un número entero.");
                orden = new Pintura(codigoOrden, descripcion, sectores, estado, cliente, metros, cmbSuperficie.getValue());
            } else {
                orden = new Vinilo(codigoOrden, descripcion, sectores, estado, cliente, cmbMaterial.getValue(), cmbAcabado.getValue());
            }

            if (repository != null) {
                if (ordenEnEdicion == null) {
                    repository.registrarOrden(orden, esClienteNuevo);
                } else {
                    repository.actualizarOrden(orden);
                }
            }

            if (onGuardadoExitoso != null) {
                onGuardadoExitoso.run();
            }
            cerrarVentana();

        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error de persistencia: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private int parseEntero(String texto, String mensajeError) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().add("etiqueta-error");
        lblMensaje.setText(mensaje);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) lblTituloFormulario.getScene().getWindow();
        stage.close();
    }
}