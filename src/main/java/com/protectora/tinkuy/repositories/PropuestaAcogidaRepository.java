package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.PropuestaAcogida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropuestaAcogidaRepository extends JpaRepository<PropuestaAcogida, Long> {

    List<PropuestaAcogida> findByAnimalId(Long animalId);

}
