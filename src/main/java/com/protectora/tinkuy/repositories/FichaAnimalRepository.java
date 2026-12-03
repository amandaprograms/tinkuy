package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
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

    @Query("SELECT COUNT(DISTINCT e.animal.id) FROM EstanciaAnimal e WHERE e.tipoEstancia = :tipo")
    long countAnimalesAdoptados(@Param("tipo") TipoEstanciaEnum tipo);

    @Query("SELECT DISTINCT f FROM FichaAnimal f JOIN FETCH f.animal a JOIN FETCH a.raza r JOIN FETCH r.especie WHERE f.fechaFallecimiento IS NULL AND f.disponibleAdopcion = true AND NOT EXISTS (SELECT c.id FROM CandidaturaAdopcion c JOIN c.solicitud s WHERE c.animal = a AND s.tipoSolicitud = :tipoSolicitud AND s.estadoSolicitud IN :estados)")
    List<FichaAnimal> findAnimalesDisponiblesParaAdopcion(@Param("tipoSolicitud") TipoSolicitudEnum tipoSolicitud, @Param("estados") List<EstadoSolicitudEnum> estados);

}