package cl.duoc.bosque_aureo.controller;

import cl.duoc.bosque_aureo.dao.ArriendoDAO;
import cl.duoc.bosque_aureo.dao.ArriendoJdbcDAO;
import cl.duoc.bosque_aureo.dao.PersistenciaException;
import cl.duoc.bosque_aureo.model.Arriendo;
import cl.duoc.bosque_aureo.model.SalaChica;
import cl.duoc.bosque_aureo.model.SalaGrande;
import javafx.beans.property.SimpleDoubleProperty;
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
import java.util.UUID;

public class ArriendoVistaController {

    private static final String SIN_PLAN = "Sin plan (Ocasional)";
    private static final String PLAN_1 = "Plan Mensual 1 ($198.000)";
    private static final String PLAN_2 = "Plan Mensual 2 ($343.200)";
    private static final String PLAN_3 = "Plan Mensual 3 ($475.200)";
    private static final String PLAN_4 = "Plan Mensual 4 ($580.800)";

    @FXML
    private ComboBox<String> cmbTipoSala;

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<String> cmbPlanMensual;

    @FXML
    private TextField txtCantidadHoras;

    @FXML
    private TextField txtProfesor;

    @FXML
    private TextField txtTipoActividad;

    @FXML
    private TextField txtHoraInicio;

    @FXML
    private TextField txtCantidadPersonas;

    @FXML
    private TextField txtTipoUso;

    @FXML
    private CheckBox chkUsaPlanMensual;

    @FXML
    private TableView<Arriendo> tblArriendos;

    @FXML
    private TableColumn<Arriendo, String> colSala;

    @FXML
    private TableColumn<Arriendo, String> colEstado;

    @FXML
    private TableColumn<Arriendo, Integer> colHoras;

    @FXML
    private TableColumn<Arriendo, String> colProfesor;

    @FXML
    private TableColumn<Arriendo, String> colActividad;

    @FXML
    private TableColumn<Arriendo, Integer> colHoraInicio;

    @FXML
    private TableColumn<Arriendo, Integer> colPersonas;

    @FXML
    private TableColumn<Arriendo, Double> colCosto;

    @FXML
    private Label lblMensaje;

    private final ArriendoDAO arriendoDAO = new ArriendoJdbcDAO();
    private final ObservableList<Arriendo> datosTabla = FXCollections.observableArrayList();
    private String codigoSeleccionado;

    @FXML
    public void initialize() {
        cmbTipoSala.setItems(FXCollections.observableArrayList(SalaGrande.TIPO, SalaChica.TIPO));
        cmbEstado.setItems(FXCollections.observableArrayList(
                "Disponible", "Arrendado", "Pendiente de pago"
        ));
        cmbPlanMensual.setItems(FXCollections.observableArrayList(
                SIN_PLAN, PLAN_1, PLAN_2, PLAN_3, PLAN_4
        ));

        cmbTipoSala.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorSala(newVal));
        cmbTipoSala.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        cmbPlanMensual.getSelectionModel().selectFirst();
        actualizarCamposPorSala(cmbTipoSala.getValue());

