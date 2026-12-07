package cl.duoc.hotelcordillera.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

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
    private ComboBox<String> cmTipoReserva;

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
}
