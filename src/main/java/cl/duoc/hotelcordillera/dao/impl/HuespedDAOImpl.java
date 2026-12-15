package cl.duoc.hotelcordillera.dao.impl;

import cl.duoc.hotelcordillera.dao.HuespedDAO;
import cl.duoc.hotelcordillera.dao.PersistenciaException;
import cl.duoc.hotelcordillera.database.ConexionBD;
import cl.duoc.hotelcordillera.model.Huesped;
import cl.duoc.hotelcordillera.model.Reserva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HuespedDAOImpl implements HuespedDAO {
    // =============================================
    // INSTRUCCIONES SQL
    // =============================================
    /** Busca un huésped en la base de datos por su id asignado*/
    private static final String SQL_OBTENER_HUESPED_POR_ID =
            """
            SELECT h.id_huesped, h.rut, h.nombre_completo, 
            h.telefono, h.correo 
            FROM huesped h 
            WHERE h.id_huesped = ?
            """;
    /** Inserta un huesped en la base de datos */
    private static final String SQL_INSERTAR_HUESPED =
            "INSERT INTO huesped (rut, nombre_completo, telefono, correo) "
            +"VALUES (?, ?, ?, ?)";
    /** Elimina un huesped de la base de datos*/
    private static final String SQL_ELIMINAR_HUESPED =
            "DELETE FROM huesped WHERE id_huesped = ?";
    /** Busca un huesped por su rut */
    private static final   String SQL_OBTENER_HUESPED_POR_RUT =
            "SELECT * FROM huesped WHERE rut = ?";
    // =========================================================================
    //                                                           MÉTODOS SQL
    // =========================================================================
    // =============================================
    // MÉTODO DE CONEXIÓN A LA BASE DE DATOS
    // =============================================
    private Connection conectar(){
        try {
            return ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos", e);
        }
    }
    // =============================================
    // MÉTODO PARA OBTENER UN HUÉSPED POR ID
    // =============================================
    @Override
    public Huesped obtenerPorID(int id) throws PersistenciaException {
        Huesped huesped = null;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_HUESPED_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String rut = rs.getString("rut");
                    String nombreCompleto = rs.getString("nombre_completo");
                    String telefono = rs.getString("telefono");
                    String correo = rs.getString("correo");
                    huesped = new Huesped(rut, nombreCompleto, telefono, correo);
                    huesped.setId(rs.getInt("id_huesped"));
                } else {
                    throw new PersistenciaException("No se encontro el huesped con ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener el huesped de la base de datos", e);
        }
        return huesped;
    }
    // =============================================
    // MÉTODO PARA INSERTAR UN HUÉSPED
    // =============================================
    @Override
    public int insertarHuesped(Huesped huesped, Connection conexion) throws PersistenciaException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_HUESPED, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, huesped.getRut());
            ps.setString(2, huesped.getNombre());
            ps.setString(3, huesped.getTelefono());
            ps.setString(4, huesped.getCorreo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("No se pudo recuperar el ID asociado al huésped");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible insertar el huesped en la base de datos", e);
        }
    }
    // =============================================
    // MÉTODO PARA ELIMINAR UN HUÉSPED
    // =============================================
    @Override
    public void eliminarHuesped(Connection conn, int id) throws PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR_HUESPED)) {
            ps.setInt(1, id);
            int filasEliminadas = ps.executeUpdate();
            if (filasEliminadas == 0) {
                throw new PersistenciaException(
                        "No se encontró el huésped en la base de datos"
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible eliminar el huésped", e);
        }
    }
    // =============================================
    // MÉTODO PARA OBTENER UN HUÉSPED POR SU RUT
    // =============================================
    @Override
    public Huesped obtenerPorRut(String rut, Connection conexion) throws PersistenciaException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_HUESPED_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Huesped huesped = new Huesped(rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo"));
                    huesped.setId(rs.getInt("id_huesped"));
                    return huesped;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al buscar huésped por RUT", e
            );
        }
        return null;
    }

}
