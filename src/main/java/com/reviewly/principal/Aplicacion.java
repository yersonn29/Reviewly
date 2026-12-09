package com.reviewly.principal;

import com.reviewly.conexion.ConexionBD;
import com.reviewly.dao.UsuarioDAO;
import com.reviewly.dao.UsuarioDAOImpl;
import com.reviewly.modelo.Usuario;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Modulo de consola del proyecto Reviewly.
 * Gestiona usuarios de la plataforma mediante JDBC: insertar, consultar,
 * actualizar y eliminar.
 */
public class Aplicacion {

    private static final UsuarioDAO USUARIO_DAO = new UsuarioDAOImpl();
    private static final Scanner ENTRADA = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");
            try {
                switch (opcion) {
                    case 1 -> registrarUsuario();
                    case 2 -> listarUsuarios();
                    case 3 -> consultarUsuario();
                    case 4 -> actualizarUsuario();
                    case 5 -> eliminarUsuario();
                    case 6 -> System.out.println("Saliendo del modulo Reviewly...");
                    default -> System.out.println("Opcion no valida.");
                }
            } catch (SQLException excepcion) {
                System.err.println("Error de base de datos: " + excepcion.getMessage());
            }
        } while (opcion != 6);

        ConexionBD.cerrarConexion();
        ENTRADA.close();
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== REVIEWLY | MODULO DE USUARIOS (JDBC) =====");
        System.out.println("1. Registrar usuario");
        System.out.println("2. Listar usuarios");
        System.out.println("3. Consultar usuario por id");
        System.out.println("4. Actualizar usuario");
        System.out.println("5. Eliminar usuario");
        System.out.println("6. Salir");
    }

    private static void registrarUsuario() throws SQLException {
        System.out.println("--- Nuevo usuario ---");
        System.out.print("Nombre: ");
        String nombre = ENTRADA.nextLine().trim();
        System.out.print("Apellido: ");
        String apellido = ENTRADA.nextLine().trim();
        System.out.print("Correo: ");
        String correo = ENTRADA.nextLine().trim();

        if (USUARIO_DAO.consultarPorCorreo(correo) != null) {
            System.out.println("Ya existe un usuario con ese correo.");
            return;
        }

        System.out.print("Contrasena: ");
        String contrasena = ENTRADA.nextLine().trim();

        Usuario usuario = new Usuario(nombre, apellido, correo, contrasena);
        int id = USUARIO_DAO.insertar(usuario);
        System.out.println("Usuario registrado con id " + id + ".");
    }

    private static void listarUsuarios() throws SQLException {
        System.out.println("--- Listado de usuarios ---");
        List<Usuario> usuarios = USUARIO_DAO.consultarTodos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
            return;
        }
        usuarios.forEach(System.out::println);
        System.out.println("Total: " + usuarios.size());
    }

    private static void consultarUsuario() throws SQLException {
        int id = leerEntero("Id del usuario: ");
        Usuario usuario = USUARIO_DAO.consultarPorId(id);
        if (usuario == null) {
            System.out.println("No existe un usuario con id " + id + ".");
        } else {
            System.out.println(usuario);
        }
    }

    private static void actualizarUsuario() throws SQLException {
        int id = leerEntero("Id del usuario a actualizar: ");
        Usuario existente = USUARIO_DAO.consultarPorId(id);
        if (existente == null) {
            System.out.println("No existe un usuario con id " + id + ".");
            return;
        }

        System.out.println("Datos actuales: " + existente);
        System.out.print("Nuevo nombre [" + existente.getNombre() + "]: ");
        String nombre = ENTRADA.nextLine().trim();
        System.out.print("Nuevo apellido [" + existente.getApellido() + "]: ");
        String apellido = ENTRADA.nextLine().trim();
        System.out.print("Nuevo correo [" + existente.getCorreo() + "]: ");
        String correo = ENTRADA.nextLine().trim();
        System.out.print("Nueva contrasena (Enter para conservar): ");
        String contrasena = ENTRADA.nextLine().trim();

        existente.setNombre(nombre.isEmpty() ? existente.getNombre() : nombre);
        existente.setApellido(apellido.isEmpty() ? existente.getApellido() : apellido);
        existente.setCorreo(correo.isEmpty() ? existente.getCorreo() : correo);
        existente.setContrasena(contrasena);

        if (USUARIO_DAO.actualizar(existente)) {
            System.out.println("Usuario actualizado correctamente.");
        } else {
            System.out.println("No fue posible actualizar el usuario.");
        }
    }

    private static void eliminarUsuario() throws SQLException {
        int id = leerEntero("Id del usuario a eliminar: ");
        if (USUARIO_DAO.eliminar(id)) {
            System.out.println("Usuario eliminado correctamente.");
        } else {
            System.out.println("No existe un usuario con id " + id + ".");
        }
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = ENTRADA.nextLine();
            try {
                return Integer.parseInt(linea.trim());
            } catch (NumberFormatException excepcion) {
                System.out.println("Debe ingresar un numero entero.");
            }
        }
    }
}
