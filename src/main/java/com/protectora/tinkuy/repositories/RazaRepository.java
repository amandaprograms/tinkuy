package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.Raza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RazaRepository extends JpaRepository<Raza, Long> {

    @Query("SELECT r FROM Raza r WHERE r.especie.id = :especieId ORDER BY CASE WHEN LOWER(r.nombre) = 'mestizo' THEN 1 WHEN LOWER(r.nombre) = 'sin determinar' THEN 2 ELSE 3 END, LOWER(r.nombre)")
    List<Raza> findByEspecieIdOrdenadas(@Param("especieId") Long especieId);

    @Query("SELECT r FROM Raza r ORDER BY CASE WHEN LOWER(r.nombre) = 'mestizo' THEN 1 WHEN LOWER(r.nombre) = 'sin determinar' THEN 2 ELSE 3 END, LOWER(r.nombre)")
    List<Raza> findAllOrdenadas();
}
