package com.reviewly.web.util;

/**
 * Utilidad para escribir texto del usuario dentro de una pagina HTML.
 *
 * <p>Sin este paso, un nombre como {@code <script>alert(1)</script>} se
 * ejecutaria en el navegador de quien abra la lista de usuarios. Por eso todo
 * dato que venga de la base de datos o del formulario se imprime con
 * {@link #html(String)}.</p>
 */
public final class Escapar {

    private Escapar() {
        // Utilidad: no se instancia.
    }

    /**
     * Reemplaza los caracteres con significado en HTML por sus entidades.
     *
     * @param texto valor original; puede ser nulo
     * @return texto seguro para insertar entre etiquetas o en un atributo
     */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
