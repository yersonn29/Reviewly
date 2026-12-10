# API REST Reviewly

Modulo de software del proyecto **Reviewly** que expone, mediante una **API REST
construida con Spring Boot**, las operaciones de registro de usuarios, catalogo
de productos y lugares, publicacion de resenas, calificaciones y comentarios.

| Dato | Valor |
|---|---|
| Evidencia | `GA7-220501096-AA3-EV01` - Codificacion de modulos del software stand-alone, web y movil |
| Actividad de aprendizaje | `GA7-220501096-AA3` - Codificar los modulos del software de acuerdo con el diseno |
| Programa | Analisis y desarrollo de software (228118) |
| Aprendiz | Yerson Leonardo Camacho Ruiz |
| Ficha | 3336197 |
| Repositorio | https://github.com/yersonn29/Reviewly |

## 1. Objetivo

Codificar el modulo de servicios de Reviewly con un framework de Java para el
desarrollo agil, aplicando el diseno obtenido en las fases anteriores:
diagrama de clases, historias de usuario, modelo entidad-relacion, prototipos e
informe tecnico del plan de trabajo.

## 2. Tecnologias

| Elemento | Version | Uso |
|---|---|---|
| Java | 21 (compilado con OpenJDK 25) | Lenguaje del modulo |
| Spring Boot | 3.5.16 | Framework de desarrollo agil |
| Spring Web | incluido en Boot | Servicios REST |
| Spring Data JPA / Hibernate | incluido en Boot | Persistencia |
| Bean Validation | incluido en Boot | Validacion de datos |
| MySQL | 26.7 | Base de datos `reviewly` |
| Maven | 3.9.11 (wrapper incluido) | Construccion del proyecto |
| Git | 2.56 | Control de versiones |

## 3. Que artefactos previos se usaron

| Artefacto | Donde esta | Como se uso |
|---|---|---|
| Historias de usuario H-01 a H-07 | `Fase 1\GUIA 2` | Cada servicio implementa una o varias historias |
| Diagrama de clases (8 clases) | `Fase 2_Planeacion\Guia 4` | Las entidades JPA replican sus atributos y relaciones |
| Modelo entidad-relacion y script SQL | `Fase 3_ejecucion\Guia 6\base de datos` | Define las tablas y las restricciones que respeta la API |
| Prototipo y mockups | `Fase 3_ejecucion\Guia 6` | Origen de los datos que consume el front-end |
| Modulo JDBC de usuarios | `evidencia AA2-EV01` | Se reutiliza el criterio de cifrado SHA-256 de la contrasena |

## 4. Arquitectura

Se aplica una arquitectura por capas, con una responsabilidad por capa:

```
Peticion HTTP
   |
controlador/     Recibe la peticion, valida el formato y responde con el codigo HTTP adecuado
   |
servicio/        Aplica las reglas del negocio (correo unico, destino de la resena, promedio)
   |
repositorio/     Acceso a datos con Spring Data JPA
   |
modelo/          Entidades que mapean las tablas de MySQL
   |
Base de datos reviewly
```

Estructura del codigo:

```
api-reviewly/
├── pom.xml                     Dependencias y configuracion de Maven
├── mvnw / mvnw.cmd             Wrapper de Maven (no exige Maven instalado)
├── compilar.ps1                Compila y empaqueta
├── ejecutar.ps1                Inicia la API
├── enlace_repositorio.txt      URL del repositorio
├── sql/esquema.sql             Script de creacion de las ocho tablas
└── src/main/
    ├── java/com/reviewly/api/
    │   ├── ApiReviewlyApplication.java
    │   ├── configuracion/      CORS para el front-end
    │   ├── controlador/        Un controlador REST por recurso
    │   ├── dto/                Records de entrada y salida
    │   ├── excepcion/          Errores de negocio y manejador global
    │   ├── modelo/             Entidades JPA
    │   ├── repositorio/        Interfaces de Spring Data
    │   ├── seguridad/          Cifrado SHA-256 de contrasenas
    │   └── servicio/           Reglas de negocio
    └── resources/
        └── application.properties
```

## 5. Servicios disponibles

La API escucha en `http://localhost:8081`.

### Usuarios

| Metodo | Ruta | Historia | Descripcion |
|---|---|---|---|
| GET | `/api/usuarios` | H-07 | Lista los usuarios |
| GET | `/api/usuarios/{id}` | - | Consulta un usuario |
| POST | `/api/usuarios` | H-01 | Registra un usuario (201) |
| PUT | `/api/usuarios/{id}` | - | Actualiza sus datos |
| PATCH | `/api/usuarios/{id}/estado?estado=Inactivo` | H-07 | Activa o bloquea la cuenta |
| DELETE | `/api/usuarios/{id}` | H-07 | Elimina una cuenta sin resenas |

### Inicio de sesion

| Metodo | Ruta | Historia | Descripcion |
|---|---|---|---|
| POST | `/api/autenticacion/iniciar-sesion` | H-02 | Valida correo y contrasena (401 si falla) |

### Catalogo

