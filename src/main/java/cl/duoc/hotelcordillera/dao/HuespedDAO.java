package cl.duoc.hotelcordillera.dao;

import cl.duoc.hotelcordillera.model.Huesped;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface HuespedDAO {
    /**
     * @return Huésped con sus datos, si no lo encuentra retorna null
     * @throws PersistenciaException Si no es posible obtener el
     * huésped de la base de datos
     */
    Huesped obtenerPorID(int id) throws PersistenciaException;

    /**
     * Guarda un huesped, obteniendo sus atributos y insertandolo
     * en la base de datos
     * @throws PersistenciaException Si no es posible insertar
     * el huesped en la base de datos
     */
    int insertarHuesped(Huesped huesped, Connection conexion) throws PersistenciaException;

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

    Huesped obtenerPorRut(String rut, Connection conexion) throws PersistenciaException;
}
