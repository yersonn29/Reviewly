package com.reviewly.configuracion;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Carga los parametros de conexion desde el archivo config.properties.
 * Mantener la configuracion fuera del codigo evita recompilar cuando cambia
 * el servidor, el usuario o la base de datos.
 */
public final class ConfiguracionBD {

    private static final String ARCHIVO = "config.properties";
    private static final Properties PROPIEDADES = new Properties();

    static {
        try (InputStream entrada = ConfiguracionBD.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontro el archivo " + ARCHIVO + " en el classpath.");
            }
            PROPIEDADES.load(entrada);
        } catch (IOException excepcion) {
            throw new IllegalStateException("No fue posible leer " + ARCHIVO, excepcion);
        }
    }

    private ConfiguracionBD() {
        // Clase de utilidades: no se instancia.
    }

    public static String obtenerUrl() {
        return PROPIEDADES.getProperty("bd.url");
    }

    public static String obtenerUsuario() {
        return PROPIEDADES.getProperty("bd.usuario");
    }

    public static String obtenerClave() {
        return PROPIEDADES.getProperty("bd.clave");
    }
}
