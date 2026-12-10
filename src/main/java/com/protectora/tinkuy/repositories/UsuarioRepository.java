package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    long countByActivoTrue();

    long countByFechaBajaIsNull();

    long countByPersonaIsNotNull();

    Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombreUsuario);

    Optional<Usuario> findByPersona_Id(Long personaId);

    boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);

    boolean existsByPersona_EmailIgnoreCase(String email);
}