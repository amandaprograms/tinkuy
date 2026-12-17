package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.FichaPersona;
import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FichaPersonaRepository extends JpaRepository<FichaPersona, Long> {

    Optional<FichaPersona> findByTipoDocumentoIdentidadAndNumeroDocumentoIdentidad(TipoDocumentoIdentidadEnum tipoDocumentoIdentidad, String numeroDocumentoIdentidad);

    boolean existsByTipoDocumentoIdentidadAndNumeroDocumentoIdentidadAndPersona_IdNot(TipoDocumentoIdentidadEnum tipoDocumentoIdentidad, String numeroDocumentoIdentidad, Long personaId);
}