package com.artemuro.controller;

import com.artemuro.dao.ClienteDAO;
import com.artemuro.dao.OrdenDecoracionDAO;
import com.artemuro.exception.PersistenciaException;
import com.artemuro.model.OrdenDecoracion;
import com.artemuro.model.Pintura;
import com.artemuro.repository.ArteMuroRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenDecoracion> tablaOrdenes;
    @FXML private TableColumn<OrdenDecoracion, String> colCodigo;
    @FXML private TableColumn<OrdenDecoracion, String> colTipo;
    @FXML private TableColumn<OrdenDecoracion, String> colDescripcion;
    @FXML private TableColumn<OrdenDecoracion, String> colCliente;
    @FXML private TableColumn<OrdenDecoracion, String> colEstado;
    @FXML private TableColumn<OrdenDecoracion, String> colValor;

    @FXML private Label lblTotalSolicitudes;
    @FXML private Label lblSumaValores;
    @FXML private Label lblEstadoConexion;

    private final ArteMuroRepository repository;
    private final ObservableList<OrdenDecoracion> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<OrdenDecoracion> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    public MainController() {
        this.repository = new ArteMuroRepository(new OrdenDecoracionDAO(), new ClienteDAO());
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroTiempoReal();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(
                (data.getValue() instanceof Pintura) ? "Pintura" : "Vinilo"
        ));
        colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(
                formatoMoneda.format(data.getValue().calcularValor())
        ));
    }

    /*Filtro en tiempo real por código de orden o nombre de cliente sin botón*/
    private void configurarFiltroTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, nuevoTexto) -> {
            String filtro = (nuevoTexto == null) ? "" : nuevoTexto.trim().toLowerCase();
            listaFiltrada.setPredicate(orden -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return orden.getCodigo().toLowerCase().contains(filtro)
                        || orden.getCliente().getNombre().toLowerCase().contains(filtro);
            });
            actualizarIndicadores();
        });
        tablaOrdenes.setItems(listaFiltrada);
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(repository.obtenerTodasLasOrdenes());
            actualizarIndicadores();
            lblEstadoConexion.getStyleClass().setAll("etiqueta-exito");
            lblEstadoConexion.setText("Conectado a MySQL");
        } catch (PersistenciaException e) {
            lblEstadoConexion.getStyleClass().setAll("etiqueta-error");
            lblEstadoConexion.setText("Sin conexión a MySQL");
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión",
                    "No se pudieron cargar las solicitudes desde la base de datos.\nDetalle: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int cantidad = listaFiltrada.size();
        long sumaTotal = listaFiltrada.stream()
                .mapToLong(OrdenDecoracion::calcularValor)
                .sum();

        lblTotalSolicitudes.setText("Total solicitudes: " + cantidad);
        lblSumaValores.setText("Valor total acumulado: " + formatoMoneda.format(sumaTotal));
    }

    @FXML
    private void handleNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarSolicitud() {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Debe seleccionar una solicitud de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarSolicitud() {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Debe seleccionar una solicitud de la tabla para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará permanentemente la orden de "
                + seleccionada.getCliente().getNombre() + ".");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRecargar() {
        cargarDatosDesdeBD();
    }

    private void abrirFormulario(OrdenDecoracion ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormularioOrden.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.setRepository(repository);
            controller.setClientesDisponibles(repository.obtenerTodosLosClientes());
            controller.setOnGuardadoExitoso(this::cargarDatosDesdeBD);

            if (ordenAEditar != null) {
                controller.cargarOrdenParaEdicion(ordenAEditar);
            }

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(ordenAEditar == null ? "Nueva Solicitud" : "Editar Solicitud " + ordenAEditar.getCodigo());
            modal.setScene(scene);
            modal.showAndWait();

        } catch (IOException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}