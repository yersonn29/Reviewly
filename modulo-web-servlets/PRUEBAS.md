# Pruebas del modulo web - AA2-EV02

Registro de las pruebas ejecutadas sobre el modulo, con la base de datos real
`reviewly` y el servidor en `http://localhost:8080`.

| Dato | Valor |
|---|---|
| Fecha | 10/12/2026 |
| Java | OpenJDK 25.0.3 (compilado con `--release 21`) |
| Contenedor | Tomcat 9.0.125 embebido |
| Base de datos | MySQL 26.7, base `reviewly`, tabla `usuario` |
| Sistema | Windows, PowerShell 5.1 |

## 1. Como se ejecutaron

Las pruebas se hicieron de dos formas:

1. **Peticiones HTTP automaticas** con un script de Python que envia los mismos
   datos que el formulario y revisa el codigo de respuesta y el mensaje mostrado.
2. **Recorrido manual en el navegador** de cada pantalla, para comprobar la
   presentacion de los datos y los mensajes.

Cada prueba crea sus propios registros y los elimina al terminar; la tabla queda
como estaba antes de la ejecucion.

## 2. Resultados

| # | Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| 1 | Registro con datos validos | 302 hacia el detalle con `?creado=1` | Cumple |
| 2 | Registro con correo ya existente | 400 con "Ese correo ya esta registrado" | Cumple |
| 3 | Detalle de un usuario | No muestra la contrasena; indica que se guarda cifrada | Cumple |
| 4 | Nombre con tildes, apostrofo y guion | Se guarda y se muestra correctamente | Cumple |
| 5 | Formulario de edicion | Carga los datos actuales | Cumple |
| 6 | Actualizar sin cambiar la contrasena | 302 y los cambios se ven en el detalle | Cumple |
| 7 | Inicio de sesion de una cuenta `Inactivo` | 401 con "La cuenta esta bloqueada" | Cumple |
| 8 | Inicio de sesion correcto | 302 hacia el perfil con `?sesion=1` | Cumple |
| 9 | Inicio de sesion con clave erronea | 401 con "El correo o la contrasena no son correctos" | Cumple |
| 10 | Nombre vacio | 400 con "El nombre es obligatorio" | Cumple |
| 11 | Nombre de 60 caracteres | 400 con "admite maximo 50 caracteres" | Cumple |
| 12 | Nombre con numeros | 400 con "solo admite letras, espacios, punto, apostrofo y guion" | Cumple |
| 13 | Correo sin arroba | 400 con "Escriba un correo valido" | Cumple |
| 14 | Contrasena de 7 caracteres | 400 con "debe tener al menos 8 caracteres" | Cumple |
| 15 | Contrasena solo con letras | 400 con "debe combinar letras y numeros" | Cumple |
| 16 | Confirmacion distinta | 400 con "La confirmacion no coincide con la contrasena" | Cumple |
| 17 | Foto de perfil que no es URL | 400 con "debe ser una direccion que empiece por http://" | Cumple |
| 18 | Correo con intento de inyeccion SQL | 400; el texto no llega a la consulta | Cumple |
| 19 | Nombre con etiquetas HTML | 400; no se acepta el caracter `<` | Cumple |
| 20 | Consultar un usuario inexistente | 404 con la pagina de error | Cumple |
| 21 | Identificador no numerico (`/usuarios/abc`) | 404 | Cumple |
| 22 | Eliminar una cuenta sin resenas | 302 a la lista; el detalle pasa a 404 | Cumple |
| 23 | Eliminar una cuenta con resenas | 409 con el mensaje que explica bloquear la cuenta | Cumple |

## 3. Pruebas de validacion por tipo de dato

La guia pide probar fechas, numeros, textos, caracteres especiales y longitudes.
En este modulo los campos con esas caracteristicas son:

| Tipo | Campo | Casos probados | Resultado |
|---|---|---|---|
| Texto | Nombre y apellido | Vacio, 1 caracter, 60 caracteres, numeros, etiquetas HTML | Rechazados o aceptados segun la regla |
| Texto con caracteres especiales | Nombre y apellido | `José Ángel`, `Pérez-O'Neil` | Aceptados y almacenados en UTF-8 |
| Correo | Correo | Sin arroba, con espacios, 101 caracteres, repetido, con comillas | Rechazados |
| Longitud | Contrasena | 7 caracteres, 8 caracteres, 80 caracteres | Rechazada, aceptada, rechazada |
| Contenido | Contrasena | Solo letras, solo numeros, letras y numeros | Solo la ultima se acepta |
| Numero | Identificador de la ruta | `999999`, `abc`, `0` | 404 |
| Fecha | Fecha de registro | Se genera en MySQL y se muestra como `dd/MM/yyyy HH:mm` | Correcta |

## 4. Seguridad comprobada

| Prueba | Comprobacion | Resultado |
|---|---|---|
| Inyeccion SQL | Se envia `a@b.com' OR '1'='1` en el correo | Se rechaza por formato antes de consultar |
| XSS | Se envia `<script>alert(1)</script>` como nombre | Se rechaza la entrada; ademas la salida se escapa con `Escapar.html` |
| Exposicion de la contrasena | Se consulta el detalle y la lista | Nunca aparece el valor almacenado |
| Cuenta bloqueada | Se intenta iniciar sesion con estado `Inactivo` | 401 con el motivo |

## 5. Como reproducir las pruebas

```powershell
# 1. Crear la tabla si no existe
mysql -u root -p < sql/usuario.sql

# 2. Compilar y arrancar
.\compilar.ps1
.\ejecutar.ps1

# 3. Abrir http://localhost:8080 y recorrer:
#    /usuarios/nuevo  -> registrar con datos validos e invalidos
#    /usuarios        -> lista
#    /usuarios/{id}   -> detalle
#    /autenticacion   -> inicio de sesion
```

Para las pruebas automaticas se usaron las mismas rutas con peticiones `POST`
de tipo `application/x-www-form-urlencoded`, revisando el codigo HTTP y el texto
de la respuesta.
