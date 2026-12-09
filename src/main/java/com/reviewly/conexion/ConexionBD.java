package com.reviewly.conexion;

import com.reviewly.configuracion.ConfiguracionBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Punto unico de conexion a MySQL mediante JDBC.
 * Se reutiliza una sola conexion durante la ejecucion del programa.
 */
public final class ConexionBD {

    private static Connection conexion;

    private ConexionBD() {
        // Clase de utilidades: no se instancia.
    }

    public static synchronized Connection obtenerConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(
                    ConfiguracionBD.obtenerUrl(),
                    ConfiguracionBD.obtenerUsuario(),
                    ConfiguracionBD.obtenerClave());
        }
        return conexion;
    }

    public static synchronized void cerrarConexion() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException excepcion) {
                System.err.println("No se pudo cerrar la conexion: " + excepcion.getMessage());
            } finally {
                conexion = null;
            }
        }
    }
}
