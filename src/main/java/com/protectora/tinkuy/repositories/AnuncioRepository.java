package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.Anuncio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findByAnimalId(Long animalId);

}
