package com.reviewly.api.excepcion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Traduce las excepciones de la aplicacion a respuestas HTTP uniformes.
 *
 * Con esto el front-end recibe siempre la misma estructura (RespuestaError)
 * sin importar el tipo de fallo que se haya producido.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    private static final Logger REGISTRO = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    /** Recurso inexistente: 404. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<RespuestaError> manejarNoEncontrado(RecursoNoEncontradoException excepcion) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(RespuestaError.de(HttpStatus.NOT_FOUND.value(), excepcion.getMessage()));
    }

    /** Regla de negocio incumplida: 400. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<RespuestaError> manejarReglaNegocio(ReglaNegocioException excepcion) {
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(HttpStatus.BAD_REQUEST.value(), excepcion.getMessage()));
    }

    /** Credenciales incorrectas: 401. */
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<RespuestaError> manejarCredenciales(CredencialesInvalidasException excepcion) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(RespuestaError.de(HttpStatus.UNAUTHORIZED.value(), excepcion.getMessage()));
    }

    /** Datos que no cumplen las validaciones declaradas en los DTO: 400. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaError> manejarValidacion(MethodArgumentNotValidException excepcion) {
        List<String> detalles = excepcion.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(HttpStatus.BAD_REQUEST.value(), "Hay datos invalidos en la peticion.", detalles));
    }

    /** Violacion de una restriccion de la base de datos: 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespuestaError> manejarIntegridad(DataIntegrityViolationException excepcion) {
        REGISTRO.warn("Violacion de integridad: {}", excepcion.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(RespuestaError.de(HttpStatus.CONFLICT.value(),
                        "La operacion choca con una restriccion de la base de datos."));
    }

    /** Cualquier otro fallo no previsto: 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> manejarGeneral(Exception excepcion) {
        REGISTRO.error("Error no controlado", excepcion);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(RespuestaError.de(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Ocurrio un error inesperado en el servidor."));
    }
}
