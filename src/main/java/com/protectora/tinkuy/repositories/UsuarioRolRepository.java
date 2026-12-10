package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.UsuarioRol;
import com.protectora.tinkuy.entities.UsuarioRolId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UsuarioRolRepository extends JpaRepository<UsuarioRol, UsuarioRolId> {

    @Query("SELECT ur FROM UsuarioRol ur JOIN FETCH ur.usuario u JOIN FETCH ur.rol r")
    List<UsuarioRol> findAllConUsuarioYRol();

    @Query("SELECT ur FROM UsuarioRol ur JOIN FETCH ur.rol r JOIN FETCH ur.usuario u WHERE u.id = :usuarioId")
    List<UsuarioRol> findAllConRolByUsuarioId(@Param("usuarioId") Long usuarioId);
}