| Metodo | Ruta | Historia | Descripcion |
|---|---|---|---|
| GET | `/api/categorias` | - | Lista las categorias |
| POST | `/api/categorias` | - | Crea una categoria |
| PUT | `/api/categorias/{id}` | - | Actualiza una categoria |
| DELETE | `/api/categorias/{id}` | - | Elimina una categoria sin productos ni lugares |
| GET | `/api/productos?texto=&categoriaId=` | H-03 | Busca productos por palabra clave o categoria |
| POST / PUT / DELETE | `/api/productos` y `/api/productos/{id}` | - | Gestiona productos |
| GET | `/api/lugares?texto=&categoriaId=` | H-03 | Busca lugares por nombre o ciudad |
| POST / PUT / DELETE | `/api/lugares` y `/api/lugares/{id}` | - | Gestiona lugares |

### Resenas y calificaciones

| Metodo | Ruta | Historia | Descripcion |
|---|---|---|---|
| GET | `/api/resenas?productoId=&lugarId=&usuarioId=&orden=` | H-06 | Consulta resenas con filtros |
| POST | `/api/resenas` | H-04 | Publica una resena (maximo 500 caracteres) |
| PUT / DELETE | `/api/resenas/{id}` | H-04, H-07 | Edita o modera una resena |
| POST | `/api/calificaciones` | H-05 | Registra de 1 a 5 estrellas |
| PUT | `/api/calificaciones/{id}?puntuacion=4` | H-05 | Modifica la puntuacion |
| GET | `/api/calificaciones/promedio?productoId=` | H-05 | Calcula el promedio de estrellas |
| GET / POST / PUT / DELETE | `/api/comentarios` | - | Comentarios de una resena |

## 6. Estandares de codificacion aplicados

- Paquetes en minusculas y en singular: `modelo`, `repositorio`, `servicio`, `controlador`.
- Clases en PascalCase (`UsuarioServicio`) y metodos y variables en camelCase (`listarPorResena`).
- Una clase por archivo y un archivo por responsabilidad.
- Comentario Javadoc en clases y metodos publicos; comentarios en linea solo cuando aclaran una decision.
- Sin numeros ni textos magicos: las reglas viven en constantes o en el servicio.
- Inyeccion de dependencias por constructor, sin estados globales.
- DTO con `record` para no exponer las entidades ni la contrasena.
- Manejo centralizado de errores en `ManejadorGlobalExcepciones`.
- Sin `System.out`: se usa el registro de Spring (`Logger`).

## 7. Reglas de negocio implementadas

1. El correo del usuario es unico y se guarda en minusculas.
2. La contrasena nunca se devuelve y se almacena cifrada con SHA-256.
3. Una cuenta inactiva no puede iniciar sesion.
4. Una resena se asocia a un producto o a un lugar, nunca a los dos.
5. La resena admite hasta 500 caracteres, como pide la historia H-04.
6. La calificacion va de 1 a 5 y es unica por usuario y elemento.
7. Una categoria con productos o lugares no se elimina.
8. Un usuario con resenas publicadas no se elimina: se bloquea la cuenta.
9. Todas las respuestas de error tienen la misma estructura (`fecha`, `estado`, `mensaje`, `detalles`).

## 8. Como ejecutar el proyecto

Requisitos: JDK 21 o superior y MySQL en el puerto 3306 con la base `reviewly`.

```powershell
# 1. Crear la base y las tablas (solo si no existen)
mysql -u root -p < sql/esquema.sql

# 2. Compilar y empaquetar
.\compilar.ps1

# 3. Iniciar la API
.\ejecutar.ps1
```

Los parametros de conexion estan en `src/main/resources/application.properties`.
Se pueden cambiar sin editar el archivo con las variables de entorno `BD_USUARIO`
y `BD_CLAVE`.

### Ejemplo de uso

```powershell
# Registrar un usuario
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/usuarios `
  -ContentType "application/json" -Body '{
    "nombre": "Yerson", "apellido": "Camacho",
    "correo": "yerson@reviewly.test", "contrasena": "ClaveSegura2026"
  }'

# Buscar productos por palabra clave
Invoke-RestMethod "http://localhost:8081/api/productos?texto=audifonos"
```

## 9. Verificacion realizada

La API se ejecuto contra la base de datos real y se probaron los servicios:

| Prueba | Resultado |
|---|---|
| Registro de usuario | 201, usuario creado |
| Inicio de sesion correcto | 200, datos del usuario |
| Inicio de sesion con contrasena erronea | 401 |
| Correo con formato invalido | 400 con el detalle del campo |
| Usuario inexistente | 404 |
| Resena sin producto ni lugar | 400 (regla de negocio) |
| Producto, resena, calificacion y comentario | Creados y consultados correctamente |
| Promedio de calificaciones | 5.0 con una calificacion |
| Eliminacion en orden inverso | 204 en cada recurso |

Los pasos completos se repetiran como evidencia de la actividad AA3-EV02.

## 10. Alcance y limitaciones

- La entidad `administrador` no se expone: el rol se cubre con el estado del
  usuario y la moderacion de resenas; su tabla queda disponible para el panel
  administrativo.
- Las historias mencionan archivos multimedia en las resenas; el modelo de datos
  actual no tiene tabla para ellos, por eso la API no los recibe todavia.
- El inicio de sesion valida credenciales, pero aun no emite tokens: se
  implementara cuando se integre Spring Security.
