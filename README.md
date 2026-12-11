# Reviewly — Módulo de usuarios (JDBC)

Módulo de software del proyecto **Reviewly** que gestiona los usuarios de la
plataforma mediante **JDBC** sobre MySQL, con las cuatro operaciones de
persistencia: inserción, consulta, actualización y eliminación.

Evidencia: `GA7-220501096-AA2-EV01 — Codificación de módulos del software`.
Programa: Análisis y desarrollo de software (228118).
Aprendiz: Yerson Camacho.

## Contenido del repositorio

| Carpeta | Modulo | Evidencia |
|---|---|---|
| Raiz (`src/`, `lib/`, `sql/`) | Modulo de usuarios con JDBC sobre MySQL | `GA7-220501096-AA2-EV01` |
| `modulo-web-servlets/` | Modulo web de usuarios con servlets, JSP y JDBC | `GA7-220501096-AA2-EV02` |
| `api-reviewly/` | API REST con Spring Boot (usuarios, catalogo, resenas y calificaciones) | `GA7-220501096-AA3-EV01` |

## Tecnologías

| Elemento | Versión |
|---|---|
| Java | OpenJDK 25.0.3 |
| Driver | mysql-connector-j 9.1.0 |
| Base de datos | MySQL 26.7 |
| Control de versiones | Git 2.56.1 |

## Estructura del proyecto

```
Yerson_Camacho_AA2_EV01/
├── compilar.ps1                  Compila el proyecto
├── ejecutar.ps1                  Ejecuta el modulo
├── enlace_repositorio.txt        URL del repositorio
├── README.md
├── lib/
│   └── mysql-connector-j-9.1.0.jar
├── recursos/
│   └── config.properties         Parametros de conexion
├── sql/
│   └── reviewly.sql              Script de la tabla usuario
└── src/main/java/com/reviewly/
    ├── configuracion/ConfiguracionBD.java
    ├── conexion/ConexionBD.java
    ├── dao/UsuarioDAO.java
    ├── dao/UsuarioDAOImpl.java
    ├── modelo/Usuario.java
    ├── principal/Aplicacion.java
    └── seguridad/SeguridadUtil.java
```

## Estándares de codificación aplicados

| Regla | Ejemplo en el proyecto |
|---|---|
| Paquetes en minúsculas | `com.reviewly.dao` |
| Clases en PascalCase | `UsuarioDAOImpl` |
| Métodos en camelCase | `consultarPorCorreo` |
| Variables en camelCase | `idGenerado`, `fechaRegistro` |
| Constantes en mayúsculas | `SQL_INSERTAR` |
| Interfaces para contratos | `UsuarioDAO` |
| SQL con `PreparedStatement` | evita inyección SQL |
| Contraseña no almacenada en texto plano | `SeguridadUtil.cifrarContrasena` (SHA-256) |

## Cómo ejecutarlo

1. Asegúrate de que el servicio MySQL esté activo y de que exista la base `reviewly`.
2. Ajusta `recursos/config.properties` con tu usuario y contraseña.
3. Compila:

```powershell
.\compilar.ps1
```

4. Ejecuta:

```powershell
.\ejecutar.ps1
```

## Operaciones disponibles

| Opción | Operación | SQL |
|---|---|---|
| 1 | Registrar usuario | `INSERT INTO usuario ...` |
| 2 | Listar usuarios | `SELECT ... FROM usuario` |
| 3 | Consultar por id | `SELECT ... WHERE id_usuario = ?` |
| 4 | Actualizar | `UPDATE usuario SET ... WHERE id_usuario = ?` |
| 5 | Eliminar | `DELETE FROM usuario WHERE id_usuario = ?` |
| 6 | Salir | cierra la conexión |

## Relación con el proyecto

El módulo consume la tabla `usuario` del modelo de datos de Reviewly y respeta
sus restricciones: correo único (`uq_usuario_correo`) y estado limitado a
`Activo` o `Inactivo` (`chk_usuario_estado`). Separar el acceso a datos (DAO)
del modelo y de la interfaz de consola permite reutilizar el mismo DAO cuando
el módulo se conecte a la interfaz gráfica del proyecto.
