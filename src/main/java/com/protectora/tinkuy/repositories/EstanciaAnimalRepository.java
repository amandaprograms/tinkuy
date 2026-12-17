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

    List<EstanciaAnimal> findByPersonaId(Long personaId);

    @Query("select distinct e.persona.id from EstanciaAnimal e where e.persona is not null and e.tipoEstancia = :tipoEstancia")
    Set<Long> findPersonaIdsPorTipoEstancia(@Param("tipoEstancia") TipoEstanciaEnum tipoEstancia);

    @Query("select distinct e.persona.id from EstanciaAnimal e where e.persona is not null and e.tipoEstancia = :tipoEstancia and e.fechaFin is null")
    Set<Long> findPersonaIdsActivosPorTipoEstancia(@Param("tipoEstancia") TipoEstanciaEnum tipoEstancia);

    @Query("SELECT DISTINCT e.persona.id FROM EstanciaAnimal e WHERE e.persona.id IS NOT NULL AND e.tipoEstancia = :tipo AND e.fechaFin IS NOT NULL")
    Set<Long> findPersonaIdsConEstanciaFinalizadaPorTipo(@Param("tipo") TipoEstanciaEnum tipo);

    @Query("SELECT e FROM EstanciaAnimal e JOIN FETCH e.animal WHERE e.persona.id = :personaId AND e.tipoEstancia = :tipoEstancia")
    List<EstanciaAnimal> findByPersonaIdAndTipoEstancia(@Param("personaId") Long personaId, @Param("tipoEstancia") TipoEstanciaEnum tipoEstancia);
}
