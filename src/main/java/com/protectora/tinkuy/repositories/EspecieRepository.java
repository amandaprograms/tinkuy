package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EspecieRepository extends JpaRepository<Especie, Long> {

    @Query("SELECT e FROM Especie e ORDER BY CASE WHEN LOWER(e.nombre) = 'perro' THEN 1 WHEN LOWER(e.nombre) = 'gato' THEN 2 WHEN LOWER(e.nombre) = 'cobaya' THEN 3 WHEN LOWER(e.nombre) = 'conejo' THEN 4 WHEN LOWER(e.nombre) = 'hurón' THEN 5 WHEN LOWER(e.nombre) = 'otro' THEN 6 ELSE 7 END")
    List<Especie> findAllOrdenadas();

}
