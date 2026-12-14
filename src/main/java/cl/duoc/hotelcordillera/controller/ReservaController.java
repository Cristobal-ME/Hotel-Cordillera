package cl.duoc.hotelcordillera.controller;

import cl.duoc.hotelcordillera.dao.PersistenciaException;
import cl.duoc.hotelcordillera.model.EstadoReserva;
import cl.duoc.hotelcordillera.model.Huesped;
import cl.duoc.hotelcordillera.model.Reserva;
import cl.duoc.hotelcordillera.model.ReservaFamiliar;
import cl.duoc.hotelcordillera.model.ReservaIndividual;
import cl.duoc.hotelcordillera.model.TipoCama;
import cl.duoc.hotelcordillera.service.HuespedService;
import cl.duoc.hotelcordillera.service.ReservaService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ReservaController {
    // =========================================================================
    //                                                              ATRIBUTOS
    // =========================================================================
    // =============================================
    // ATRIBUTO RESERVA SERVICE
    // =============================================
    private final ReservaService reservaService = new ReservaService();
    // =============================================
    // ATRIBUTOS SECCIÓN HUÉSPED
    // =============================================
    @FXML private TitledPane tpHuesped;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    // =============================================
    // ATRIBUTOS SECCIÓN RESERVA
    // =============================================
    @FXML private TitledPane tpReserva;
    @FXML private ComboBox<String> cmbTipoReserva;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dtFechaIngreso;
    @FXML private DatePicker dtFechaSalida;
    @FXML private TextField txtCantidadHuespedes;
    @FXML private TextField txtNumeroHabitacion;
    @FXML private TextField txtCantidadCamas;
    // =============================================
    // ATRIBUTOS SECCIÓN RESERVA INDIVIDUAL
    // =============================================
    @FXML private TitledPane tpReservaIndividual;
    @FXML private ComboBox<String> cmbTipoCama;
    // =============================================
    // ATRIBUTOS SECCIÓN RESERVA FAMILIAR
    // =============================================
    @FXML private TitledPane tpReservaFamiliar;
    @FXML private CheckBox chkCamaAdicional;
    // =============================================
    // ATRIBUTOS TABLEVIEW
    // =============================================
    @FXML private TableView<Reserva> tableViewReserva;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, Integer> colIdHuesped;
    @FXML private TableColumn<Reserva, LocalDate> colIngreso;
    @FXML private TableColumn<Reserva, LocalDate> colSalida;
    @FXML private TableColumn<Reserva, Integer> colNhabitacion;
    @FXML private TableColumn<Reserva, Integer> colNhuespedes;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, Double> colCosto;
    private Reserva reservaEnEdicion;
    private Map<Integer, Integer> reservasPorHuesped = new HashMap<>();
    // =============================================
    // ATRIBUTOS BOTONES
    // =============================================
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    // =============================================
    // LISTA DE RESERVAS
    // =============================================
    private final ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();
    // =========================================================================
    //                                                              MÉTODOS
    // =========================================================================
    // =============================================
    // MÉTODO DE INICIALIZACIÓN
    // =============================================
    @FXML
    public void initialize() {
        cmbTipoReserva.setItems(FXCollections.observableArrayList(
                ReservaFamiliar.TIPO,
                ReservaIndividual.TIPO
        ));

        cmbTipoCama.setItems(FXCollections.observableArrayList(
                TipoCama.INDIVIDUAL.name(),
                TipoCama.MATRIMONIAL.name()
        ));
        cmbTipoReserva.setOnAction(event -> promTexCampos());
        cmbTipoReserva.setOnAction(event -> cambiarCampos());

        colCodigo.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getCodigo()));
        colTipo.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getTipo()));
        colIdHuesped.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getHuesped().getId()));
        colIngreso.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getFechaIngreso()));
        colSalida.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getFechaSalida()));
        colNhabitacion.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getNumeroHabitacion()));
        colNhuespedes.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getCantidadHuesped()));
        colEstado.setCellValueFactory(r -> new SimpleObjectProperty<>(r.getValue().getEstado().name()));
        colCosto.setCellValueFactory(r -> {
            Reserva reserva = r.getValue();
            int idHuesped = reserva.getHuesped().getId();
            int cantidad = reservasPorHuesped.getOrDefault(idHuesped, 0);
            return new SimpleObjectProperty<>(
                    reserva.calcularCostoFinal(cantidad)
            );
        });
        cargarTabla();
        ocultarCampos();
        limpiarCampos();
    }
    // =============================================
    // CARGAR RESERVAS EN LA BASE DE DATOS
    // =============================================
    private void cargarTabla() {
        try {
            listaReservas.setAll(reservaService.obtenerTodas());
            reservasPorHuesped.clear();
            for (Reserva reserva : listaReservas) {
                int idHuesped = reserva.getHuesped().getId();

                if (!reservasPorHuesped.containsKey(idHuesped)) {
                    int cantidad = reservaService.contarReservasPorHuesped(idHuesped);
                    reservasPorHuesped.put(idHuesped, cantidad);
                }
            }
            tableViewReserva.setItems(listaReservas);
        } catch (PersistenciaException e) {
            listaReservas.clear();
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Advertencia",
                    "Error al obtener las reservas"
            );
        }
    }
    // =============================================
    // MENSAJES: MÉTODO DE MENSAJES
    // =============================================
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    // =============================================
    // BOTONES: MÉTODO DE REGISTRO DE RESERVA
    // =============================================
    @FXML
    private void onRegistrar() {
        try {
            if (!validarCampos()) {
                return;
            }
            Huesped huesped = crearHuespedDesdeFormulario();
            Reserva reserva = crearReservaDesdeFormulario(huesped);
            if (reservaEnEdicion == null) {
                reservaService.registrarReserva(reserva);
                mostrarAlerta(Alert.AlertType.INFORMATION,
                        "Éxito", "Reserva registrada exitosamente");
            } else {
                reservaService.actualizarReserva(reserva);
                mostrarAlerta(Alert.AlertType.INFORMATION,
                        "Éxito", "Reserva modificada exitosamente");
            }
            cargarTabla();
            limpiarCampos();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }
    // =============================================
    // BOTONES: MÉTODO DE MODIFICACIÓN DE RESERVA
    // =============================================
    @FXML
    private void onEditar() {
        Reserva seleccionada = tableViewReserva.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Editar",
                    "Selecciona una reserva en la tabla.");
            return;
        }
        reservaEnEdicion = seleccionada;
        asignarDatosEnCampos(reservaEnEdicion);
        desactivarCamposModificacion();
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        btnCancelar.setVisible(true);
    }
    // =============================================
    // BOTONES: MÉTODO DE MODIFICACIÓN DE RESERVA
    // AUXILIAR: ASIGNAR DATOS EN CAMPOS
    // =============================================
    private void asignarDatosEnCampos(Reserva reserva) {
        //Asignar datos de huesped
        txtRut.setText(reserva.getHuesped().getRut());
        txtNombre.setText(reserva.getHuesped().getNombre());
        txtTelefono.setText(reserva.getHuesped().getTelefono());
        txtCorreo.setText(reserva.getHuesped().getCorreo());
        //Asignar datos reserva
        cmbTipoReserva.setValue(reserva.getTipo());
        txtCodigo.setText(reserva.getCodigo());
        dtFechaIngreso.setValue(reserva.getFechaIngreso());
        dtFechaSalida.setValue(reserva.getFechaSalida());
        txtCantidadHuespedes.setText(Integer.toString(reserva.getCantidadHuesped()));
        txtNumeroHabitacion.setText(Integer.toString(reserva.getNumeroHabitacion()));
        txtCantidadCamas.setText(Integer.toString(reserva.getCantidadCamas()));
        //Asignar datos tipos reserva
        if(reserva instanceof ReservaIndividual reservaI) {
            cmbTipoCama.setValue(reservaI.getTipoCama().name());
        } else if (reserva instanceof ReservaFamiliar reservaF) {
            chkCamaAdicional.setSelected(reservaF.isCamaAdicional());
        }
    }
    // =============================================
    // BOTONES: MÉTODO DE MODIFICACIÓN DE RESERVA
    // AUXILIAR: DESACTIVACIÓN DE CAMPOS
    // =============================================
    private void desactivarCamposModificacion() {
        tpHuesped.setDisable(true);
        tpHuesped.getContent().setDisable(true);
        cmbTipoReserva.setDisable(true);
        txtCodigo.setDisable(true);
        dtFechaSalida.setDisable(true);
        dtFechaIngreso.setDisable(true);
    }
    // =============================================
    // BOTONES: MÉTODO DE CANCELACIÓN DE RESERVA
    // =============================================
    @FXML
    private void onCancelar() {
        limpiarCampos();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Edición", "Edición cancelada");
    }
    // =============================================
    // BOTONES: MÉTODO DE ELIMINACIÓN DE RESERVA
    // =============================================
    @FXML
    private void onEliminar() {
        Reserva seleccionada = tableViewReserva.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminar",
                    "Selecciona una reserva en la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar la reserva seleccionada?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                reservaService.eliminarReserva(seleccionada.getCodigo());

                cargarTabla();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminar",
                        "Reserva eliminada correctamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }
    // =============================================
    // BOTONES: MÉTODO DE CAMBIO DE ESTADO DE RESERVA
    // =============================================
    @FXML
    private void onCambiarEstado() {
        Reserva seleccionada = tableViewReserva.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cambiar estado",
                    "Selecciona una reserva en la tabla.");
            return;
        }
         try {
             if (siguenteEstado(seleccionada) == null) {
                 mostrarAlerta(Alert.AlertType.INFORMATION, "Cambiar estado",
                         "La reserva ya se encuentra finalizada");
                 return;
             }
             reservaService.actualizarEstadoReserva(seleccionada.getCodigo(), siguenteEstado(seleccionada));
             cargarTabla();
             mostrarAlerta(Alert.AlertType.INFORMATION, "Cambio de estado",
                     "Cambio de estado realizado exitosamente");
         } catch (Exception e) {
             mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
         }
    }
    // =============================================
    // BOTONES: MÉTODO DE CAMBIO DE ESTADO DE RESERVA
    // AUXILIAR: CAMBIAR AL ESTADO SIGUIENTE
    // =============================================
    public EstadoReserva siguenteEstado(Reserva seleccionada) {
        EstadoReserva estado = seleccionada.getEstado();
        if (estado.equals(EstadoReserva.SOLICITADA)) {
            return EstadoReserva.CONFIRMADA;
        } else if (estado.equals(EstadoReserva.CONFIRMADA)) {
            return EstadoReserva.EN_CURSO;
        } else if (estado.equals(EstadoReserva.EN_CURSO)) {
            return EstadoReserva.FINALIZADA;
        } else {
            return null;
        }
    }
    // =============================================
    // BOTONES: LIMPIEZA DE CAMPOS
    // =============================================
    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }
    // =============================================
    // AUXILIAR: MÉTODO DE VALIDACIÓN DE CAMPOS
    // =============================================
    private boolean validarCampos() {
        if (txtRut.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "El rut no puede ser nulo");
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "El nombre no puede ser nulo");
            return false;
        }
        if (!txtNombre.getText().trim().matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "El nombre solo debe contener letras.");
            txtNombre.requestFocus();
            return false;
        }
        //Validar numero
        if (txtTelefono.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion",
                    "El telefono no puede ser nulo");
            return false;
        }
        //Validar correo
        if (txtCorreo.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion",
                    "El correo no puede ser nulo");
            return false;
        }
        //Validar reserva
        String tipo = cmbTipoReserva.getValue();
        if (tipo == null || tipo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "Selecciona un tipo de reserva.");
            return false;
        }
        //Validacion general
        if (txtCodigo.getText().trim().isEmpty()
                || dtFechaIngreso.getValue() == null
                || dtFechaSalida.getValue() == null
                || txtCantidadHuespedes.getText().trim().isEmpty()
                || txtNumeroHabitacion.getText().trim().isEmpty()
                || txtCantidadCamas.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "Completa todos los datos de la reserva.");
            return false;
        }
       //Validar fechas
        if (dtFechaIngreso == null || dtFechaSalida == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion",
                    "Debes ingresar ambas fechas");
        }
        //Validación de tipos de datos numéricos
        try {
            int huespedes = Integer.parseInt(txtCantidadHuespedes.getText().trim());
            int habitacion = Integer.parseInt(txtNumeroHabitacion.getText().trim());
            int camas = Integer.parseInt(txtCantidadCamas.getText().trim());

            if (huespedes <= 0 || habitacion <= 0 || camas <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                        "Huéspedes, habitación y camas deben ser mayores a 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "Huéspedes, habitación y camas deben ser números enteros.");
            return false;
        }

        if (ReservaIndividual.TIPO.equals(tipo) && cmbTipoCama.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "Selecciona un tipo de cama.");
            return false;
        }
        return true;
    }
    // =============================================
    // AUXILIAR: MÉTODO PARA OCULTAR TIPOS DE RESERVA
    // =============================================
    private void ocultarCampos() {
        tpReservaFamiliar.setVisible(false);
        tpReservaFamiliar.setManaged(false);
        tpReservaIndividual.setVisible(false);
        tpReservaIndividual.setManaged(false);
    }
    // =============================================
    // AUXILIAR: CREA UN OBJETO HUÉSPED
    // =============================================
    private Huesped crearHuespedDesdeFormulario() {
        return new Huesped(
                txtRut.getText().trim(),
                txtNombre.getText().trim(),
                txtTelefono.getText().trim(),
                txtCorreo.getText().trim()
        );
    }
    // =============================================
    // AUXILIAR: CREA UN OBJETO RESERVA
    // =============================================
    private Reserva crearReservaDesdeFormulario(Huesped huesped) {
        String tipo = cmbTipoReserva.getValue();
        String codigo = txtCodigo.getText().trim();
        LocalDate ingreso = dtFechaIngreso.getValue();
        LocalDate salida = dtFechaSalida.getValue();
        int cantHuespedes = Integer.parseInt(txtCantidadHuespedes.getText().trim());
        int numHabitacion = Integer.parseInt(txtNumeroHabitacion.getText().trim());
        int cantCamas = Integer.parseInt(txtCantidadCamas.getText().trim());
        if (ReservaIndividual.TIPO.equals(tipo)) {
            TipoCama tipoCama = TipoCama.valueOf(cmbTipoCama.getValue());
            ReservaIndividual ri = new ReservaIndividual(
                    codigo, huesped, ingreso, salida,
                    cantHuespedes, numHabitacion, cantCamas, tipoCama
            );
            return ri;
        } else {
            boolean camaAdicional = chkCamaAdicional.isSelected();
            ReservaFamiliar rf = new ReservaFamiliar(
                    codigo, huesped, ingreso, salida,
                    cantHuespedes, numHabitacion, cantCamas, camaAdicional
            );
            return rf;
        }
    }
    // =============================================
    // AUXILIAR: LIMPIEZA DE CAMPOS
    // =============================================
    private void limpiarCampos() {
        //Activación de campos
        activarCampos();
        //Datos huésped
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        //Datos reserva
        cmbTipoReserva.getSelectionModel().clearSelection();
        txtCodigo.clear();
        dtFechaIngreso.setValue(null);
        dtFechaIngreso.getEditor().clear();
        dtFechaSalida.setValue(null);
        dtFechaSalida.getEditor().clear();
        txtCantidadHuespedes.clear();
        txtNumeroHabitacion.clear();
        txtCantidadCamas.clear();
        //Datos tipos de reserva
        cmbTipoCama.getSelectionModel().clearSelection();
        chkCamaAdicional.setSelected(false);
        //Selección de tabla
        tableViewReserva.getSelectionModel().clearSelection();
        ocultarCampos();
        //Botones
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        btnCancelar.setVisible(false);
    }
    // =============================================
    // AUXILIAR: PROMPTEXT SEGUN TIPO RESERVA
    // =============================================
    private void promTexCampos(){
        String tipo = cmbTipoReserva.getValue();
        if (tipo == null) {return;}
        if (ReservaIndividual.TIPO.equals(tipo)) {
            txtCantidadHuespedes.setPromptText("1 o 2 Huespedes");
            txtCantidadCamas.setPromptText("1 o 2 Camas");
        } else if(ReservaFamiliar.TIPO.equals(tipo)) {
            txtCantidadHuespedes.setPromptText("2 o 5 Huespedes");
            txtCantidadCamas.setPromptText("2 o 4 Camas");
        }
    }
    // =============================================
    // AUXILIAR: CAMBIO DE CAMPOS SEGUN TIPO RESERVA
    // =============================================
    private void cambiarCampos() {
        String tipo = cmbTipoReserva.getValue();
        if (tipo == null) {
           ocultarCampos();
        }
        if (ReservaFamiliar.TIPO.equals(tipo)) {
            tpReservaFamiliar.setVisible(true);
            tpReservaFamiliar.setManaged(true);
            tpReservaIndividual.setVisible(false);
            tpReservaIndividual.setManaged(false);
        }
        if (ReservaIndividual.TIPO.equals(tipo)) {
            tpReservaIndividual.setVisible(true);
            tpReservaIndividual.setManaged(true);
            tpReservaFamiliar.setVisible(false);
            tpReservaFamiliar.setManaged(false);
        }
    }
    // =============================================
    // AUXILIAR: ACTIVACIÓN DE CAMPOS
    // =============================================
    private void activarCampos() {
        tpHuesped.setDisable(false);
        tpHuesped.getContent().setDisable(false);
        cmbTipoReserva.setDisable(false);
        txtCodigo.setDisable(false);
        dtFechaSalida.setDisable(false);
        dtFechaIngreso.setDisable(false);
    }
}
