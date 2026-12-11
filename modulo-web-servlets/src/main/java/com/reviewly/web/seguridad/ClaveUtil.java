package com.reviewly.web.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cifrado de contrasenas con SHA-256.
 *
 * <p>Se aplica el mismo criterio del modulo JDBC de la AA2-EV01: la contrasena
 * no se guarda ni se muestra en texto plano. Para una aplicacion en produccion
 * conviene BCrypt o Argon2, que agregan sal aleatoria; aqui se mantiene SHA-256
 * por coherencia con el modulo anterior y porque es lo que se explico en clase.</p>
 */
public final class ClaveUtil {

    private ClaveUtil() {
        // Utilidad: no se instancia.
    }

    /**
     * Calcula el resumen hexadecimal de una contrasena.
     *
     * @param contrasena texto plano escrito por el usuario
     * @return 64 caracteres hexadecimales
     */
    public static String cifrar(String contrasena) {
        if (contrasena == null) {
            throw new IllegalArgumentException("La contrasena no puede ser nula");
        }
        try {
            MessageDigest digesto = MessageDigest.getInstance("SHA-256");
            byte[] resumen = digesto.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            return aHexadecimal(resumen);
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("La maquina virtual no ofrece SHA-256", excepcion);
        }
    }

    /**
     * Compara una contrasena escrita por el usuario con el valor almacenado.
     *
     * @param contrasena texto plano
     * @param almacenada valor cifrado que esta en la base de datos
     * @return true cuando coinciden
     */
    public static boolean coinciden(String contrasena, String almacenada) {
        if (contrasena == null || almacenada == null) {
            return false;
        }
        return cifrar(contrasena).equalsIgnoreCase(almacenada);
    }

    /** Convierte los bytes del resumen en texto hexadecimal. */
    private static String aHexadecimal(byte[] bytes) {
        StringBuilder texto = new StringBuilder(bytes.length * 2);
        for (byte valor : bytes) {
            texto.append(String.format("%02x", valor));
        }
        return texto.toString();
    }
}
