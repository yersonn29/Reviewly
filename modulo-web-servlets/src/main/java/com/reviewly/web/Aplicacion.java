package com.reviewly.web;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Punto de entrada del modulo web.
 *
 * <p>Levanta un contenedor Tomcat embebido y publica la carpeta
 * {@code src/main/webapp}, que contiene los JSP, el CSS y el descriptor
 * {@code WEB-INF/web.xml} con los servlets. Se eligio un contenedor embebido
 * para que el proyecto se ejecute con un solo comando, sin instalar un servidor
 * aparte; el mismo contenido se puede copiar a un Tomcat independiente.</p>
 */
public final class Aplicacion {

    /** Puerto HTTP por defecto; se puede cambiar con -Dpuerto=9090. */
    private static final int PUERTO_POR_DEFECTO = 8080;

    /** Carpeta de trabajo del contenedor (archivos temporales de Jasper). */
    private static final String CARPETA_BASE = "target/tomcat";

    private Aplicacion() {
        // Clase de arranque: no se instancia.
    }

    /**
     * Inicia el servidor y deja el hilo principal esperando peticiones.
     *
     * @param argumentos no se usan; la configuracion va por propiedades del sistema
     * @throws Exception si el puerto esta ocupado o la carpeta web no existe
     */
    public static void main(String[] argumentos) throws Exception {
        int puerto = Integer.parseInt(System.getProperty("puerto", String.valueOf(PUERTO_POR_DEFECTO)));
        Path carpetaWeb = resolverCarpetaWeb();

        Path base = Paths.get(CARPETA_BASE).toAbsolutePath();
        Files.createDirectories(base);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(base.toString());
        tomcat.setPort(puerto);
        tomcat.getConnector();

        // Al publicar la carpeta, Tomcat lee WEB-INF/web.xml y registra los
        // servlets con las rutas declaradas alli.
        Context contexto = tomcat.addWebapp("", carpetaWeb.toAbsolutePath().toString());

        // Los servlets y el modelo viven en el classpath del jar; el cargador
        // de clases del contexto debe verlos para resolverlos y para que los
        // JSP puedan importarlos.
        contexto.setParentClassLoader(Aplicacion.class.getClassLoader());

        tomcat.start();
        System.out.println("Modulo web de Reviewly disponible en http://localhost:" + puerto);
        tomcat.getServer().await();
    }

    /**
     * Ubica la carpeta que contiene las paginas JSP y los archivos estaticos.
     *
     * <p>Primero se respeta la propiedad {@code webapp.dir}; si no se indica, se
     * busca {@code target/webapp} y, por ultimo, {@code src/main/webapp}, que es
     * la ubicacion del codigo fuente.</p>
     */
    private static Path resolverCarpetaWeb() {
        String indicada = System.getProperty("webapp.dir");
        if (indicada != null && !indicada.isBlank()) {
            return validarCarpeta(Paths.get(indicada).toAbsolutePath());
        }

        Path empaquetada = Paths.get("target", "webapp").toAbsolutePath();
        if (Files.isDirectory(empaquetada)) {
            return empaquetada;
        }

        return validarCarpeta(Paths.get("src", "main", "webapp").toAbsolutePath());
    }

    /** Comprueba que la carpeta web exista y tenga al menos el index. */
    private static Path validarCarpeta(Path carpeta) {
        File index = carpeta.resolve("index.jsp").toFile();
        if (!index.isFile()) {
            throw new IllegalStateException(
                    "No se encontro " + index.getAbsolutePath()
                            + ". Ejecute la aplicacion desde la raiz del proyecto.");
        }
        return carpeta;
    }
}
