package com.reviewly.web.excepcion;

/**
 * Error de acceso a datos.
 *
 * <p>Envuelve las {@link java.sql.SQLException} para que los servlets no tengan
 * que declarar SQL en su firma y puedan mostrar una pagina de error entendible
 * en lugar de una traza tecnica.</p>
 */
public class DatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
