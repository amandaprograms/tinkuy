package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FichaAnimalRepository extends JpaRepository<FichaAnimal, Long> {

    @Query("SELECT DISTINCT f FROM FichaAnimal f JOIN FETCH f.animal a JOIN FETCH a.raza r JOIN FETCH r.especie")
    List<FichaAnimal> findAnimalesConFicha();

    @Query("SELECT f FROM FichaAnimal f JOIN FETCH f.animal a JOIN FETCH a.raza r JOIN FETCH r.especie WHERE f.id = :id")
    Optional<FichaAnimal> findByIdConRelaciones(@Param("id") Long id);

    long countByUrgenteTrueAndFechaFallecimientoIsNull();

    long countByDisponibleAdopcionTrueAndFechaFallecimientoIsNull();

    @Query("SELECT COUNT(DISTINCT e.animal.id) FROM EstanciaAnimal e WHERE e.tipoEstancia = :tipo AND e.fechaFin IS NULL AND EXISTS (SELECT f.id FROM FichaAnimal f WHERE f.animal = e.animal AND f.fechaFallecimiento IS NULL)")
    long countAnimalesAdoptados(@Param("tipo") TipoEstanciaEnum tipo);
}