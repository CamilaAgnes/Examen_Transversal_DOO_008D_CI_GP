package cl.duoc.tecnorescate_grupo7.controller;

import cl.duoc.tecnorescate_grupo7.dao.OrdenRecuperacionMySQLDAO;
import cl.duoc.tecnorescate_grupo7.dao.SolicitanteMySQLDAO;
import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.OrdenRecuperacion;
import cl.duoc.tecnorescate_grupo7.repository.TecnoRescateRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class TecnoRescateController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<OrdenRecuperacion> tblOrdenes;
    @FXML private TableColumn<OrdenRecuperacion, String> colCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> colTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> colSolicitante;
    @FXML private TableColumn<OrdenRecuperacion, String> colEstado;
    @FXML private TableColumn<OrdenRecuperacion, String> colValor;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private TecnoRescateRepository repository =
            new TecnoRescateRepository(new OrdenRecuperacionMySQLDAO(), new SolicitanteMySQLDAO());

    private ObservableList<OrdenRecuperacion> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> listaFiltrada;

    @FXML
    public void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "RecuperacionDisco", "RecuperacionMemoria"));
        cmbFiltroTipo.setValue("Todos");

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colSolicitante.setCellValueFactory(new PropertyValueFactory<>("nombreSolicitante"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(c -> new SimpleStringProperty("$" + (long) c.getValue().calcularValor()));

        listaFiltrada = new FilteredList<>(listaOrdenes, o -> true);
        tblOrdenes.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());

        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, viejo, sel) -> {
            if (sel != null) {
                mostrarMensaje(sel.obtenerResumen());
            }
        });

        cargarTabla();
    }

    @FXML
    public void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    public void onEditar() {
        OrdenRecuperacion sel = tblOrdenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(sel);
    }

    @FXML
    public void onEliminar() {
        OrdenRecuperacion sel = tblOrdenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione una solicitud de la tabla para eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que desea eliminar la solicitud " + sel.getCodigo() + "?");
        Optional<ButtonType> respuesta = alerta.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(sel.getId());
                cargarTabla();
                mostrarMensaje("Solicitud " + sel.getCodigo() + " eliminada.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenRecuperacion orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnorescate_grupo7/FormularioVista.fxml"));
            Parent raiz = loader.load();

            FormularioController formulario = loader.getController();
            formulario.inicializar(repository, orden);

            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "Nueva solicitud" : "Editar solicitud " + orden.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                cargarTabla();
                mostrarMensaje(formulario.getMensaje());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaOrdenes.setAll(repository.obtenerOrdenes());
            actualizarTotal();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        listaFiltrada.setPredicate(o -> {
            boolean coincideTipo = tipo == null || tipo.equals("Todos") || o.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || o.getCodigo().toLowerCase().contains(texto)
                    || o.getNombreSolicitante().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = repository.calcularValorTotal(listaFiltrada);
        lblTotal.setText(listaFiltrada.size() + " solicitudes · Total: $" + (long) total);
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setTextFill(Color.web("#1b5e20"));
        lblMensaje.setText(texto);
    }

    private void mostrarError(String texto) {
        lblMensaje.setTextFill(Color.web("#c0392b"));
        lblMensaje.setText("Error: " + texto);
    }
}
