package cl.duoc.tecnorescate_grupo7.controller;

import cl.duoc.tecnorescate_grupo7.exception.PersistenciaException;
import cl.duoc.tecnorescate_grupo7.model.*;
import cl.duoc.tecnorescate_grupo7.repository.TecnoRescateRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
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
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private TecnoRescateRepository repository;
    private OrdenRecuperacion ordenEnEdicion;
    private boolean guardado = false;
    private String mensaje = "";

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("RecuperacionDisco", "RecuperacionMemoria"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbPrioridad.setItems(FXCollections.observableArrayList("Normal", "Urgente"));
        cmbMedio.setItems(FXCollections.observableArrayList("USB", "SD"));
        cmbEntrega.setItems(FXCollections.observableArrayList("Digital", "Copia fisica"));

        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);

        onTipoSeleccionado();
        onNuevoSolicitante();
    }

    public void inicializar(TecnoRescateRepository repository, OrdenRecuperacion orden) {
        this.repository = repository;
        this.ordenEnEdicion = orden;

        try {
            cmbSolicitante.setItems(FXCollections.observableArrayList(repository.obtenerSolicitantes()));
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
            btnGuardar.setDisable(true);
        }

        if (orden != null) {
            precargar(orden);
        }
    }

    public boolean isGuardado() { return guardado; }

    public String getMensaje() { return mensaje; }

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
                repository.registrar(orden, chkNuevoSolicitante.isSelected());
                mensaje = "Solicitud " + orden.getCodigo() + " registrada. Valor: $" + (long) orden.calcularValor();
            } else {
                repository.actualizar(orden, ordenEnEdicion.getSolicitante().getCodigo());
                mensaje = "Solicitud " + orden.getCodigo() + " actualizada.";
            }
            guardado = true;
            cerrar();

        } catch (NumberFormatException e) {
            lblError.setText("La cantidad de equipos y los gigabytes deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    public void onCancelar() {
        cerrar();
    }

    private void precargar(OrdenRecuperacion orden) {
        lblTitulo.setText("Editar solicitud " + orden.getCodigo());
        cmbTipo.setValue(orden.getTipo());
        txtCodigo.setText(orden.getCodigo());
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEquipos()));
        cmbEstado.setValue(orden.getEstado());

        if (orden instanceof RecuperacionDisco d) {
            txtGigabytes.setText(String.valueOf(d.getGigabytes()));
            cmbPrioridad.setValue(d.getPrioridad());
        } else if (orden instanceof RecuperacionMemoria m) {
            cmbMedio.setValue(m.getMedio());
            cmbEntrega.setValue(m.getEntrega());
        }

        for (Solicitante s : cmbSolicitante.getItems()) {
            if (s.getCodigo().equals(orden.getSolicitante().getCodigo())) {
                cmbSolicitante.setValue(s);
            }
        }

        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);
        cmbEstado.setDisable(false);
        chkNuevoSolicitante.setDisable(true);
        onTipoSeleccionado();
        onNuevoSolicitante();
    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }
}
