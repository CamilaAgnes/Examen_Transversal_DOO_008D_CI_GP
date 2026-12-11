package cl.duoc.tecnorescate_grupo7.controller;

import cl.duoc.tecnorescate_grupo7.dao.OrdenRecuperacionDAO;
import cl.duoc.tecnorescate_grupo7.dao.OrdenRecuperacionMySQLDAO;
import cl.duoc.tecnorescate_grupo7.dao.SolicitanteDAO;
import cl.duoc.tecnorescate_grupo7.dao.SolicitanteMySQLDAO;
import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;

import java.util.Optional;

public class TecnoRescateController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtGigabytes;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private ComboBox<String> cmbMedio;
    @FXML private ComboBox<String> cmbEntrega;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private CheckBox chkNuevoSolicitante;
    @FXML private TextField txtCodSolicitante;
    @FXML private TextField txtNombreSolicitante;
    @FXML private TextField txtCorreoSolicitante;
    @FXML private Button btnGuardar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<OrdenRecuperacion> tblOrdenes;
    @FXML private TableColumn<OrdenRecuperacion, String> colCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> colTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> colSolicitante;
    @FXML private TableColumn<OrdenRecuperacion, String> colEstado;
    @FXML private TableColumn<OrdenRecuperacion, String> colValor;
    @FXML private Label lblMensaje;

    private OrdenRecuperacionDAO dao = new OrdenRecuperacionMySQLDAO();
    private SolicitanteDAO solicitanteDAO = new SolicitanteMySQLDAO();

    private ObservableList<OrdenRecuperacion> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> listaFiltrada;
    private OrdenRecuperacion ordenEnEdicion = null;

    @FXML
    public void initialize() {

        cmbTipo.setItems(FXCollections.observableArrayList("RecuperacionDisco", "RecuperacionMemoria"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbPrioridad.setItems(FXCollections.observableArrayList("Normal", "Urgente"));
        cmbMedio.setItems(FXCollections.observableArrayList("USB", "SD"));
        cmbEntrega.setItems(FXCollections.observableArrayList("Digital", "Copia fisica"));
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "RecuperacionDisco", "RecuperacionMemoria"));
        cmbFiltroTipo.setValue("Todos");


        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);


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

        onTipoSeleccionado();
        onNuevoSolicitante();
        cargarSolicitantes();
        cargarTabla();
    }


    @FXML
    public void onTipoSeleccionado() {
        boolean esDisco = "RecuperacionDisco".equals(cmbTipo.getValue());
        boolean esMemoria = "RecuperacionMemoria".equals(cmbTipo.getValue());
        txtGigabytes.setDisable(!esDisco);
        cmbPrioridad.setDisable(!esDisco);
        cmbMedio.setDisable(!esMemoria);
        cmbEntrega.setDisable(!esMemoria);
    }


    @FXML
    public void onNuevoSolicitante() {
        boolean nuevo = chkNuevoSolicitante.isSelected();
        cmbSolicitante.setDisable(nuevo);
        txtCodSolicitante.setDisable(!nuevo);
        txtNombreSolicitante.setDisable(!nuevo);
        txtCorreoSolicitante.setDisable(!nuevo);
    }

    @FXML
    public void onGuardar() {
        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de recuperación.");
            }
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            Solicitante solicitante;
            if (chkNuevoSolicitante.isSelected()) {
                solicitante = new Solicitante(txtCodSolicitante.getText().trim(),
                        txtNombreSolicitante.getText().trim(), txtCorreoSolicitante.getText().trim());
            } else {
                solicitante = cmbSolicitante.getValue();
            }

            int id = (ordenEnEdicion == null) ? 0 : ordenEnEdicion.getId();
            String codigo = (ordenEnEdicion == null) ? txtCodigo.getText().trim() : ordenEnEdicion.getCodigo();
            String estado = (ordenEnEdicion == null) ? "Pendiente" : cmbEstado.getValue();

            OrdenRecuperacion orden;
            if (tipo.equals("RecuperacionDisco")) {
                int gigabytes = Integer.parseInt(txtGigabytes.getText().trim());
                orden = new RecuperacionDisco(id, codigo, txtDescripcion.getText(), cantidad, estado,
                        solicitante, gigabytes, cmbPrioridad.getValue());
            } else {
                orden = new RecuperacionMemoria(id, codigo, txtDescripcion.getText(), cantidad, estado,
                        solicitante, cmbMedio.getValue(), cmbEntrega.getValue());
            }
            if (ordenEnEdicion == null) {
                if (dao.existeCodigo(orden.getCodigo())) {
                    throw new IllegalArgumentException("El código " + orden.getCodigo() + " ya está registrado.");
                }
                if (chkNuevoSolicitante.isSelected()) {
                    for (Solicitante s : cmbSolicitante.getItems()) {
                        if (s.getCodigo().equals(solicitante.getCodigo())) {
                            throw new IllegalArgumentException("El solicitante " + s.getCodigo() + " ya existe.");
                        }
                    }
                    solicitanteDAO.insertar(solicitante);
                } else {
                    verificarLimite(solicitante);
                }
                dao.insertar(orden);
                mostrarMensaje("Solicitud " + orden.getCodigo() + " registrada. Valor: $" + (long) orden.calcularValor());
            } else {
                if (!solicitante.getCodigo().equals(ordenEnEdicion.getSolicitante().getCodigo())) {
                    verificarLimite(solicitante);
                }
                dao.actualizar(orden);
                mostrarMensaje("Solicitud " + orden.getCodigo() + " actualizada.");
            }

            limpiarFormulario();
            cargarSolicitantes();
            cargarTabla();
        } catch (NumberFormatException e) {
            mostrarError("La cantidad de equipos y los gigabytes deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    @FXML
    public void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }
    @FXML
    public void onEditar() {
        OrdenRecuperacion sel = tblOrdenes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione una solicitud de la tabla para editar.");
            return;
        }
        ordenEnEdicion = sel;
        cmbTipo.setValue(sel.getTipo());
        txtCodigo.setText(sel.getCodigo());
        txtDescripcion.setText(sel.getDescripcion());
        txtCantidad.setText(String.valueOf(sel.getCantidadEquipos()));
        cmbEstado.setValue(sel.getEstado());
        if (sel instanceof RecuperacionDisco d) {
            txtGigabytes.setText(String.valueOf(d.getGigabytes()));
            cmbPrioridad.setValue(d.getPrioridad());
        } else if (sel instanceof RecuperacionMemoria m) {
            cmbMedio.setValue(m.getMedio());
            cmbEntrega.setValue(m.getEntrega());
        }
        for (Solicitante s : cmbSolicitante.getItems()) {
            if (s.getCodigo().equals(sel.getSolicitante().getCodigo())) {
                cmbSolicitante.setValue(s);
            }
        }
        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);
        cmbEstado.setDisable(false);
        chkNuevoSolicitante.setSelected(false);
        chkNuevoSolicitante.setDisable(true);
        onNuevoSolicitante();
        onTipoSeleccionado();
        btnGuardar.setText("Guardar cambios");
        mostrarMensaje("Editando " + sel.getCodigo());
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
                dao.eliminar(sel.getId());
                cargarTabla();
                mostrarMensaje("Solicitud " + sel.getCodigo() + " eliminada.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }
    private void cargarTabla() {
        try {
            listaOrdenes.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    private void cargarSolicitantes() {
        try {
            cmbSolicitante.setItems(FXCollections.observableArrayList(solicitanteDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    private void verificarLimite(Solicitante s) throws PersistenciaException {
        if (dao.contarPorSolicitante(s.getCodigo()) >= 5) {
            throw new IllegalArgumentException("El solicitante " + s.getNombre()
                    + " ya tiene 5 solicitudes, que es el máximo permitido.");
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
    }
    private void limpiarFormulario() {
        ordenEnEdicion = null;
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtDescripcion.clear();
        txtCantidad.clear();
        txtGigabytes.clear();
        cmbPrioridad.setValue(null);
        cmbMedio.setValue(null);
        cmbEntrega.setValue(null);
        cmbSolicitante.setValue(null);
        txtCodSolicitante.clear();
        txtNombreSolicitante.clear();
        txtCorreoSolicitante.clear();
        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        chkNuevoSolicitante.setSelected(false);
        chkNuevoSolicitante.setDisable(false);
        btnGuardar.setText("Registrar");
        onTipoSeleccionado();
        onNuevoSolicitante();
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