package cl.duoc.hotelcordillera.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "";
    private static final String USER = "";
    private static final String PASSWORD = "";

    /** @return Conexion con la base de datos
     * @throws SQLException Si no es posible conectarse*/
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
