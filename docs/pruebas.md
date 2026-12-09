# Pruebas del módulo de usuarios

Registro de la ejecución real del módulo contra la base de datos `reviewly`.

## Entorno

| Elemento | Valor |
|---|---|
| Java | OpenJDK 25.0.3 |
| Driver JDBC | mysql-connector-j 9.1.0 |
| Servidor | MySQL 26.7.0 en `localhost:3306` |
| Base de datos | `reviewly` |
| Tabla | `usuario` |

## Secuencia ejecutada

1. Registrar dos usuarios.
2. Listar los usuarios registrados.
3. Consultar un usuario por su identificador.
4. Actualizar el nombre de un usuario sin cambiar su contraseña.
5. Eliminar el segundo usuario.
6. Listar de nuevo para comprobar el resultado.

## Salida de la ejecución

```text
===== REVIEWLY | MODULO DE USUARIOS (JDBC) =====
1. Registrar usuario
2. Listar usuarios
3. Consultar usuario por id
4. Actualizar usuario
5. Eliminar usuario
6. Salir
Seleccione una opcion: --- Nuevo usuario ---
Nombre: Apellido: Correo: Contrasena: Usuario registrado con id 1.

Seleccione una opcion: --- Nuevo usuario ---
Nombre: Apellido: Correo: Contrasena: Usuario registrado con id 2.

Seleccione una opcion: --- Listado de usuarios ---
[1] Yerson Camacho | correo: yerson.camacho@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
[2] Laura Gomez | correo: laura.gomez@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
Total: 2

Seleccione una opcion: Id del usuario: [1] Yerson Camacho | correo: yerson.camacho@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46

Seleccione una opcion: Id del usuario a actualizar: Datos actuales: [1] Yerson Camacho | correo: yerson.camacho@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
Nuevo nombre [Yerson]: Nuevo apellido [Camacho]: Nuevo correo [yerson.camacho@prueba.sena]: Nueva contrasena (Enter para conservar): Usuario actualizado correctamente.

Seleccione una opcion: --- Listado de usuarios ---
[1] Yerson David Camacho | correo: yerson.camacho@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
[2] Laura Gomez | correo: laura.gomez@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
Total: 2

Seleccione una opcion: Id del usuario a eliminar: Usuario eliminado correctamente.

Seleccione una opcion: --- Listado de usuarios ---
[1] Yerson David Camacho | correo: yerson.camacho@prueba.sena | estado: Activo | registro: 2026-12-09T13:27:46
Total: 1
```

## Resultado

Las cuatro operaciones del CRUD se ejecutaron sin errores y los cambios se
reflejaron en la base de datos.
