package com.reviewly.web.configuracion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrica de conexiones a la base de datos reviewly.
 *
 * <p>Los parametros se leen de {@code config.properties} y se pueden reemplazar
 * con las variables de entorno {@code BD_URL}, {@code BD_USUARIO} y
 * {@code BD_CLAVE}, de modo que el mismo jar sirve en otra maquina sin recompilar.</p>
 */
public final class ConexionBD {

    private static final String ARCHIVO = "config.properties";
    private static final Properties CONFIGURACION = cargarConfiguracion();

    private ConexionBD() {
        // Utilidad: no se instancia.
    }

    /**
     * Abre una conexion nueva. El llamador es responsable de cerrarla
     * (se usa try-with-resources en los repositorios).
     *
     * @return conexion activa a MySQL
     * @throws SQLException si el servidor no responde o las credenciales fallan
     */
    public static Connection obtener() throws SQLException {
        String url = valor("BD_URL", "bd.url");
        String usuario = valor("BD_USUARIO", "bd.usuario");
        String clave = valor("BD_CLAVE", "bd.clave");
        return DriverManager.getConnection(url, usuario, clave);
    }

    /** Lee un parametro: primero la variable de entorno, luego el archivo. */
    private static String valor(String variableEntorno, String claveArchivo) {
        String delEntorno = System.getenv(variableEntorno);
        if (delEntorno != null && !delEntorno.isBlank()) {
            return delEntorno;
        }
        String delArchivo = CONFIGURACION.getProperty(claveArchivo);
        if (delArchivo == null || delArchivo.isBlank()) {
            throw new IllegalStateException("Falta el parametro " + claveArchivo + " en " + ARCHIVO);
        }
        return delArchivo;
    }

    /** Carga el archivo de configuracion desde el classpath. */
    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontro " + ARCHIVO + " en el classpath del proyecto.");
            }
            propiedades.load(entrada);
            return propiedades;
        } catch (IOException excepcion) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, excepcion);
        }
    }
}
