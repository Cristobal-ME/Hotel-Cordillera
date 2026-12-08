package cl.duoc.hotelcordillera.dao;

import cl.duoc.hotelcordillera.model.Huesped;

import java.sql.SQLException;
import java.util.List;

public interface HuespedDAO {
    /**
     * @return Lista con los huespedes guardados, en caso
     * de no haber regitrados, retorna null
     * @throws PersistenciaException Si no es posible obtener los
     * huespedes registrados
     */
    Huesped obtenerPorID(int id) throws PersistenciaException;

    /**
     * Guarda un huesped, obteniendo sus atributos y insertandolo
     * en la base de datos
     * @throws PersistenciaException Si no es posible insertar
     * el huesped en la base de datos
     */
    void insertarHuesped(Huesped huesped) throws PersistenciaException;

    /**
     * Actualiza un huesped, obteniendo los datos modificados
     * para actualizarlo en la base de datos
     * @throws PersistenciaException Si no es posible actualizar
     * los datos del huesped en la base de datos
     */
    void actualizarDatosHuesped(Huesped huesped) throws PersistenciaException;

    /**
     * Elimina un huesped, mediante su id asociado
     * en la base de datos
     * @throws PersistenciaException Si no es posible eliminar
     * el huesped de la base de datos
     */
    void eliminarHuesped(int id) throws PersistenciaException;
}
