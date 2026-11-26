package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
