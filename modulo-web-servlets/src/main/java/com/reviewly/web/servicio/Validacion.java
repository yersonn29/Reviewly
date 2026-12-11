package com.reviewly.web.servicio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resultado de validar un formulario.
 *
 * <p>Acumula un mensaje por campo para que la pagina pueda marcar cada entrada
 * en rojo y conservar lo que el usuario ya habia escrito.</p>
 */
public final class Validacion {

    private final Map<String, String> errores = new LinkedHashMap<>();

    /**
     * Registra el primer error de un campo. Si el campo ya tenia uno se conserva,
     * porque mostrar dos mensajes sobre la misma entrada confunde.
     *
     * @param campo   nombre del campo del formulario
     * @param mensaje texto que vera el usuario
     */
    public void agregar(String campo, String mensaje) {
        errores.putIfAbsent(campo, mensaje);
    }

    /** @return true cuando no se registro ningun error */
    public boolean esValida() {
        return errores.isEmpty();
    }

    /** @return copia de solo lectura de los errores, por campo */
    public Map<String, String> getErrores() {
        return Collections.unmodifiableMap(errores);
    }

    /**
     * Devuelve el mensaje de un campo.
     *
     * @param campo nombre del campo
     * @return el mensaje o cadena vacia cuando no hay error
     */
    public String get(String campo) {
        return errores.getOrDefault(campo, "");
    }

    /** Cantidad total de errores encontrados. */
    public int cantidad() {
        return errores.size();
    }
}
