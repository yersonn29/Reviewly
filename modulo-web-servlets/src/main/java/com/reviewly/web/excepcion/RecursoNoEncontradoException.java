package com.reviewly.web.excepcion;

/**
 * Se lanza cuando se pide un registro que no existe.
 *
 * <p>El servlet la traduce en una pagina de error con codigo 404.</p>
 */
public class RecursoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
