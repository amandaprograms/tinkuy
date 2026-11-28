package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.repositories.ImagenAnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class ImagenAnimalServiceImpl implements ImagenAnimalService {

    private final ImagenAnimalRepository imagenAnimalRepository;

    @Override
    public List<ImagenAnimal> obtenerTodos() {

        return imagenAnimalRepository.findAll();
    }

    @Override
    public ImagenAnimal obtenerPorId(Long id) {

        return imagenAnimalRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la imagen del animal"));
    }

    @Override
    @Transactional
    public ImagenAnimal agregar(ImagenAnimal imagenAnimal) {

        return imagenAnimalRepository.save(imagenAnimal);
    }

    @Override
    @Transactional
    public ImagenAnimal editar(ImagenAnimal imagenAnimal) {

        obtenerPorId(imagenAnimal.getId());
        return imagenAnimalRepository.save(imagenAnimal);
    }

    @Override
    @Transactional
    public void borrar(Long id) {

        obtenerPorId(id);
        imagenAnimalRepository.deleteById(id);
    }

    @Override
    public List<ImagenAnimal> obtenerPorAnimalIds(Set<Long> animalIds) {

        List<ImagenAnimal> resultado = new ArrayList<>();

        if (animalIds != null && !animalIds.isEmpty()) {

            resultado = imagenAnimalRepository.findByAnimalIdInOrderByAnimalIdAscOrdenAsc(animalIds);
        }

        return resultado;
    }

    @Override
    public List<ImagenAnimal> obtenerPrincipalesPorAnimalIds(Set<Long> animalIds) {

        List<ImagenAnimal> resultado = new ArrayList<>();

        if (animalIds != null && !animalIds.isEmpty()) {

            resultado = imagenAnimalRepository.findImagenesPrincipalesPorAnimalIds(animalIds);
        }

        return resultado;
    }

    @Override
    public List<ImagenAnimal> obtenerPorAnimalId(Long animalId) {

        List<ImagenAnimal> resultado = new ArrayList<>();

        if (animalId != null) {
            resultado = imagenAnimalRepository.findByAnimalIdOrderByOrdenAsc(animalId);
        }

        return resultado;
    }

    @Override
    public List<String> obtenerNombresArchivos() {

        return imagenAnimalRepository.findAllNombresArchivos();
    }

}