package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CustodiaAnimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CustodiaAnimalRepository extends JpaRepository<CustodiaAnimal, Long> {

    @Query("SELECT c FROM CustodiaAnimal c LEFT JOIN FETCH c.persona WHERE c.animal.id = :animalId ORDER BY c.fechaInicio DESC")
    List<CustodiaAnimal> obtenerHistorialPorAnimalId(@Param("animalId") Long animalId);

    List<CustodiaAnimal> findByAnimalIdAndFechaFinIsNull(Long animalId);

    @Query("select distinct c.persona.id from CustodiaAnimal c where c.persona is not null")
    Set<Long> findPersonaIdsAdoptantes();

    @Query("select distinct c.persona.id from CustodiaAnimal c where c.persona is not null and c.fechaFin is null")
    Set<Long> findPersonaIdsAdoptantesActivos();

    @Query("SELECT DISTINCT c.persona.id FROM CustodiaAnimal c WHERE c.persona.id IS NOT NULL AND c.fechaFin IS NOT NULL")
    Set<Long> findPersonaIdsAdoptantesConFinalizadas();

    @Query("SELECT c FROM CustodiaAnimal c JOIN FETCH c.animal WHERE c.persona.id = :personaId")
    List<CustodiaAnimal> findByPersonaId(@Param("personaId") Long personaId);

    Optional<CustodiaAnimal> findFirstBySolicitud_IdOrderByIdDesc(Long solicitudId);
}