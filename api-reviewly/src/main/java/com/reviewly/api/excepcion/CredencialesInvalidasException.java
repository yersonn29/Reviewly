package com.reviewly.api.excepcion;

/**
 * Se lanza cuando el correo o la contrasena no coinciden con un usuario activo.
 * El manejador global la traduce a una respuesta HTTP 401.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
