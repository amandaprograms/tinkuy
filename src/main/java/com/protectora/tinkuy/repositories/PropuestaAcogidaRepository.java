package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.PropuestaAcogida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropuestaAcogidaRepository extends JpaRepository<PropuestaAcogida, Long> {

    List<PropuestaAcogida> findByAnimalId(Long animalId);

    @Query("SELECT p FROM PropuestaAcogida p JOIN FETCH p.solicitud s JOIN FETCH p.animal a WHERE p.solicitud.id = :solicitudId")
    List<PropuestaAcogida> findBySolicitudId(@Param("solicitudId") Long solicitudId);

    @Query("SELECT p FROM PropuestaAcogida p JOIN FETCH p.solicitud s JOIN FETCH p.animal a WHERE s.id IN :solicitudIds")
    List<PropuestaAcogida> findAllConSolicitudYAnimalBySolicitudIdIn(@Param("solicitudIds") List<Long> solicitudIds);

}