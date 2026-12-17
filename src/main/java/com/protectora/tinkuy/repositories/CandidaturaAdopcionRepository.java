package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CandidaturaAdopcion;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface CandidaturaAdopcionRepository extends JpaRepository<CandidaturaAdopcion, Long> {

    List<CandidaturaAdopcion> findByAnimalId(Long animalId);

    List<CandidaturaAdopcion> findBySolicitudId(Long solicitudId);

    @Query("SELECT c FROM CandidaturaAdopcion c JOIN FETCH c.animal JOIN FETCH c.solicitud s WHERE c.animal.id IN :animalIds AND s.estadoSolicitud IN :estados AND s.fechaSolicitud = (SELECT MAX(c2.solicitud.fechaSolicitud) FROM CandidaturaAdopcion c2 WHERE c2.animal.id = c.animal.id AND c2.solicitud.estadoSolicitud IN :estados) AND s.id = (SELECT MAX(c3.solicitud.id) FROM CandidaturaAdopcion c3 WHERE c3.animal.id = c.animal.id AND c3.solicitud.estadoSolicitud IN :estados AND c3.solicitud.fechaSolicitud = s.fechaSolicitud) AND c.id = (SELECT MAX(c4.id) FROM CandidaturaAdopcion c4 WHERE c4.animal.id = c.animal.id AND c4.solicitud.id = s.id AND c4.fechaInicio = (SELECT MAX(c5.fechaInicio) FROM CandidaturaAdopcion c5 WHERE c5.animal.id = c.animal.id AND c5.solicitud.id = s.id))")
    List<CandidaturaAdopcion> obtenerUltimasSolicitudesActivas(@Param("animalIds") Set<Long> animalIds, @Param("estados") List<EstadoSolicitudEnum> estados);

    @Query("SELECT c FROM CandidaturaAdopcion c JOIN FETCH c.solicitud s JOIN FETCH c.animal a WHERE s.id IN :solicitudIds")
    List<CandidaturaAdopcion> findAllConSolicitudYAnimalBySolicitudIdIn(@Param("solicitudIds") List<Long> solicitudIds);
}