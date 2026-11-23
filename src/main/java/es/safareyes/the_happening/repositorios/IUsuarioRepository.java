package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {

    // ==========================================
    // Q1: CONSULTAS DERIVADAS DE AUTENTICACIÓN Y SEGURIDAD
    // ==========================================

    // Buscar usuario por su correo electrónico (útil para el proceso de Login/Spring Security)
    Optional<Usuario> findByEmail(String email);

    // Buscar usuario por su nombre de usuario (username)
    Optional<Usuario> findByUsername(String username);

    // Validar si un correo ya está registrado antes de crear un nuevo usuario (ignora mayúsculas/minúsculas)
    boolean existsByEmailIgnoreCase(String email);

    // Validar si un nombre de usuario ya está cogido en el registro
    boolean existsByUsernameIgnoreCase(String username);
}