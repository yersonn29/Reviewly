# Modulo web de usuarios - Reviewly

Modulo del proyecto **Reviewly** que gestiona los usuarios de la plataforma con
**servlets, JSP y JDBC** sobre la tabla `usuario` de la base de datos MySQL.

| Dato | Valor |
|---|---|
| Evidencia | `GA7-220501096-AA2-EV02` - Modulos de software codificados y probados |
| Actividad | `GA7-220501096-AA2` - Aplicar estandares de codificacion |
| Programa | Analisis y desarrollo de software (228118) |
| Aprendiz | Yerson Leonardo Camacho Ruiz |
| Ficha | 3336197 |
| Repositorio | https://github.com/yersonn29/Reviewly |

## 1. Objetivo

Codificar y probar el modulo web del proyecto aplicando lo visto en el componente
formativo: formularios HTML que se envian a un servlet, uso de los metodos GET y
POST, paginas JSP para presentar la respuesta y conexion a la base de datos por
medio de JDBC.

## 2. Artefactos previos que se tuvieron en cuenta

| Artefacto | Donde esta | Como se uso |
|---|---|---|
| Diagrama de clases (clase `Usuario`) | `Fase 2_Planeacion\Guia 4` | Origen de los atributos del modelo |
| Historias de usuario H-01 y H-02 | `Fase 1\GUIA 2` | Reglas del registro y del inicio de sesion |
| Modelo entidad-relacion y script SQL | `Fase 3_ejecucion\Guia 6\base de datos` | Estructura de la tabla `usuario` |
| Prototipos y mockups | `Fase 3_ejecucion\Guia 6` | Disposicion de las pantallas |
| Modulo JDBC de AA2-EV01 | Repositorio, carpeta raiz | Se reutiliza el cifrado SHA-256 de la contrasena |

## 3. Tecnologias

| Elemento | Version | Uso |
|---|---|---|
| Java | 21 (compilado con OpenJDK 25) | Lenguaje del modulo |
| Servlets (API `javax.servlet`) | 4.0 | Controladores del modulo web |
| JSP y JSTL de scriptlet | 2.3 | Vistas |
| Tomcat embebido | 9.0.125 | Contenedor de servlets |
| JDBC con MySQL Connector/J | 9.1.0 | Acceso a datos |
| MySQL | 26.7 | Base de datos `reviewly` |
| Maven | 3.9.11 (wrapper incluido) | Construccion del proyecto |
| Git | 2.56 | Control de versiones |

## 4. Arquitectura

Se aplica una arquitectura por capas: cada clase tiene una sola responsabilidad y
la peticion siempre viaja en el mismo sentido.

```
Navegador
   |  GET / POST
controlador/    UsuarioServlet y AutenticacionServlet: leen parametros y eligen la vista
   |
servicio/       UsuarioServicio: valida y aplica las reglas de H-01 y H-02
   |
repositorio/    UsuarioRepositorio: ejecuta el SQL con JDBC y PreparedStatement
   |
modelo/         Usuario: atributos de la tabla usuario
   |
base de datos reviewly
```

Las vistas viven en `WEB-INF/vistas`, una carpeta que el navegador no puede pedir
directamente: solo se llega a ellas por un `forward` del servlet.

## 5. Estructura del proyecto

```
modulo-web-servlets/
├── pom.xml                        Dependencias y configuracion de Maven
├── mvnw / mvnw.cmd                Wrapper de Maven (no exige Maven instalado)
├── compilar.ps1                   Compila y empaqueta
├── ejecutar.ps1                   Inicia el servidor en el puerto 8080
├── enlace_repositorio.txt         URL del repositorio
├── PRUEBAS.docx                   Informe de pruebas con las capturas reales
├── sql/usuario.sql                Script de la tabla usuario
└── src/main/
    ├── java/com/reviewly/web/
    │   ├── Aplicacion.java        Arranque del contenedor embebido
    │   ├── configuracion/         ConexionBD
    │   ├── controlador/           UsuarioServlet, AutenticacionServlet
    │   ├── excepcion/             Errores de datos y de recurso inexistente
    │   ├── modelo/                Usuario
    │   ├── repositorio/           UsuarioRepositorio (JDBC)
    │   ├── seguridad/             ClaveUtil (SHA-256)
    │   ├── servicio/              UsuarioServicio, Validacion
    │   └── util/                  Escapar (salida segura en HTML)
    ├── resources/
    │   └── config.properties      Parametros de conexion
    └── webapp/
        ├── index.jsp              Pagina de inicio
        ├── css/estilos.css        Hoja de estilos
        └── WEB-INF/
            ├── web.xml            Servlet y rutas
            └── vistas/            formulario, lista, detalle, login, error
```

