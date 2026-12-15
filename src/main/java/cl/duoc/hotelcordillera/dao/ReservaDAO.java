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
     * Elimina una reserva, mediante su id asociado
     * en la base de datos
     * @throws PersistenciaException Si no es posible eliminar
     * la reserva de la base de datos
     */
    void eliminarReserva(Connection conn, String codigo) throws PersistenciaException;

    Reserva obtenerPorCodigo (String codigo) throws PersistenciaException;

    void actualizarEstado(String codigo, EstadoReserva nuevoEstado) throws PersistenciaException;

    boolean existeReservaEnFechas(int numeroHabitacion, LocalDate fechaIngreso, LocalDate fechaSalida, Connection conexion
    ) throws PersistenciaException;

    int contarReservasActivasPorTipo(int idHuesped, String tipoReserva, Connection conexion) throws PersistenciaException;

    int contarReservasPorHuesped(int idHuesped) throws PersistenciaException;
    int contarReservasPorHuesped(Connection conn, int idHuesped) throws PersistenciaException;
}
