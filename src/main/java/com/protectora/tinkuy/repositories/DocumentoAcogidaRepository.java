package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.DocumentoAcogida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoAcogidaRepository extends JpaRepository<DocumentoAcogida, Long> {

    @Query("SELECT d FROM DocumentoAcogida d JOIN FETCH d.estanciaAnimal e WHERE e.animal.id = :animalId ORDER BY d.fechaFirma DESC")
    List<DocumentoAcogida> obtenerDocumentosPorAnimalId(@Param("animalId") Long animalId);

    Optional<DocumentoAcogida> findByIdAndEstanciaAnimal_Animal_Id(Long id, Long animalId);

    List<DocumentoAcogida> findByEstanciaAnimal_IdAndFechaExtincionIsNull(Long estanciaAnimalId);

    @Query("SELECT d FROM DocumentoAcogida d WHERE d.id = :id AND d.estanciaAnimal.persona.id = :personaId")
    Optional<DocumentoAcogida> obtenerPorIdYPersonaId(@Param("id") Long id, @Param("personaId") Long personaId);

    @Query("SELECT d FROM DocumentoAcogida d JOIN FETCH d.estanciaAnimal e WHERE e.persona.id = :personaId ORDER BY d.fechaFirma DESC")
    List<DocumentoAcogida> obtenerDocumentosPorPersonaId(@Param("personaId") Long personaId);
}
