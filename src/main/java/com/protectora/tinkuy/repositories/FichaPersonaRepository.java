package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.FichaPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FichaPersonaRepository extends JpaRepository<FichaPersona, Long> {

}
