package cl.duoc.hotelcordillera.dao.impl;

import cl.duoc.hotelcordillera.dao.HuespedDAO;
import cl.duoc.hotelcordillera.dao.PersistenciaException;
import cl.duoc.hotelcordillera.dao.ReservaDAO;
import cl.duoc.hotelcordillera.database.ConexionBD;
import cl.duoc.hotelcordillera.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {
    // =============================================
    // CONEXION CON DAO HUESPED
    // =============================================
    private final HuespedDAO huespedDAO;
    public ReservaDAOImpl() {
        this.huespedDAO = new HuespedDAOImpl();
    }
    // =============================================
    // INSTRUCCIONES SQL
    // =============================================
    /** Instrucción SQL para recuperar todas las reservas de la base de datos */
    private static final String SQL_OBTENER_TODOS =
            """
            SELECT h.id_huesped, t.descripcion, r.codigo, r.estado, r.fecha_ingreso, r.fecha_salida, 
            r.cantidad_huesped, r.nro_habitacion, r.cantidad_camas, r.tipo_cama, r.cama_adicional 
            FROM reserva r JOIN tipo_reserva t ON t.id_tipo = r.id_tipo
            INNER JOIN huesped h ON h.id_huesped = r.id_huesped
            ORDER BY r.codigo
            """;

    /** Instrucción SQL para insertar una reserva en la base de datos <p>
     *  Utiliza el nombre del tipo de reserva para asociar el id_tipo*/
    private static final String SQL_INSERTAR_RESERVA =
            """
            INSERT INTO reserva (codigo, id_tipo, id_huesped, fecha_ingreso, fecha_salida, 
            cantidad_huesped, nro_habitacion, cantidad_camas, tipo_cama, cama_adicional) 
            VALUES (?, (SELECT id_tipo FROM tipo_reserva WHERE descripcion = ?), ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    /** Instrucción SQL para actualizar los datos de una reserva por su id<p>
     *  No actualiza el id, estado de la reserva ni huésped asociado*/
    private static final String SQL_ACTUALIZAR_RESERVA =
            """
            UPDATE reserva SET cantidad_huesped = ?, nro_habitacion = ?, cantidad_camas = ?, 
            tipo_cama = ?, cama_adicional = ? 
            WHERE codigo = ?
            """;

    /** Instrucción SQL para eliminar una resera por su id*/
    private static final String SQL_ELIMINAR_RESERVA =
            "DELETE FROM reserva WHERE codigo = ?";

    /** Instrucción SQL para buscar una reserva por su codigo asociado */
    private static final String SQL_OBTENER_RESERVA =
            """
            SELECT h.id_huesped, t.descripcion, r.codigo, r.estado, r.fecha_ingreso, r.fecha_salida, 
            r.cantidad_huesped, r.nro_habitacion, r.cantidad_camas, r.tipo_cama, r.cama_adicional 
            FROM reserva r JOIN tipo_reserva t ON t.id_tipo = r.id_tipo 
            INNER JOIN huesped h ON h.id_huesped = r.id_huesped 
            WHERE codigo = ?
            """;

    /** Instrucción SQL para actualizar el estado de una reserva
     * según su código*/
    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE reserva SET estado = ? WHERE codigo = ?";

    /** Instrucción SQL para contar si una reserva está
     * siendo utilizada en una determinada fecha*/
    private static final String SQL_VERIFICAR_HABITACION =
            """
            SELECT COUNT(*) 
            FROM reserva
            WHERE nro_habitacion = ? 
            AND estado <> 'CANCELADA' 
            AND fecha_ingreso < ? 
            AND fecha_salida > ?
            """;

    /** Instrucción SQL para contar la cantidad de reservas
     * que no se encuentren finalizadas*/
    private static final String SQL_CONTAR_RESERVAS_ACTIVAS =
            """
            SELECT COUNT(*)
            FROM reserva
            WHERE id_huesped = ?
            AND (SELECT id_tipo FROM tipo_reserva WHERE descripcion = ?)
            AND estado <> 'FINALIZADA'
            """;

    /** Instrucción SQL para contar la cantidad de reservas
     * asociadas a un huésped*/
    private static final String SQL_CONTAR_RESERVAS_POR_HUESPED =
            """
            SELECT COUNT(*)
            FROM reserva
            WHERE id_huesped = ?
            """;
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
    // MÉTODO PARA OBTENER TODAS LAS RESERVAS
    // =============================================
    @Override
    public List<Reserva> obtenerReservas() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                Huesped huesped = huespedDAO.obtenerPorID(rs.getInt("id_huesped"));
                String tipo = rs.getString("descripcion");
                String codigo = rs.getString("codigo");
                EstadoReserva estado = EstadoReserva.valueOf(rs.getString("estado"));
                LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();
                LocalDate fechaSalida = rs.getDate("fecha_salida").toLocalDate();
                int cantidadHuesped = rs.getInt("cantidad_huesped");
                int nroHabitacion = rs.getInt("nro_habitacion");
                int cantidadCamas = rs.getInt("cantidad_camas");
                Reserva reserva;
                if (ReservaIndividual.TIPO.equals(tipo)) {
                    TipoCama tipoCama = TipoCama.valueOf(rs.getString("tipo_cama"));
                    reserva = new ReservaIndividual(codigo, huesped, fechaIngreso, fechaSalida,
                            cantidadHuesped, nroHabitacion, cantidadCamas, tipoCama);
                } else if (ReservaFamiliar.TIPO.equals(tipo)) {
                    reserva = new ReservaFamiliar(codigo, huesped, fechaIngreso, fechaSalida,
                            cantidadHuesped, nroHabitacion, cantidadCamas, rs.getBoolean("cama_adicional"));
                } else {
                    throw new PersistenciaException("Tipo de reserva no identificada");
                }
                reserva.setEstado(estado);
                reservas.add(reserva);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las reservas de la bases de datos", e);
        }
        return reservas;
    }
    // =============================================
    // MÉTODO PARA INSERTAR UNA RESERVA
    // =============================================
    @Override
    public void insertarReserva(Reserva reserva, Connection conexion) throws PersistenciaException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_RESERVA)) {
            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setInt(3, reserva.getHuesped().getId());
            ps.setDate(4, java.sql.Date.valueOf(reserva.getFechaIngreso()));
            ps.setDate(5, java.sql.Date.valueOf(reserva.getFechaSalida()));
            ps.setInt(6, reserva.getCantidadHuesped());
            ps.setInt(7, reserva.getNumeroHabitacion());
            ps.setInt(8, reserva.getCantidadCamas());
            asignarDatosReserva(ps, 9, reserva);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar la reserva en la base de datos", e);
        }
    }

    // =============================================
    // MÉTODO PARA ACTUALIZAR UNA RESERVA
    // =============================================
    @Override
    public void actualizarReserva(Reserva reserva) throws PersistenciaException {
        int filasModificadas;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_RESERVA)) {
            ps.setInt(1, reserva.getCantidadHuesped());
            ps.setInt(2, reserva.getNumeroHabitacion());
            ps.setInt(3, reserva.getCantidadCamas());
            asignarDatosReserva(ps, 4, reserva);
            ps.setString(6, reserva.getCodigo());
            filasModificadas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar la reserva", e);
        }
        if (filasModificadas == 0) {
            throw new PersistenciaException("No fue posible modificar la reserva: No existe en la base de datos");
        }
    }
    // =============================================
    // MÉTODO PARA ELIMINAR UNA RESERVA
    // =============================================
    @Override
    public void eliminarReserva(Connection conn, String codigo) throws PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR_RESERVA)) {
            ps.setString(1, codigo);
            int filasEliminadas = ps.executeUpdate();
            if (filasEliminadas == 0) {
                throw new PersistenciaException(
                        "No se encontró la reserva con el código indicado"
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la reserva", e);
        }
    }
    // =============================================
    // MÉTODO PARA OBTENER UNA RESERVA POR SU CÓDIGO
    // =============================================
    public Reserva obtenerPorCodigo(String codigoReserva) throws PersistenciaException {
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_RESERVA)) {
            ps.setString(1, codigoReserva);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Huesped huesped = huespedDAO.obtenerPorID(rs.getInt("id_huesped"));
                    String tipo = rs.getString("descripcion");
                    String codigo = rs.getString("codigo");
                    EstadoReserva estado = EstadoReserva.valueOf(rs.getString("estado"));
                    LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();
                    LocalDate fechaSalida = rs.getDate("fecha_salida").toLocalDate();
                    int cantidadHuesped = rs.getInt("cantidad_huesped");
                    int nroHabitacion = rs.getInt("nro_habitacion");
                    int cantidadCamas = rs.getInt("cantidad_camas");
                    Reserva reserva;
                    if (ReservaIndividual.TIPO.equals(tipo)) {
                        TipoCama tipoCama = TipoCama.valueOf(rs.getString("tipo_cama"));
                        reserva = new ReservaIndividual(codigo, huesped, fechaIngreso, fechaSalida,
                                cantidadHuesped, nroHabitacion, cantidadCamas, tipoCama);
                    } else if (ReservaFamiliar.TIPO.equals(tipo)) {
                        reserva = new ReservaFamiliar(codigo, huesped, fechaIngreso, fechaSalida,
                                cantidadHuesped, nroHabitacion, cantidadCamas, rs.getBoolean("cama_adicional"));
                    } else {
                        throw new PersistenciaException("Tipo de reserva no identificada");
                    }
                    reserva.setEstado(estado);
                    return reserva;
                } else {
                    throw new PersistenciaException("No se encontró la reserva con código (" + codigoReserva +
                            ") en la base de datos");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la reserva de la base de datos", e);
        }
    }
    // =============================================
    // MÉTODO PARA ACTUALIZAR EL ESTADO DE UNA RESERVA
    // =============================================
    public void actualizarEstado(String codigo, EstadoReserva nuevoEstado) {
        int filaModificada;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo);
            filaModificada = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar el estado de la reserva", e);
        }
        if (filaModificada == 0) {
            throw new PersistenciaException("No fue posible modificar la reserva: No existe en la base de datos");
        }
    }
    // =============================================
    // MÉTODO DE COMPROBACIÓN DE HABITACIÓN DISPONIBLE
    // =============================================
    @Override
    public boolean existeReservaEnFechas(int numeroHabitacion, LocalDate fechaIngreso, LocalDate fechaSalida, Connection conexion
    ) throws PersistenciaException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_VERIFICAR_HABITACION)) {
            ps.setInt(1, numeroHabitacion);
            ps.setDate(2, Date.valueOf(fechaSalida));
            ps.setDate(3, Date.valueOf(fechaIngreso));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al consultar disponibilidad", e
            );
        }
        return false;
    }
    // =============================================
    // MÉTODO PARA CONTAR RESERVAS ACTIVAS
    // =============================================
    @Override
    public int contarReservasActivasPorTipo(int idHuesped, String tipoReserva, Connection conexion) throws PersistenciaException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_RESERVAS_ACTIVAS)) {
            ps.setInt(1, idHuesped);
            ps.setString(2, tipoReserva);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al contar las reservas activas del huésped", e
            );
        }
        return 0;
    }
    // =============================================
    // MÉTODO PARA CONTAR RESERVAS DE HUÉSPED
    // =============================================
    @Override
    public int contarReservasPorHuesped(Connection conn, int idHuesped)
            throws PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_CONTAR_RESERVAS_POR_HUESPED)) {
            ps.setInt(1, idHuesped);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las reservas del huésped", e);
        }
        return 0;
    }
    // =============================================
    // MÉTODO PARA ASIGNAR DATOS SEGÚN TIPO RESERVA
    // =============================================
    private void asignarDatosReserva(PreparedStatement ps, int posicion, Reserva reserva) throws SQLException {
        if (reserva instanceof ReservaIndividual reservaI) {
            ps.setString(posicion, reservaI.getTipoCama().name());
            ps.setNull(posicion + 1, Types.NULL);
        } else if (reserva instanceof ReservaFamiliar reservaF) {
            ps.setNull(posicion, Types.NULL);
            ps.setBoolean(posicion + 1, reservaF.isCamaAdicional());
        }
    }
    // =============================================
    // MÉTODO PARA CONTAR RESERVAS DE HUÉSPED
    // =============================================
    @Override
    public int contarReservasPorHuesped(int idHuesped) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_RESERVAS_POR_HUESPED)) {
            ps.setInt(1, idHuesped);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al contar las reservas del huésped", e
            );
        }
        return 0;
    }
}
