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
    // CONSTRUCTOR
    // ===============================================
    public ReservaService() {
        this.huespedService = new HuespedService();
        this.huespedDAO = new HuespedDAOImpl();
        this.reservaDAO = new ReservaDAOImpl();
    }
    // ===============================================
    // MÉTODOS CON DAO VALIDADO
    // ===============================================
    /** @return una lista con las reservas obtenidas
     * de la base de datos.*/
    public List<Reserva> obtenerTodas() {
        return reservaDAO.obtenerReservas();
    }
    /** <p>Registra una reserva en la base de datos.</p>
     <p>Primero válida que los datos de la reserva y del huésped sean válidos.
     Luego válida que la habitación no se encuentre ocupada en el rango de fechas
     seleccionadas, y por último válida que el huésped no haya excedido su límite
     de reservas.</p>
     <p>Para finalizar trata de insertar la reserva y al huésped a la base
     de datos en una misma transacción, en caso de no ser posible se
     cancela la transacción.</p>
     */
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
    /** Actualiza los datos permitidos de una reserva*/
    public void actualizarReserva(Reserva reserva) {
        validarReserva(reserva);
        reservaDAO.actualizarReserva(reserva);
    }
    /** Trata de eliminar una reserva y un huésped en una misma transacción,
     * siempre que el huésped ya no tenga más reservas asociadas en la base de
     * datos. En caso de no poder cumplirse la transacción, cancela la eliminación*/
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
    /** Actualiza el estado de una reserva en la base de datos*/
    public void actualizarEstadoReserva(String codigo, EstadoReserva estado) {
        Reserva reserva = reservaDAO.obtenerPorCodigo(codigo);
        reserva.cambiarEstado(estado);
        reservaDAO.actualizarEstado(codigo, estado);
    }
    /** Verifica que la habitación de una reserva que se va a registrar o actualizar
     * no se encuentre ocupada en la fecha de su estadía.*/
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
    /** Válida que un huésped no haya superado su límite de reservas
     * permitadas, se verifica según el tipo de reserva.*/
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
    /** @return un número con la cantidad de reservas asociadas a un huésped.*/
    public int contarReservasPorHuesped(int idHuesped)
            throws PersistenciaException {
        return reservaDAO.contarReservasPorHuesped(idHuesped);
    }
    /** @return el cálculo del costo total de una reserva*/
    public double calcularCostoFinal(Reserva reserva, int cantidadReservas) {
        return reserva.calcularCostoFinal(cantidadReservas);
    }
    // ===============================================
    // VALIDACIÓN GENERAL
    // ===============================================
    public void validarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("Reserva inválida: La reserva no puede ser nula");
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
            throw new IllegalArgumentException("Código incorrecto: Formato inválido o incompleto");
        }
        //Validación de fecha del codigo
        if (fecha == null) {
            throw new IllegalArgumentException("Código incorrecto: Debes ingresar la fecha de inicio obligatoriamente");
        }
        String fechaRegistrada = String.valueOf(fecha.getYear());
        String fechaIngresada = codigo.substring(4, 8);
        if (!fechaIngresada.equals(fechaRegistrada)) {
            throw new IllegalArgumentException("Código incorrecto: La fecha del formato debe ser la misma de inicio");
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
            throw new IllegalArgumentException("Fechas incorrectas: Se debe ingresar una fecha de inicio y salida de la reserva");
        }
        //Validación de fecha de salida posterior a fecha de inicio
        if (fechaIni.isAfter(fechaFin)) {
            throw new IllegalArgumentException("Fecha incorrecta: La fecha de salida debe ser posterior a la de inicio");
        }
        //Validación de rango de 1 a 30 noches
        long dias = ChronoUnit.DAYS.between(fechaIni, fechaFin);
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException("Fecha incorrecta: La reserva debe tener mínimo 1 y máximo 30 noches");
        }
    }
    /** Validación de la cantidad de huéspedes según el tipo de reserva.
     * Si la reserva es individual se permite mínimo 1 y máximo 2 huéspedes. En caso
     * de ser familiar se permiten mínimo 2 y máximo 5*/
    private void validarCantidadHuespedes(String tipo, int huespedes) {
        //Validación del tipo reserva
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo reserva: Se debe seleccionar un tipo de reserva obligatoriamente");
        }
        //Verificación de cantidad de huespedes según tipo de reserva
        if (ReservaIndividual.TIPO.equals(tipo)) {
            if (huespedes < 1 || huespedes > 2) {
                throw new IllegalArgumentException("Cantidad huéspedes: Para individual mínimo 1 y máximo 2");
            }
        } else if (ReservaFamiliar.TIPO.equals(tipo)) {
            if (huespedes < 2 || huespedes > 5) {
                throw new IllegalArgumentException("Cantidad huéspedes: Para familiar mínimo 2 y máximo 5");
            }
        }
    }
    /** Se válida el numero de la habitación de la reserva*/
    private void validarNumeroHabitacion(Integer nroHabitacion) {
        if (nroHabitacion == null ||
                !((nroHabitacion >= 101 && nroHabitacion <= 109) ||
                        (nroHabitacion >= 201 && nroHabitacion <= 209) ||
                        (nroHabitacion >= 301 && nroHabitacion <= 309))) {

            throw new IllegalArgumentException(
                    "Número de habitación: Se permiten de 101.109 201.209 301.309"
            );
        }
    }
    /** Se válida la cantidad de camas según el tipo de reserva*/
    private void validarCantidadCamas(String tipo, int cantidadCamas) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo reserva: Se debe seleccionar un tipo de reserva obligatoriamente");
        }
        if (ReservaIndividual.TIPO.equals(tipo)) {
            if (cantidadCamas < 1 || cantidadCamas > 2) {
                throw new IllegalArgumentException("Cantidad camas: Para individual mínimo 1 y máximo 2");
            }
        } else if (ReservaFamiliar.TIPO.equals(tipo)) {
            if (cantidadCamas < 2 || cantidadCamas > 4) {
                throw new IllegalArgumentException("Cantidad camas: Para familiar mínimo 2 y máximo 4");
            }
        }
    }
}
