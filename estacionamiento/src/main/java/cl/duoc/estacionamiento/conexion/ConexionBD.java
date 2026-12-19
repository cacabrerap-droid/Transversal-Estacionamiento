package cl.duoc.estacionamiento.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/estacionamiento";
    private static final String USUARIO = "root";
    // La clave se lee de la variable de entorno DB_CLAVE para no publicarla en Git.
    private static final String CLAVE = System.getenv().getOrDefault("DB_CLAVE", "");

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection con) throws SQLException {
        if (con != null) {
            con.close();
        }
    }
}
