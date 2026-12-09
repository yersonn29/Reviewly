package com.reviewly.dao;

import com.reviewly.modelo.Usuario;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de las operaciones CRUD sobre la tabla usuario.
 */
public interface UsuarioDAO {

    int insertar(Usuario usuario) throws SQLException;

    Usuario consultarPorId(int idUsuario) throws SQLException;

    Usuario consultarPorCorreo(String correo) throws SQLException;

    List<Usuario> consultarTodos() throws SQLException;

    boolean actualizar(Usuario usuario) throws SQLException;

    boolean eliminar(int idUsuario) throws SQLException;
}
