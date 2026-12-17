package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.ImagenAnimalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class ImagenAnimalGestionServiceImpl implements ImagenAnimalGestionService {

    private final FichaAnimalService fichaAnimalService;
    private final ImagenAnimalRepository imagenAnimalRepository;
    private final ArchivosService archivosService;

    @Override
    @Transactional
    public List<Long> agregarImagenes(Long fichaId, List<MultipartFile> imagenes) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(fichaId);
        Animal animal = ficha.getAnimal();

        List<ImagenAnimal> imagenesActuales = imagenAnimalRepository.findByAnimalIdOrderByOrdenAsc(animal.getId());

        int siguienteOrden = 0;

        for (ImagenAnimal imagenActual : imagenesActuales) {

            if (imagenActual.getOrden() >= siguienteOrden) {
                siguienteOrden = imagenActual.getOrden() + 1;
            }
        }

        List<Long> imagenesIds = new ArrayList<>();
        List<String> archivosGuardados = new ArrayList<>();

        registrarBorradoSiRollback(archivosGuardados);

        if (imagenes != null) {

            for (MultipartFile imagen : imagenes) {

                if (imagen != null && !imagen.isEmpty()) {

                    String nombreArchivo = archivosService.almacenarImagen(imagen);

                    archivosGuardados.add(nombreArchivo);

                    ImagenAnimal imagenAnimal = new ImagenAnimal();

                    imagenAnimal.setUrlArchivo(nombreArchivo);

                    String nombreAnimal = animal.getNombre();

                    String textoAlternativo;

                    if (nombreAnimal == null || nombreAnimal.isBlank()) {

                        textoAlternativo = "Fotografía del animal";

                    } else {

                        textoAlternativo = "Fotografía de " + nombreAnimal;

                    }

                    imagenAnimal.setTextoAlternativo(textoAlternativo);
                    imagenAnimal.setOrden(siguienteOrden);
                    imagenAnimal.setAnimal(animal);

                    ImagenAnimal imagenGuardada = imagenAnimalRepository.save(imagenAnimal);
                    imagenesIds.add(imagenGuardada.getId());

                    siguienteOrden = siguienteOrden + 1;
                }
            }
        }

        return imagenesIds;
    }

    @Override
    @Transactional
    public void eliminarImagen(Long fichaId, Long imagenId) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(fichaId);
        Long animalId = ficha.getAnimal().getId();

        ImagenAnimal imagen = obtenerImagenDelAnimal(animalId, imagenId);
        String nombreArchivo = imagen.getUrlArchivo();

        List<ImagenAnimal> imagenes = imagenAnimalRepository.findByAnimalIdOrderByOrdenAsc(animalId);

        imagenes.remove(imagen);

        imagenAnimalRepository.delete(imagen);
        imagenAnimalRepository.flush();

        actualizarOrden(imagenes);

        registrarBorradoTrasCommitAlEliminar(nombreArchivo);
    }

    @Override
    @Transactional
    public void reordenarImagenes(Long fichaId, List<Long> imagenesIds) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(fichaId);
        Long animalId = ficha.getAnimal().getId();

        List<ImagenAnimal> imagenes = imagenAnimalRepository.findByAnimalIdOrderByOrdenAsc(animalId);

        if (imagenesIds == null) {

            throw new ValidacionException("El orden de las imágenes enviado no es válido");
        }

        if (imagenesIds.size() != imagenes.size()) {

            throw new ValidacionException("El orden de las imágenes enviado no es válido");
        }

        Set<Long> imagenesUnicas = new HashSet<>();

        for (Long imagenId : imagenesIds) {
            imagenesUnicas.add(imagenId);
        }

        if (imagenesUnicas.size() != imagenesIds.size()) {

            throw new ValidacionException("El orden de las imágenes enviado no es válido");
        }

        List<ImagenAnimal> nuevoOrden = new ArrayList<>();

        for (Long imagenId : imagenesIds) {
            nuevoOrden.add(obtenerImagenDelAnimal(animalId, imagenId));
        }

        actualizarOrden(nuevoOrden);
    }

    private ImagenAnimal obtenerImagenDelAnimal(Long animalId, Long imagenId) {

        Optional<ImagenAnimal> imagenOpt = imagenAnimalRepository.findById(imagenId);
        if (imagenOpt.isEmpty()) {
            throw new RecursoNoEncontradoException("No se ha encontrado la imagen");
        }
        ImagenAnimal imagen = imagenOpt.get();

        if (imagen.getAnimal() == null || !animalId.equals(imagen.getAnimal().getId())) {

            throw new ValidacionException("La imagen no pertenece a este animal");
        }

        return imagen;
    }

    private void actualizarOrden(List<ImagenAnimal> imagenes) {

        asignarOrden(imagenes, -1, -1);
        imagenAnimalRepository.saveAllAndFlush(imagenes);

        asignarOrden(imagenes, 0, 1);
        imagenAnimalRepository.saveAllAndFlush(imagenes);
    }

    private void asignarOrden(List<ImagenAnimal> imagenes, int ordenInicial, int incremento) {

        int orden = ordenInicial;

        for (ImagenAnimal imagen : imagenes) {
            imagen.setOrden(orden);
            orden = orden + incremento;
        }
    }

    private void registrarBorradoSiRollback(List<String> archivosGuardados) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {

                        if (status == TransactionSynchronization.STATUS_ROLLED_BACK) {

                            for (String archivo : archivosGuardados) {

                                try {

                                    archivosService.eliminarImagen(archivo);

                                } catch (RuntimeException e) {
                                    log.error("No se pudo eliminar el archivo {} después del rollback", archivo, e);
                                }
                            }
                        }
                    }
                }
        );
    }

    private void registrarBorradoTrasCommitAlEliminar(String nombreArchivo) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {

                        try {

                            archivosService.eliminarImagen(nombreArchivo);

                        } catch (RuntimeException e) {
                            log.error("No se pudo eliminar el archivo {} después del commit", nombreArchivo, e);
                        }
                    }
                }
        );
    }
}