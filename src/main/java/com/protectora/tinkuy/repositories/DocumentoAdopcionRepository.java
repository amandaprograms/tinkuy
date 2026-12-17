package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.DocumentoAdopcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DocumentoAdopcionRepository extends JpaRepository<DocumentoAdopcion, Long> {

    @Query("SELECT d.fechaLimiteEsterilizacion FROM DocumentoAdopcion d WHERE d.custodiaAnimal.animal.id = :animalId AND d.custodiaAnimal.fechaFin IS NULL AND d.fechaAnulacion IS NULL AND d.fechaResolucion IS NULL AND d.fechaExtincion IS NULL")
    Optional<LocalDate> obtenerFechaLimiteEsterilizacionPorAnimalId(@Param("animalId") Long animalId);

    @Query("SELECT d FROM DocumentoAdopcion d JOIN FETCH d.custodiaAnimal c WHERE c.animal.id = :animalId ORDER BY d.fechaFirma DESC")
    List<DocumentoAdopcion> obtenerDocumentosPorAnimalId(@Param("animalId") Long animalId);

    Optional<DocumentoAdopcion> findByIdAndCustodiaAnimal_Animal_Id(Long id, Long animalId);

    List<DocumentoAdopcion> findByCustodiaAnimal_IdAndFechaExtincionIsNull(Long custodiaAnimalId);

    @Query("SELECT d FROM DocumentoAdopcion d WHERE d.custodiaAnimal.id = :custodiaAnimalId AND d.fechaAnulacion IS NULL AND d.fechaResolucion IS NULL AND d.fechaExtincion IS NULL")
    List<DocumentoAdopcion> findVigentesByCustodiaAnimalId(@Param("custodiaAnimalId") Long custodiaAnimalId);

    @Query("SELECT d FROM DocumentoAdopcion d WHERE d.id = :id AND d.custodiaAnimal.persona.id = :personaId")
    Optional<DocumentoAdopcion> obtenerPorIdYPersonaId(@Param("id") Long id, @Param("personaId") Long personaId);

    @Query("SELECT d FROM DocumentoAdopcion d JOIN FETCH d.custodiaAnimal c WHERE c.persona.id = :personaId ORDER BY d.fechaFirma DESC")
    List<DocumentoAdopcion> obtenerDocumentosPorPersonaId(@Param("personaId") Long personaId);

    @Query("SELECT DISTINCT d.custodiaAnimal.animal.id FROM DocumentoAdopcion d WHERE d.custodiaAnimal.animal.id IN :animalIds AND d.fechaResolucion IS NULL AND d.fechaAnulacion IS NULL AND d.fechaExtincion IS NULL")
    List<Long> obtenerAnimalesConDocumentoAdopcionAbierto(@Param("animalIds") Set<Long> animalIds);
}