        colSala.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colHoras.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadHoras()).asObject());
        colHoraInicio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getHoraInicio()).asObject());
        colProfesor.setCellValueFactory(data -> new SimpleStringProperty(obtenerProfesor(data.getValue())));
        colActividad.setCellValueFactory(data -> new SimpleStringProperty(obtenerActividad(data.getValue())));
        colPersonas.setCellValueFactory(data -> new SimpleIntegerProperty(obtenerPersonas(data.getValue())).asObject());
        colCosto.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().calcularValorArriendo()).asObject());

        tblArriendos.setItems(datosTabla);
        refrescarTabla();
    }

    private void actualizarCamposPorSala(String tipoSala) {
        boolean esSalaGrande = SalaGrande.TIPO.equals(tipoSala);

        cmbPlanMensual.setDisable(!esSalaGrande);
        if (!esSalaGrande) {
            cmbPlanMensual.getSelectionModel().selectFirst();
        }

        txtTipoUso.setDisable(esSalaGrande);
        chkUsaPlanMensual.setDisable(esSalaGrande);
        if (esSalaGrande) {
            txtTipoUso.clear();
            chkUsaPlanMensual.setSelected(false);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            if (codigo.isEmpty()) {
                codigo = generarCodigoNuevo();
                txtCodigo.setText(codigo);
            }

            Arriendo arriendo = construirArriendoDesdeFormulario(codigo);
            arriendoDAO.insertar(arriendo);
            codigoSeleccionado = arriendo.getCodigo();
            lblMensaje.setText("Arriendo registrado (" + arriendo.getCodigo() + ") - Total: $" + arriendo.calcularValorArriendo());
            refrescarTabla();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Debe ser un número entero.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Dato inválido: " + e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error de persistencia: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        String codigoTexto = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();

        if (codigoTexto.isEmpty() && seleccionado != null) {
            cargarFormulario(seleccionado);
            lblMensaje.setText("Arriendo cargado desde la tabla: " + seleccionado.getCodigo());
            return;
        }

        String criterio = !codigoTexto.isEmpty() ? codigoTexto : obtenerCriterioTexto();
        if (criterio.isEmpty()) {
            lblMensaje.setText("Ingresa un código o selecciona un arriendo en la tabla para buscar.");
            return;
        }

        try {
            Arriendo encontrado = arriendoDAO.buscarPorCodigo(criterio);
            if (encontrado == null) {
                for (int i = 0; i < datosTabla.size(); i++) {
                    Arriendo actual = datosTabla.get(i);
                    if (obtenerActividad(actual).equalsIgnoreCase(criterio)
                            || obtenerProfesorActual().equalsIgnoreCase(criterio)) {
                        encontrado = actual;
                        break;
                    }
                }
            }

            if (encontrado == null) {
                lblMensaje.setText("No se encontró un arriendo para: " + criterio);
                return;
            }

            cargarFormulario(encontrado);
            lblMensaje.setText("Arriendo encontrado: " + encontrado.getCodigo());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al buscar: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        String codigo = obtenerCodigoObjetivo();
        if (codigo.isEmpty()) {
            lblMensaje.setText("Ingresa un código o selecciona un arriendo en la tabla antes de actualizar.");
            return;
        }

        try {
            Arriendo arriendo = construirArriendoDesdeFormulario(codigo);
            arriendoDAO.actualizar(arriendo);
            codigoSeleccionado = arriendo.getCodigo();
            txtCodigo.setText(arriendo.getCodigo());
            lblMensaje.setText("Arriendo actualizado (" + arriendo.getCodigo() + ") - Total: $" + arriendo.calcularValorArriendo());
            refrescarTabla();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Revisa que horas, hora de inicio y cantidad de personas sean números enteros válidos.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Dato inválido: " + e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        String codigo = obtenerCodigoObjetivo();
        if (codigo.isEmpty()) {
            lblMensaje.setText("Ingresa el código o selecciona un arriendo en la tabla para eliminar.");
            return;
        }

        try {
            arriendoDAO.eliminarPorCodigo(codigo);
            if (codigo.equalsIgnoreCase(codigoSeleccionado)) {
                codigoSeleccionado = null;
            }
            lblMensaje.setText("Arriendo eliminado: " + codigo);
            refrescarTabla();
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al eliminar: " + e.getMessage());
        }
    }

    private String obtenerCodigoObjetivo() {
        String codigoTexto = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (!codigoTexto.isEmpty()) {
            return codigoTexto;
        }
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado != null && seleccionado.getCodigo() != null) {
            return seleccionado.getCodigo().trim();
        }
        return codigoSeleccionado == null ? "" : codigoSeleccionado.trim();
    }

    private String obtenerCriterioTexto() {
        String actividad = txtTipoActividad.getText() == null ? "" : txtTipoActividad.getText().trim();
        if (!actividad.isEmpty()) {
            return actividad;
        }
        return obtenerProfesorActual();
    }

    @FXML
    private void onLimpiar() {
        codigoSeleccionado = null;
        cmbTipoSala.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        cmbPlanMensual.getSelectionModel().selectFirst();
        txtCantidadHoras.clear();
        txtProfesor.clear();
        txtTipoActividad.clear();
        txtHoraInicio.clear();
        txtCantidadPersonas.clear();
        txtTipoUso.clear();
        chkUsaPlanMensual.setSelected(false);
        actualizarCamposPorSala(cmbTipoSala.getValue());
        tblArriendos.getSelectionModel().clearSelection();
        lblMensaje.setText("Formulario limpio.");
    }

    private Arriendo construirArriendoDesdeFormulario(String codigo) {
        String tipoSala = cmbTipoSala.getValue();
        String estado = cmbEstado.getValue();
        int horaInicio = Integer.parseInt(txtHoraInicio.getText().trim());
        int cantidadHoras = Integer.parseInt(txtCantidadHoras.getText().trim());
        int cantidadPersonas = Integer.parseInt(txtCantidadPersonas.getText().trim());

        if (SalaGrande.TIPO.equals(tipoSala)) {
            String tipoActividad = txtTipoActividad.getText().trim();
            int numeroPlan = obtenerNumeroPlanSeleccionado();
            String modalidad = numeroPlan > 0 ? "mensual" : "ocasional";
            return new SalaGrande(codigo, estado, horaInicio, cantidadHoras,
                    tipoActividad, cantidadPersonas, modalidad, numeroPlan);
        } else if (SalaChica.TIPO.equals(tipoSala)) {
            String tipoUso = txtTipoUso.getText().trim();
            if (tipoUso.isEmpty()) {
                tipoUso = txtTipoActividad.getText().trim();
            }
            boolean usaPlanMensual = chkUsaPlanMensual.isSelected();
            return new SalaChica(codigo, estado, horaInicio, cantidadHoras,
                    tipoUso, cantidadPersonas, usaPlanMensual);
        } else {
            throw new IllegalArgumentException("Selecciona un tipo de sala válido.");
        }
    }

    private int obtenerNumeroPlanSeleccionado() {
        String seleccion = cmbPlanMensual.getValue();
        if (PLAN_1.equals(seleccion)) {
            return 1;
        }
        if (PLAN_2.equals(seleccion)) {
            return 2;
        }
        if (PLAN_3.equals(seleccion)) {
            return 3;
        }
        if (PLAN_4.equals(seleccion)) {
            return 4;
        }
        return 0;
    }

    private void cargarFormulario(Arriendo arriendo) {
        codigoSeleccionado = arriendo.getCodigo();
        cmbTipoSala.setValue(arriendo.getTipo());
        cmbEstado.setValue(arriendo.getEstado());
        txtHoraInicio.setText(String.valueOf(arriendo.getHoraInicio()));
        txtCantidadHoras.setText(String.valueOf(arriendo.getCantidadHoras()));
        txtProfesor.setText(obtenerProfesor(arriendo));

        if (arriendo instanceof SalaGrande) {
            SalaGrande sg = (SalaGrande) arriendo;
            txtCantidadPersonas.setText(String.valueOf(sg.getCantidadPersonas()));
            txtTipoActividad.setText(sg.getTipoActividad());
            seleccionarPlanEnCombo(sg.getNumeroPlanMensual());
            txtTipoUso.clear();
            chkUsaPlanMensual.setSelected(false);
        } else if (arriendo instanceof SalaChica) {
            SalaChica sc = (SalaChica) arriendo;
            txtCantidadPersonas.setText(String.valueOf(sc.getCantidadPersonas()));
            txtTipoUso.setText(sc.getTipoUso());
            txtTipoActividad.setText(sc.getTipoUso());
            chkUsaPlanMensual.setSelected(sc.isUsaPlanMensual());
            cmbPlanMensual.getSelectionModel().selectFirst();
        }
        actualizarCamposPorSala(cmbTipoSala.getValue());
    }

    private void seleccionarPlanEnCombo(int numeroPlan) {
        if (numeroPlan == 1) {
            cmbPlanMensual.setValue(PLAN_1);
        } else if (numeroPlan == 2) {
            cmbPlanMensual.setValue(PLAN_2);
        } else if (numeroPlan == 3) {
            cmbPlanMensual.setValue(PLAN_3);
        } else if (numeroPlan == 4) {
            cmbPlanMensual.setValue(PLAN_4);
        } else {
            cmbPlanMensual.setValue(SIN_PLAN);
        }
    }

    private String generarCodigoNuevo() {
        return "ARR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private String obtenerProfesorActual() {
        return txtProfesor.getText() == null ? "" : txtProfesor.getText().trim();
    }

    private String generarCodigoSiVacio(String actual) {
        if (actual != null && !actual.isBlank()) {
            return actual;
        }
        return "ARR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private int obtenerPersonas(Arriendo arr) {
        if (arr instanceof SalaGrande) {
            return ((SalaGrande) arr).getCantidadPersonas();
        } else if (arr instanceof SalaChica) {
            return ((SalaChica) arr).getCantidadPersonas();
        }
        return 0;
    }

    private String obtenerActividad(Arriendo arr) {
        if (arr instanceof SalaGrande) {
            return ((SalaGrande) arr).getTipoActividad();
        } else if (arr instanceof SalaChica) {
            return ((SalaChica) arr).getTipoUso();
        }
        return "";
    }

    private String obtenerProfesor(Arriendo arr) {
        return txtProfesor.getText() == null ? "" : txtProfesor.getText().trim();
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