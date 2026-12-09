package cl.duoc.hotelcordillera.service;

import cl.duoc.hotelcordillera.dao.impl.ReservaDAOImpl;
import cl.duoc.hotelcordillera.model.Reserva;
import cl.duoc.hotelcordillera.model.ReservaFamiliar;
import cl.duoc.hotelcordillera.model.ReservaIndividual;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ReservaService {
    // ===============================================
    // ATRIBUTO DE ACCESO A RESERVA DAO
    // ===============================================
    private ReservaDAOImpl reservaDAO;
    // ===============================================
    // MÉTODOS CON DAO VALIDADO
    // ===============================================
    public List<Reserva> obtenerTodas() {
        return reservaDAO.obtenerReservas();
    }
    public void registrarReserva(Reserva reserva) {
        validarReserva(reserva);
        reservaDAO.insertarReserva(reserva);
    }
    public void actualizarReserva(Reserva reserva) {
        validarReserva(reserva);
        reservaDAO.actualizarReserva(reserva);
    }
    public void eliminarReserva(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la reserva no es válido");
        }
        reservaDAO.eliminarReserva(id);
    }
    // ===============================================
    // VALIDACIÓN GENERAL
    // ===============================================
    public void validarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula");
        }
        validarCodigo(reserva.getCodigo(), reserva.getFechaIngreso());
        validarFechas(reserva.getFechaIngreso(), reserva.getFechaSalida());
        validarCantidadHuespedes(reserva.getTipo(), reserva.getCantidadHuesped());
        validarNumeroHabitacion(reserva.getNumeroHabitacion());
        validarCantidadCamas(reserva.getTipo(), reserva.getCantidadCamas());
    }
    // ===============================================
    // VALIDACIONES INDIVIDUALES
    // ===============================================
    /** Validación del codigo de reserva <p>
     * Formato preestablecido: RES-AAAA-NNNN*/
    private void validarCodigo(String codigo, LocalDate fecha) {
        //Validación de formato de codigo
        String regex = "^RES-[0-9]{4}-[0-9]{4}$";
        if (codigo == null || !codigo.matches(regex)) {
            throw new IllegalArgumentException("Codigo incorrecto: Formato invalido o incompleto");
        }
        //Validación de fecha del codigo
        if (fecha == null) {
            throw new IllegalArgumentException("Debes ingresar la fecha de inicio obligatoriamente");
        }
        String fechaRegistrada = String.valueOf(fecha.getYear());
        String fechaIngresada = codigo.substring(4, 8);
        if (!fechaIngresada.equals(fechaRegistrada)) {
            throw new IllegalArgumentException("Codigo incorrecto: Fecha del formato invalida");
        }
    }
    /** Validación de la fecha de inicio y salida de la reserva <p>
     * Válida los siguientes aspectos:
     * <ol>
     *     <li>Fecha de salida posterior a la de inicio</li>
     *     <li>Duración de la reserva de 1 a 30 noches máximo</li>
     * </ol>*/
    private void validarFechas(LocalDate fechaIni, LocalDate fechaFin) {
        //Validación de fechas
        if (fechaIni == null || fechaFin == null) {
            throw new IllegalArgumentException("Se debe ingresar una fecha de inicio y salida de la reserva");
        }
        //Validación de fecha de salida posterior a fecha de inicio
        if (fechaIni.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la de inicio");
        }
        //Validación de rango de 1 a 30 noches
        long dias = ChronoUnit.DAYS.between(fechaIni, fechaFin);
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException("La reserva debe tener minimo 1 y maximo 30 noches");
        }
    }
    private void validarCantidadHuespedes(String tipo, int huespedes) {
        //Validación del tipo reserva
        if (tipo == null) {
            throw new IllegalArgumentException("Se debe seleccionar un tipo de reserva obligatoriamente");
        }
        //Verificación de cantidad de huespedes según tipo de reserva
        if (ReservaIndividual.TIPO.equals(tipo)) {
            if (huespedes < 1 || huespedes > 2) {
                throw new IllegalArgumentException("Para Reserva Individual: Minimo 1 y Máximo 2 huespedes");
            }
        } else if (ReservaFamiliar.TIPO.equals(tipo)) {
            if (huespedes < 2 || huespedes > 5) {
                throw new IllegalArgumentException("Para Reserva Familiar: Minimo 2 y Máximo 5 huespedes");
            }
        }
    }
    private void validarNumeroHabitacion(Integer nroHabitacion) {
        if (nroHabitacion == null ||
                !((nroHabitacion >= 101 && nroHabitacion <= 109) ||
                        (nroHabitacion >= 201 && nroHabitacion <= 209) ||
                        (nroHabitacion >= 301 && nroHabitacion <= 309))) {

            throw new IllegalArgumentException(
                    "El número de habitación no es válido"
            );
        }
    }
    private void validarCantidadCamas(String tipo, int cantidadCamas) {
        if (tipo == null) {
            throw new IllegalArgumentException("Se debe seleccionar un tipo de reserva obligatoriamente");
        }
        if (ReservaIndividual.TIPO.equals(tipo)) {
            if (cantidadCamas < 1 || cantidadCamas > 2) {
                throw new IllegalArgumentException("Para Reserva Individual: Minimo 1 y Máximo 2 camas");
            }
        } else if (ReservaFamiliar.TIPO.equals(tipo)) {
            if (cantidadCamas < 2 || cantidadCamas > 4) {
                throw new IllegalArgumentException("Para Reserva Familiar: Minimo 2 y Máximo 4 camas");
            }
        }
    }
}
