package cl.duoc.bosque_aureo.controller;

import cl.duoc.bosque_aureo.dao.ArriendoDAO;
import cl.duoc.bosque_aureo.dao.ArriendoJdbcDAO;
import cl.duoc.bosque_aureo.dao.PersistenciaException;
import cl.duoc.bosque_aureo.model.Arriendo;
import cl.duoc.bosque_aureo.model.SalaChica;
import cl.duoc.bosque_aureo.model.SalaGrande;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class ArriendoVistaController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbTipoSala;

    @FXML
    private TextField txtEstado;

    @FXML
    private TextField txtHoraInicio;

    @FXML
    private TextField txtCantidadHoras;

    @FXML
    private TextField txtCantidadPersonas;

    @FXML
    private TextField txtTipoActividad;

    @FXML
    private TextField txtModalidad;

    @FXML
    private TextField txtNumeroPlan;

    @FXML
    private TextField txtTipoUso;

    @FXML
    private CheckBox chkUsaPlanMensual;

    @FXML
    private TableView<Arriendo> tblArriendos;

    @FXML
    private TableColumn<Arriendo, String> colCodigo;

    @FXML
    private TableColumn<Arriendo, String> colTipo;

    @FXML
    private TableColumn<Arriendo, String> colEstado;

    @FXML
    private TableColumn<Arriendo, Integer> colHora;

    @FXML
    private TableColumn<Arriendo, Integer> colHoras;

    @FXML
    private TableColumn<Arriendo, Integer> colPersonas;

    @FXML
    private Label lblMensaje;

    private final ArriendoDAO arriendoDAO = new ArriendoJdbcDAO();
    private final ObservableList<Arriendo> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipoSala.setItems(FXCollections.observableArrayList(SalaGrande.TIPO, SalaChica.TIPO));
        cmbTipoSala.getSelectionModel().selectFirst();

        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colHora.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getHoraInicio()).asObject());
        colHoras.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadHoras()).asObject());

        colPersonas.setCellValueFactory(data -> {
            Arriendo arr = data.getValue();
            int personas = 0;
            if (arr instanceof SalaGrande) {
                personas = ((SalaGrande) arr).getCantidadPersonas();
            } else if (arr instanceof SalaChica) {
                personas = ((SalaChica) arr).getCantidadPersonas();
            }
            return new SimpleIntegerProperty(personas).asObject();
        });

        tblArriendos.setItems(datosTabla);
        refrescarTabla();
    }

    @FXML
    private void onGuardar() {
        try {
            Arriendo arriendo = construirArriendoDesdeFormulario();
            arriendoDAO.insertar(arriendo);
            lblMensaje.setText("Arriendo registrado correctamente.");
            refrescarTabla();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Revisa que los campos numéricos contengan números enteros válidos.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Dato inválido: " + e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error de persistencia: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            lblMensaje.setText("Ingresa un código para buscar.");
            return;
        }
        try {
            Arriendo encontrado = arriendoDAO.buscarPorCodigo(codigo);
            if (encontrado == null) {
                lblMensaje.setText("No se encontró un arriendo con código: " + codigo);
                return;
            }
            cargarFormulario(encontrado);
            lblMensaje.setText("Arriendo encontrado: " + codigo);
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al buscar: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        try {
            Arriendo arriendo = construirArriendoDesdeFormulario();
            arriendoDAO.actualizar(arriendo);
            lblMensaje.setText("Arriendo actualizado correctamente.");
            refrescarTabla();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Revisa que los campos numéricos contengan números enteros válidos.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Dato inválido: " + e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            lblMensaje.setText("Ingresa el código del arriendo a eliminar.");
            return;
        }
        try {
            arriendoDAO.eliminarPorCodigo(codigo);
            lblMensaje.setText("Arriendo eliminado correctamente.");
            refrescarTabla();
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        txtCodigo.clear();
        txtEstado.clear();
        txtHoraInicio.clear();
        txtCantidadHoras.clear();
        txtCantidadPersonas.clear();
        txtTipoActividad.clear();
        txtModalidad.clear();
        txtNumeroPlan.clear();
        txtTipoUso.clear();
        chkUsaPlanMensual.setSelected(false);
        cmbTipoSala.getSelectionModel().selectFirst();
        lblMensaje.setText("Formulario limpio.");
    }

    private Arriendo construirArriendoDesdeFormulario() {
        String codigo = txtCodigo.getText().trim();
        String tipoSala = cmbTipoSala.getValue();
        String estado = txtEstado.getText().trim();
        int horaInicio = Integer.parseInt(txtHoraInicio.getText().trim());
        int cantidadHoras = Integer.parseInt(txtCantidadHoras.getText().trim());
        int cantidadPersonas = Integer.parseInt(txtCantidadPersonas.getText().trim());

        if (SalaGrande.TIPO.equals(tipoSala)) {
            String tipoActividad = txtTipoActividad.getText().trim();
            String modalidad = txtModalidad.getText().trim();
            int numeroPlan = Integer.parseInt(txtNumeroPlan.getText().trim());
            return new SalaGrande(codigo, estado, horaInicio, cantidadHoras,
                    tipoActividad, cantidadPersonas, modalidad, numeroPlan);
        } else if (SalaChica.TIPO.equals(tipoSala)) {
            String tipoUso = txtTipoUso.getText().trim();
            boolean usaPlanMensual = chkUsaPlanMensual.isSelected();
            return new SalaChica(codigo, estado, horaInicio, cantidadHoras,
                    tipoUso, cantidadPersonas, usaPlanMensual);
        } else {
            throw new IllegalArgumentException("Selecciona un tipo de sala válido.");
        }
    }

    private void cargarFormulario(Arriendo arriendo) {
        txtCodigo.setText(arriendo.getCodigo());
        cmbTipoSala.setValue(arriendo.getTipo());
        txtEstado.setText(arriendo.getEstado());
        txtHoraInicio.setText(String.valueOf(arriendo.getHoraInicio()));
        txtCantidadHoras.setText(String.valueOf(arriendo.getCantidadHoras()));

        if (arriendo instanceof SalaGrande) {
            SalaGrande sg = (SalaGrande) arriendo;
            txtCantidadPersonas.setText(String.valueOf(sg.getCantidadPersonas()));
            txtTipoActividad.setText(sg.getTipoActividad());
            txtModalidad.setText(sg.getModalidad());
            txtNumeroPlan.setText(String.valueOf(sg.getNumeroPlanMensual()));
            txtTipoUso.clear();
            chkUsaPlanMensual.setSelected(false);
        } else if (arriendo instanceof SalaChica) {
            SalaChica sc = (SalaChica) arriendo;
            txtCantidadPersonas.setText(String.valueOf(sc.getCantidadPersonas()));
            txtTipoUso.setText(sc.getTipoUso());
            chkUsaPlanMensual.setSelected(sc.isUsaPlanMensual());
            txtTipoActividad.clear();
            txtModalidad.clear();
            txtNumeroPlan.clear();
        }
    }

    private void refrescarTabla() {
        try {
            List<Arriendo> lista = arriendoDAO.listarTodos();
            datosTabla.setAll(lista);
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al cargar tabla: " + e.getMessage());
        }
    }
}