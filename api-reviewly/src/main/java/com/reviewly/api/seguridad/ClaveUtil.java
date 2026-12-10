package com.reviewly.api.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Utilidad para almacenar las contrasenas cifradas.
 *
 * Se aplica SHA-256, el mismo criterio usado en el modulo JDBC de la evidencia
 * AA2-EV01, para que ambos modulos del proyecto manejen las mismas credenciales.
 * En un entorno productivo se recomienda BCrypt con sal.
 */
public final class ClaveUtil {

    private ClaveUtil() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Calcula el resumen SHA-256 de una contrasena y lo devuelve en hexadecimal.
     *
     * @param contrasena texto plano recibido del cliente
     * @return cadena de 64 caracteres en minusculas
     */
    public static String cifrar(String contrasena) {
        try {
            MessageDigest digesto = MessageDigest.getInstance("SHA-256");
            byte[] resumen = digesto.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM", excepcion);
        }
    }
}
