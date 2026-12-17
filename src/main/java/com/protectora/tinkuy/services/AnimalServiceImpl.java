package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.CustodiaAnimal;
import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.AnimalRepository;
import com.protectora.tinkuy.repositories.CustodiaAnimalRepository;
import com.protectora.tinkuy.repositories.DocumentoAdopcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class AnimalServiceImpl implements AnimalService {

    private final AnimalRepository animalRepository;
    private final ImagenAnimalService imagenAnimalService;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;

    @Override
    public List<Animal> obtenerTodos() {
        List<Animal> animales = animalRepository.findAll();
        return animales;
    }

    @Override
    public Animal obtenerPorId(Long id) {
        Optional<Animal> animalOpt = animalRepository.findById(id);
        if (animalOpt.isEmpty()) {
            throw new AnimalNoEncontradoException("No se ha encontrado el animal");
        }
        Animal animal = animalOpt.get();
        return animal;
    }

    @Override
    @Transactional
    public Animal agregar(Animal animal) {
        Animal guardado = animalRepository.save(animal);
        return guardado;
    }

    @Override
    @Transactional
    public Animal editar(Animal animal) {
        obtenerPorId(animal.getId());
        Animal editado = animalRepository.save(animal);
        return editado;
    }

    @Override
    public List<ImagenAnimal> obtenerImagenesPorAnimalIds(Set<Long> animalIds) {
        List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPorAnimalIds(animalIds);
        return imagenes;
    }

    @Override
    public List<ImagenAnimal> obtenerImagenesPorAnimalId(Long animalId) {
        List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPorAnimalId(animalId);
        return imagenes;
    }

    @Override
    public List<ImagenAnimal> obtenerImagenesPrincipalesPorAnimalIds(Set<Long> animalIds) {
        List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPrincipalesPorAnimalIds(animalIds);
        return imagenes;
    }

    @Override
    @Transactional
    public void confirmarEsterilizacion(Long id) {
        confirmarEsterilizacion(id, LocalDate.now());
    }

    @Override
    @Transactional
    public void confirmarEsterilizacion(Long id, LocalDate fechaEsterilizacionAcreditada) {
        if (fechaEsterilizacionAcreditada == null) {
            throw new ValidacionException("Debe indicar la fecha de esterilización acreditada.");
        }

        Animal animal = obtenerPorId(id);
        animal.setEsterilizado(Boolean.TRUE);
        animalRepository.save(animal);

        List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(id);
        if (custodiasActivas != null) {
            for (CustodiaAnimal custodia : custodiasActivas) {
                if (custodia != null) {
                    if (custodia.getId() != null) {
                        List<DocumentoAdopcion> documentosVigentes = documentoAdopcionRepository
                                .findVigentesByCustodiaAnimalId(custodia.getId());
                        if (documentosVigentes != null) {
                            for (DocumentoAdopcion doc : documentosVigentes) {
                                if (doc != null) {
                                    doc.setFechaEsterilizacionAcreditada(fechaEsterilizacionAcreditada);
                                    documentoAdopcionRepository.save(doc);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
