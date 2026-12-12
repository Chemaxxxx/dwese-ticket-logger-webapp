package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories;

import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio para la entidad User que extiende JpaRepository.
 * Proporciona operaciones CRUD y consultas personalizadas para la entidad User.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por su nombre de usuario.
     *
     * @param username el nombre de usuario a buscar.
     * @return un Optional que contiene el usuario si se encuentra, o vacío si no existe.
     */
    Optional<User> findByUsername(String username);

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param email el correo electrónico a buscar.
     * @return un Optional que contiene el usuario si se encuentra, o vacío si no existe.
     */
    Optional<User> findByEmail(String email);

    /**
     * Comprueba si ya existe un usuario registrado con ese nombre de usuario.
     *
     * @param username el nombre de usuario a comprobar.
     * @return true si ya existe, false en caso contrario.
     */
    boolean existsByUsername(String username);

    /**
     * Comprueba si ya existe un usuario registrado con ese correo electrónico.
     *
     * @param email el correo electrónico a comprobar.
     * @return true si ya existe, false en caso contrario.
     */
    boolean existsByEmail(String email);
}