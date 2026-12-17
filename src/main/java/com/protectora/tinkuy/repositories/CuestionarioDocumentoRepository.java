package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CuestionarioDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CuestionarioDocumentoRepository extends JpaRepository<CuestionarioDocumento, Long> {

    Optional<CuestionarioDocumento> findFirstBySolicitud_IdOrderByFechaRegistroDescIdDesc(Long solicitudId);

    Optional<CuestionarioDocumento> findFirstBySolicitud_Persona_IdOrderByFechaRegistroDescIdDesc(Long personaId);
}