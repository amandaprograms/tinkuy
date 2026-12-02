package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CustodiaAnimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustodiaAnimalRepository extends JpaRepository<CustodiaAnimal, Long> {

    //List<CustodiaAnimal> findByAnimalId(Long animalId);

    @Query("SELECT c FROM CustodiaAnimal c LEFT JOIN FETCH c.persona WHERE c.animal.id = :animalId ORDER BY c.fechaInicio DESC")
    List<CustodiaAnimal> obtenerHistorialPorAnimalId(@Param("animalId") Long animalId);

    List<CustodiaAnimal> findByAnimalIdAndFechaFinIsNull(Long animalId);
}
