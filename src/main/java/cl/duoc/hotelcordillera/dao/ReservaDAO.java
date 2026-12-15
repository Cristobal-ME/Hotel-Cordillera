package cl.duoc.hotelcordillera.dao;

import cl.duoc.hotelcordillera.model.EstadoReserva;
import cl.duoc.hotelcordillera.model.Huesped;
import cl.duoc.hotelcordillera.model.Reserva;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public interface ReservaDAO {
    /**
     * @return Lista con las reservas registradas, en caso
     * de no haber registradas, retorna null
     * @throws PersistenciaException Si no es posible obtener las
     * reservas registrados
     */
    List<Reserva> obtenerReservas() throws PersistenciaException;

    /**
     * Guarda una reserva, obteniendo sus atributos y insertandola
     * en la base de datos
     * @throws PersistenciaException Si no es posible insertar
     * la reserva en la base de datos
     */
    void insertarReserva(Reserva reserva, Connection conexion) throws PersistenciaException;

    /**
     * Actualiza una reserva, obteniendo los datos modificados
     * para actualizarla en la base de datos
     * @throws PersistenciaException Si no es posible actualizar
     * los datos de la reserva en la base de datos
     */
    void actualizarReserva(Reserva reserva) throws PersistenciaException;

    /**
     * Elimina una reserva, mediante su código asociado
     * en la base de datos
     * @throws PersistenciaException Si no es posible eliminar
     * la reserva de la base de datos
     */
    void eliminarReserva(Connection conn, String codigo) throws PersistenciaException;

    /** Se obtiene una reserva de la base de datos
     * por su código asociado
     * @throws PersistenciaException Si no fue posible obtener
     * la reserva de la base de datos*/
    Reserva obtenerPorCodigo (String codigo) throws PersistenciaException;

    /** Actualiza el estado de una reserva
     * @throws PersistenciaException Si no fue posible modificar su estado
     * de la base de datos*/
    void actualizarEstado(String codigo, EstadoReserva nuevoEstado) throws PersistenciaException;

    /** Verifica si se está ocupando una habitación en un rango de
     * fechas de inicio y termino
     * @throws PersistenciaException Si no fue posible verificar que
     * se está ocupando la habitación*/
    boolean existeReservaEnFechas(int numeroHabitacion, LocalDate fechaIngreso, LocalDate fechaSalida, Connection conexion
    ) throws PersistenciaException;

    /** Cuenta las reservas que no se encuentren finalizadas en la base
     * de datos y devuelve un número con la cantidad
     * @throws PersistenciaException Si no fue posible obtener la
     * cantidad de reservas activas*/
    int contarReservasActivasPorTipo(int idHuesped, String tipoReserva, Connection conexion) throws PersistenciaException;

    /** Cuenta la cantidad de reservas que pertenecen a un huésped
     * mediante del su id
     * @throws PersistenciaException Si no fue posible obtener
     * la cantidad de reservas del huésped*/
    int contarReservasPorHuesped(int idHuesped) throws PersistenciaException;

    /** Cuenta la cantidad de reservas que pertenecen a un huésped
     * mediante del su id y una conexión para una transacción.
     * @throws PersistenciaException Si no fue posible obtener
     * la cantidad de reservas del huésped*/
    int contarReservasPorHuesped(Connection conn, int idHuesped) throws PersistenciaException;
}
