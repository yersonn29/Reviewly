package com.reviewly.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilidad para no almacenar la contrasena en texto plano.
 * Se aplica SHA-256; en un entorno real se recomienda un algoritmo con sal (BCrypt).
 */
public final class SeguridadUtil {

    private SeguridadUtil() {
        // Clase de utilidades: no se instancia.
    }

    public static String cifrarContrasena(String contrasena) {
        try {
            MessageDigest digesto = MessageDigest.getInstance("SHA-256");
            byte[] hash = digesto.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexadecimal = new StringBuilder();
            for (byte valor : hash) {
                hexadecimal.append(String.format("%02x", valor));
            }
            return hexadecimal.toString();
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM.", excepcion);
        }
    }
}
