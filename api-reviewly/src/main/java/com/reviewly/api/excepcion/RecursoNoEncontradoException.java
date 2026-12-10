package com.reviewly.api.excepcion;

/**
 * Se lanza cuando se solicita un recurso que no existe en la base de datos.
 * El manejador global la traduce a una respuesta HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
