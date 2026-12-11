package com.reviewly.web.repositorio;

import com.reviewly.web.configuracion.ConexionBD;
import com.reviewly.web.excepcion.DatosException;
import com.reviewly.web.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla usuario con JDBC.
 *
 * <p>Todas las consultas usan {@link PreparedStatement} con parametros, nunca
 * concatenacion de texto: asi se evita la inyeccion SQL cuando el correo o el
 * nombre traen caracteres especiales.</p>
 */
public class UsuarioRepositorio {

    /** Columnas que se leen de la tabla, en el mismo orden de {@link #mapear(ResultSet)}. */
    private static final String COLUMNAS =
            "id_usuario, nombre, apellido, correo, contrasena, foto_perfil, fecha_registro, estado";

    /**
     * Inserta un usuario y devuelve el identificador que asigno MySQL.
     *
     * @param usuario datos ya validados; la contrasena debe venir cifrada
     * @return identificador generado
     */
    public int insertar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nombre, apellido, correo, contrasena, foto_perfil, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            sentencia.setString(4, usuario.getContrasena());
            sentencia.setString(5, usuario.getFotoPerfil());
            sentencia.setString(6, usuario.getEstado() == null ? "Activo" : usuario.getEstado());

            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
            throw new DatosException("MySQL no devolvio el identificador del usuario insertado.", null);
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo registrar el usuario.", excepcion);
        }
    }

    /**
     * Lista todos los usuarios, del mas reciente al mas antiguo.
     *
     * @return lista; vacia si no hay registros
     */
    public List<Usuario> listar() {
        String sql = "SELECT " + COLUMNAS + " FROM usuario ORDER BY fecha_registro DESC, id_usuario DESC";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                usuarios.add(mapear(filas));
            }
            return usuarios;
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo consultar la lista de usuarios.", excepcion);
        }
    }

    /**
     * Busca un usuario por su identificador.
     *
     * @param idUsuario clave primaria
     * @return el usuario cuando existe
     */
    public Optional<Usuario> buscarPorId(int idUsuario) {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.of(mapear(filas)) : Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo consultar el usuario " + idUsuario + '.', excepcion);
        }
    }

    /**
     * Busca un usuario por correo. El correo es unico en la base de datos.
     *
     * @param correo correo electronico
     * @return el usuario cuando existe
     */
    public Optional<Usuario> buscarPorCorreo(String correo) {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE correo = ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.of(mapear(filas)) : Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo consultar el correo indicado.", excepcion);
        }
    }

    /**
     * Comprueba si un correo ya esta registrado, excluyendo un usuario.
     *
     * @param correo    correo a verificar
     * @param idExcluir usuario que se esta editando; 0 cuando es un registro nuevo
     * @return true si otra cuenta ya usa ese correo
     */
    public boolean existeCorreo(String correo, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE correo = ? AND id_usuario <> ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo);
            sentencia.setInt(2, idExcluir);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() && filas.getInt(1) > 0;
            }
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo verificar el correo.", excepcion);
        }
    }

    /**
     * Actualiza nombre, apellido, correo, foto y estado.
     * La contrasena solo cambia cuando llega un valor nuevo.
     *
     * @param usuario datos editados
     */
    public void actualizar(Usuario usuario) {
        boolean cambiaClave = usuario.getContrasena() != null && !usuario.getContrasena().isBlank();
        String sql = cambiaClave
                ? "UPDATE usuario SET nombre = ?, apellido = ?, correo = ?, foto_perfil = ?, estado = ?, contrasena = ? WHERE id_usuario = ?"
                : "UPDATE usuario SET nombre = ?, apellido = ?, correo = ?, foto_perfil = ?, estado = ? WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            sentencia.setString(4, usuario.getFotoPerfil());
            sentencia.setString(5, usuario.getEstado());

            if (cambiaClave) {
                sentencia.setString(6, usuario.getContrasena());
                sentencia.setInt(7, usuario.getIdUsuario());
            } else {
                sentencia.setInt(6, usuario.getIdUsuario());
            }

            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo actualizar el usuario.", excepcion);
        }
    }

    /**
     * Elimina un usuario por su identificador.
     *
     * @param idUsuario clave primaria
     */
    public void eliminar(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudo eliminar el usuario.", excepcion);
        }
    }

    /**
     * Cuenta las resenas publicadas por un usuario.
     *
     * <p>Se usa antes de eliminar: si el usuario tiene resenas, la clave foranea
     * lo impide y la regla del negocio es bloquear la cuenta en lugar de borrarla.</p>
     *
     * @param idUsuario clave primaria
     * @return cantidad de resenas
     */
    public int contarResenas(int idUsuario) {
        String sql = "SELECT COUNT(*) FROM resena WHERE id_usuario = ?";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? filas.getInt(1) : 0;
            }
        } catch (SQLException excepcion) {
            throw new DatosException("No se pudieron contar las resenas del usuario.", excepcion);
        }
    }

    /** Convierte la fila actual del resultado en un objeto {@link Usuario}. */
    private Usuario mapear(ResultSet filas) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(filas.getInt("id_usuario"));
        usuario.setNombre(filas.getString("nombre"));
        usuario.setApellido(filas.getString("apellido"));
        usuario.setCorreo(filas.getString("correo"));
        usuario.setContrasena(filas.getString("contrasena"));
        usuario.setFotoPerfil(filas.getString("foto_perfil"));
        usuario.setEstado(filas.getString("estado"));

        Timestamp fecha = filas.getTimestamp("fecha_registro");
        if (fecha != null) {
            usuario.setFechaRegistro(fecha.toLocalDateTime());
        }
        return usuario;
    }
}
