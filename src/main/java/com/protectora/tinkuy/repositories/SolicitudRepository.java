package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    List<Solicitud> findByPersona_Id(Long personaId);

    long countByPersona_IdAndFechaSolicitudGreaterThanEqual(Long personaId, LocalDateTime desde);

    long countByEstadoSolicitud(EstadoSolicitudEnum estadoSolicitud);

    @Query("SELECT s FROM Solicitud s LEFT JOIN FETCH s.persona ORDER BY s.fechaSolicitud DESC, s.id DESC")
    List<Solicitud> findAllConPersonaOrdenadas();

    @Query("SELECT COUNT(c) > 0 FROM CandidaturaAdopcion c WHERE c.solicitud.persona.id = :personaId AND c.animal.id = :animalId AND c.solicitud.estadoSolicitud = :estado")
    boolean existsSolicitudPendienteParaAnimal(@Param("personaId") Long personaId, @Param("animalId") Long animalId, @Param("estado") EstadoSolicitudEnum estado);
}