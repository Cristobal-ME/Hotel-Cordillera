package cl.duoc.hotelcordillera.controller;

import cl.duoc.hotelcordillera.model.Reserva;
import cl.duoc.hotelcordillera.model.ReservaFamiliar;
import cl.duoc.hotelcordillera.model.ReservaIndividual;
import cl.duoc.hotelcordillera.model.TipoCama;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.LocalDate;

public class ReservaController {
    //Datos Huesped
    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    //Datos Reserva
    @FXML
    private TitledPane tpReserva;

    @FXML
    private TitledPane tpReservaIndividual;

    @FXML
    private TitledPane tpReservaFamiliar;

    @FXML
    private ComboBox<String> cmbTipoReserva;

    @FXML
    private TextField txtCodigo;

    @FXML
    private DatePicker dtFechaIngreso;

    @FXML
    private DatePicker dtFechaSalida;

    @FXML
    private TextField txtCantidadHuespedes;

    @FXML
    private TextField txtNumeroHabitacion;

    @FXML
    private TextField txtCantidadCamas;

    //Reserva Individual
    @FXML
    private ComboBox<String> cmbTipoCama;

    //Reserva Familiar
    @FXML
    private CheckBox chkCamaAdicional;

    //Tablas
    @FXML
    private TableView<Reserva> tableViewReserva;

    @FXML
    private TableColumn<Reserva, Integer> colId;

    @FXML
    private TableColumn<Reserva, String> colCodigo;

    @FXML
    private TableColumn<Reserva, TipoCama> colTipo;

    @FXML
    private TableColumn<Reserva, String> colNombre;

    @FXML
    private TableColumn<Reserva, LocalDate> colIngreso;

    @FXML
    private TableColumn<Reserva, LocalDate> colSalida;

    @FXML
    private TableColumn<Reserva, Integer> colNhabitacion;

    @FXML
    private TableColumn<Reserva, Integer> colNhuespedes;

    //Botones
    @FXML
    private HBox seccionBotones;

    // ===============================================
    // Metodos
    // ===============================================

    //Metodo de inicializacion
    @FXML
    public void initialize() {
        cmbTipoReserva.setItems(FXCollections.observableArrayList(ReservaFamiliar.TIPO, ReservaIndividual.TIPO));

        cmbTipoCama.setItems(FXCollections.observableArrayList(TipoCama.INDIVIDUAL.name(), TipoCama.MATRIMONIAL.name()));

        ocultarCampos();
    }

    //Botones
    @FXML
    private void onRegistrar(){

    }

    @FXML
    private void onEditar(){

    }

    @FXML
    private void onEliminar(){

    }

    //Auxiliar
    private void ocultarCampos(){
        tpReservaFamiliar.setVisible(false);
        tpReservaIndividual.setVisible(false);
        seccionBotones.setVisible(false);
    }
}

