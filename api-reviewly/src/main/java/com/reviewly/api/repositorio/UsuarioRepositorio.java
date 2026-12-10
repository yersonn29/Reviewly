package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a los datos de la tabla usuario.
 *
 * Spring Data JPA construye las consultas a partir del nombre de los metodos,
 * de modo que no se escribe SQL para las operaciones basicas.
 */
public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    /** Busca un usuario por su correo sin distinguir mayusculas. */
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    /** Verifica si un correo ya esta registrado. */
    boolean existsByCorreoIgnoreCase(String correo);
}
