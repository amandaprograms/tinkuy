package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.EstanciaAnimal;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface EstanciaAnimalRepository extends JpaRepository<EstanciaAnimal, Long> {

    boolean existsByAnimalIdAndTipoEstanciaAndFechaFinIsNull(Long animalId, TipoEstanciaEnum tipoEstancia);

    @Query("SELECT DISTINCT e.animal.id FROM EstanciaAnimal e WHERE e.animal.id IN :animalesIds AND e.tipoEstancia = :tipoEstancia AND e.fechaFin IS NULL")
    List<Long> obtenerAnimalesConEstanciaVigente(@Param("animalesIds") Set<Long> animalesIds, @Param("tipoEstancia") TipoEstanciaEnum tipoEstancia);

    List<EstanciaAnimal> findByAnimalIdOrderByFechaInicioDesc(Long animalId);

    List<EstanciaAnimal> findByAnimalIdAndFechaFinIsNull(Long animalId);
    
}
