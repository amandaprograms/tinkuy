package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CuestionarioInicial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuestionarioInicialRepository extends JpaRepository<CuestionarioInicial, Long> {

}
