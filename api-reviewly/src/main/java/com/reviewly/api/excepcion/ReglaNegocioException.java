package com.reviewly.api.excepcion;

/**
 * Se lanza cuando la peticion es valida en su forma pero incumple una regla
 * del negocio, por ejemplo un correo repetido o una resena sin destino.
 * El manejador global la traduce a una respuesta HTTP 400.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