## 6. Rutas del modulo

| Metodo | Ruta | Que hace | Historia |
|---|---|---|---|
| GET | `/` | Pagina de inicio con el menu | - |
| GET | `/usuarios` | Lista los usuarios registrados | H-07 |
| GET | `/usuarios/nuevo` | Muestra el formulario de registro | H-01 |
| GET | `/usuarios/{id}` | Detalle de una cuenta | - |
| GET | `/usuarios/{id}/editar` | Formulario con los datos cargados | - |
| POST | `/usuarios` | Guarda el usuario nuevo | H-01 |
| POST | `/usuarios/{id}` | Actualiza los datos | - |
| POST | `/usuarios/{id}/eliminar` | Elimina la cuenta, o la bloquea si tiene resenas | H-07 |
| GET | `/autenticacion` | Formulario de inicio de sesion | H-02 |
| POST | `/autenticacion` | Valida correo y contrasena | H-02 |

## 7. Estandares de codificacion aplicados

- Paquetes en minusculas y en singular: `modelo`, `servicio`, `repositorio`, `controlador`.
- Clases en PascalCase (`UsuarioServicio`) y metodos y variables en camelCase (`buscarPorCorreo`).
- Constantes en mayusculas con guion bajo (`CORREO_VALIDO`, `CLAVE_MINIMA`).
- Una clase por archivo y un archivo por responsabilidad.
- Javadoc en todas las clases y en los metodos publicos; comentarios en linea solo
  cuando explican una decision.
- Sin numeros ni textos magicos: las reglas viven en constantes del servicio.
- Inyeccion de dependencias por constructor y campos `final`.
- SQL siempre con `PreparedStatement` y parametros, nunca con concatenacion.
- Toda salida de datos del usuario pasa por `Escapar.html` para evitar XSS.
- Manejo de errores centralizado en el servlet, con paginas propias para 404 y 500.

## 8. Validaciones implementadas

| Campo | Regla | Mensaje al usuario |
|---|---|---|
| Nombre | Obligatorio, 2 a 50 caracteres, solo letras, espacios, punto, apostrofo y guion | "El nombre es obligatorio" / "solo admite letras..." |
| Apellido | Igual que el nombre | "El apellido es obligatorio" |
| Correo | Obligatorio, formato valido, maximo 100 caracteres y unico | "Escriba un correo valido" / "Ese correo ya esta registrado" |
| Contrasena | Obligatoria, 8 a 72 caracteres, con letras y numeros | "Debe combinar letras y numeros" |
| Confirmacion | Debe coincidir con la contrasena | "La confirmacion no coincide" |
| Foto de perfil | Opcional; si viene, debe empezar por `http://` o `https://` | "Debe ser una direccion que empiece por http://" |
| Estado | `Activo` o `Inactivo` | "El estado debe ser Activo o Inactivo" |

Los errores se muestran junto al campo, el formulario conserva lo que el usuario
escribio y la respuesta lleva el codigo HTTP 400.

## 9. Como ejecutar el proyecto

Requisitos: JDK 21 o superior y MySQL en el puerto 3306.

```powershell
# 1. Crear la base y la tabla (solo si no existen)
mysql -u root -p < sql/usuario.sql

# 2. Compilar y empaquetar
.\compilar.ps1

# 3. Iniciar el servidor
.\ejecutar.ps1

# 4. Abrir en el navegador
#    http://localhost:8080
```

Los datos de conexion estan en `src/main/resources/config.properties`. Se pueden
cambiar sin recompilar con las variables de entorno `BD_URL`, `BD_USUARIO` y
`BD_CLAVE`.

## 10. Pruebas

Se ejecutaron 23 pruebas contra la base de datos real: registro, consulta,
edicion, eliminacion, inicio de sesion y validaciones de cada campo. El detalle
y las capturas estan en `PRUEBAS.docx`.

## 11. Alcance y limitaciones

- El inicio de sesion valida las credenciales, pero no crea una sesion con
  permisos: el modulo de autenticacion con roles corresponde al siguiente avance.
- La contrasena se cifra con SHA-256, igual que en AA2-EV01. Para produccion
  convendria BCrypt, que agrega sal aleatoria.
- La eliminacion de una cuenta con resenas se rechaza a proposito (409) para no
  romper el historial; en ese caso la cuenta se bloquea cambiando el estado.
