package com.reviewly.dao;

import com.reviewly.conexion.ConexionBD;
import com.reviewly.modelo.Usuario;
import com.reviewly.seguridad.SeguridadUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC del CRUD de usuarios.
 * Se usan PreparedStatement para evitar inyeccion SQL.
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO usuario (nombre, apellido, correo, contrasena, foto_perfil, estado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_CONSULTAR_POR_ID =
            "SELECT id_usuario, nombre, apellido, correo, contrasena, foto_perfil, fecha_registro, estado "
                    + "FROM usuario WHERE id_usuario = ?";
    private static final String SQL_CONSULTAR_POR_CORREO =
            "SELECT id_usuario, nombre, apellido, correo, contrasena, foto_perfil, fecha_registro, estado "
                    + "FROM usuario WHERE correo = ?";
    private static final String SQL_CONSULTAR_TODOS =
            "SELECT id_usuario, nombre, apellido, correo, contrasena, foto_perfil, fecha_registro, estado "
                    + "FROM usuario ORDER BY id_usuario";
    private static final String SQL_ACTUALIZAR =
            "UPDATE usuario SET nombre = ?, apellido = ?, correo = ?, contrasena = ?, foto_perfil = ?, estado = ? "
                    + "WHERE id_usuario = ?";
    private static final String SQL_ACTUALIZAR_SIN_CLAVE =
            "UPDATE usuario SET nombre = ?, apellido = ?, correo = ?, foto_perfil = ?, estado = ? "
                    + "WHERE id_usuario = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM usuario WHERE id_usuario = ?";

    @Override
    public int insertar(Usuario usuario) throws SQLException {
        Connection conexion = ConexionBD.obtenerConexion();
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            sentencia.setString(4, SeguridadUtil.cifrarContrasena(usuario.getContrasena()));
            sentencia.setString(5, usuario.getFotoPerfil());
            sentencia.setString(6, usuario.getEstado() == null ? "Activo" : usuario.getEstado());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    int idGenerado = llaves.getInt(1);
                    usuario.setIdUsuario(idGenerado);
                    return idGenerado;
                }
            }
        }
        return 0;
    }

    @Override
    public Usuario consultarPorId(int idUsuario) throws SQLException {
        return consultarUno(SQL_CONSULTAR_POR_ID, idUsuario);
    }

    @Override
    public Usuario consultarPorCorreo(String correo) throws SQLException {
        return consultarUno(SQL_CONSULTAR_POR_CORREO, correo);
    }

    private Usuario consultarUno(String sql, Object parametro) throws SQLException {
        Connection conexion = ConexionBD.obtenerConexion();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setObject(1, parametro);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearUsuario(resultado);
                }
            }
        }
        return null;
    }

    @Override
    public List<Usuario> consultarTodos() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        Connection conexion = ConexionBD.obtenerConexion();
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(mapearUsuario(resultado));
            }
        }
        return usuarios;
    }

    @Override
    public boolean actualizar(Usuario usuario) throws SQLException {
        Connection conexion = ConexionBD.obtenerConexion();
        boolean cambiaClave = usuario.getContrasena() != null && !usuario.getContrasena().isBlank();

        if (cambiaClave) {
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                sentencia.setString(1, usuario.getNombre());
                sentencia.setString(2, usuario.getApellido());
                sentencia.setString(3, usuario.getCorreo());
                sentencia.setString(4, SeguridadUtil.cifrarContrasena(usuario.getContrasena()));
                sentencia.setString(5, usuario.getFotoPerfil());
                sentencia.setString(6, usuario.getEstado());
                sentencia.setInt(7, usuario.getIdUsuario());
                return sentencia.executeUpdate() > 0;
            }
        }

        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_SIN_CLAVE)) {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            sentencia.setString(4, usuario.getFotoPerfil());
            sentencia.setString(5, usuario.getEstado());
            sentencia.setInt(6, usuario.getIdUsuario());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idUsuario) throws SQLException {
        Connection conexion = ConexionBD.obtenerConexion();
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        return new Usuario(
                resultado.getInt("id_usuario"),
                resultado.getString("nombre"),
                resultado.getString("apellido"),
                resultado.getString("correo"),
                resultado.getString("contrasena"),
                resultado.getString("foto_perfil"),
                fecha == null ? null : fecha.toLocalDateTime(),
                resultado.getString("estado"));
    }
}
