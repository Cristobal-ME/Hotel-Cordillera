package cl.duoc.hotelcordillera.service;

import cl.duoc.hotelcordillera.dao.HuespedDAO;
import cl.duoc.hotelcordillera.dao.PersistenciaException;
import cl.duoc.hotelcordillera.dao.ReservaDAO;
import cl.duoc.hotelcordillera.dao.impl.HuespedDAOImpl;
import cl.duoc.hotelcordillera.dao.impl.ReservaDAOImpl;
import cl.duoc.hotelcordillera.database.ConexionBD;
import cl.duoc.hotelcordillera.model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ReservaService {
    // ===============================================
    // ATRIBUTO DE ACCESO
    // ===============================================
    private ReservaDAO reservaDAO;
    private HuespedDAO huespedDAO;
    private final HuespedService huespedService;
    // ===============================================
    // ATRIBUTO DE ACCESO
    // ===============================================
    public ReservaService() {
        this.huespedService = new HuespedService();
        this.huespedDAO = new HuespedDAOImpl();
        this.reservaDAO = new ReservaDAOImpl();
    }
    // ===============================================
    // MÉTODOS CON DAO VALIDADO
    // ===============================================
    public List<Reserva> obtenerTodas() {
        return reservaDAO.obtenerReservas();
    }

    public void registrarReserva(Reserva reserva) {
        validarReserva(reserva);
        huespedService.validarHuesped(reserva.getHuesped());
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                Huesped huesped = reserva.getHuesped();
                // Buscar huésped por RUT
                Huesped existente = huespedDAO.obtenerPorRut(huesped.getRut(), conexion);
                if (existente != null) {
                    // Reutilizar el ID del huésped existente
                    huesped.setId(existente.getId());
                } else {
                    // Registrar huésped nuevo
                    int id = huespedDAO.insertarHuesped(huesped, conexion);
                    huesped.setId(id);
                }
                validarDisponibilidad(reserva, conexion);
                validarLimiteReservas(reserva, conexion);
                reservaDAO.insertarReserva(reserva, conexion);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conexion.rollback();
                } catch (SQLException exception) {
                    e.addSuppressed(exception);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible insertar la reserva con el huésped", e
            );
        }
    }
    public void actualizarReserva(Reserva reserva) {
        validarReserva(reserva);
        reservaDAO.actualizarReserva(reserva);
    }
    public void eliminarReserva(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la reserva no es válido");
        }
        try (Connection conn = ConexionBD.getConnection()) {
            // Desactivar autocommit
            conn.setAutoCommit(false);
            try {
                // Obtener la reserva antes de eliminarla
                Reserva reserva = reservaDAO.obtenerPorCodigo(codigo);
                int idHuesped = reserva.getHuesped().getId();
                // Eliminar la reserva
                reservaDAO.eliminarReserva(conn, codigo);
                // Contar las reservas restantes del huésped
                int cantidadReservas = reservaDAO.contarReservasPorHuesped(conn, idHuesped);
                // Si no tiene reservas, eliminar al huésped
                if (cantidadReservas == 0) {
                    huespedDAO.eliminarHuesped(conn, idHuesped);
                }
                // Confirmar transacción
                conn.commit();
            } catch (Exception e) {
                // Revertir operaciones si algo falla
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al eliminar la reserva", e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la transacción de eliminación", e);
        }
    }
    public void actualizarEstadoReserva(String codigo, EstadoReserva estado) {
        Reserva reserva = reservaDAO.obtenerPorCodigo(codigo);
        reserva.cambiarEstado(estado);
        reservaDAO.actualizarEstado(codigo, estado);
    }
    private void validarDisponibilidad(Reserva reserva, Connection conexion)
            throws PersistenciaException {

        boolean ocupada = reservaDAO.existeReservaEnFechas(
                reserva.getNumeroHabitacion(),
                reserva.getFechaIngreso(),
                reserva.getFechaSalida(),
                conexion
        );

        if (ocupada) {
            throw new IllegalArgumentException(
                    "La habitación seleccionada no está disponible "
                            + "para las fechas indicadas."
            );
        }
    }

    private void validarLimiteReservas(Reserva reserva, Connection conexion) {
        int limite;
        String tipo;
        if (reserva instanceof ReservaIndividual ri) {
            limite = 10;
            tipo = ri.getTipo();
        } else if (reserva instanceof ReservaFamiliar rf) {
            limite = 5;
            tipo = rf.getTipo();
        } else {
            throw new IllegalArgumentException(
                    "Tipo de reserva no válido"
            );
        }
        int cantidad = reservaDAO.contarReservasActivasPorTipo(
                reserva.getHuesped().getId(),
                tipo,
                conexion
        );
        if (cantidad >= limite) {
            throw new IllegalArgumentException(
                    "El huésped alcanzó el límite de "
                            + limite + " reservas " + tipo.toLowerCase()
                            + " sin finalizar."
            );
        }
    }
    public double calcularCostoFinal(Reserva reserva)
            throws PersistenciaException {
        int cantidadReservas = reservaDAO.contarReservasPorHuesped(
                reserva.getHuesped().getId()
        );
        return reserva.calcularCostoFinal(cantidadReservas);
    }
    public int contarReservasPorHuesped(int idHuesped)
            throws PersistenciaException {

        return reservaDAO.contarReservasPorHuesped(idHuesped);
    }
    public double calcularCostoFinal(Reserva reserva, int cantidadReservas) {
        return reserva.calcularCostoFinal(cantidadReservas);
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
