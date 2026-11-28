package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AnimalCompletoNuevoDTO;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.entities.Raza;
import com.protectora.tinkuy.exceptions.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AnimalCompletoNuevoServiceImpl implements AnimalCompletoNuevoService {

    private final AnimalService animalService;
    private final FichaAnimalService fichaAnimalService;
    private final RazaService razaService;
    private final ImagenAnimalService imagenAnimalService;
    private final ArchivosService archivosService;

    @Override
    @Transactional
    public void agregarAnimalCompleto(AnimalCompletoNuevoDTO animalCompletoNuevoDto) {

        Raza raza = razaService.obtenerPorId(animalCompletoNuevoDto.getRazaId());

        if (!raza.getEspecie().getId().equals(animalCompletoNuevoDto.getEspecieId())) {
            throw new ValidacionException("La raza seleccionada no pertenece a la especie indicada");
        }

        if (animalCompletoNuevoDto.isUrgente() && animalCompletoNuevoDto.getMotivoUrgencia() == null) {
            throw new ValidacionException("Debes indicar el motivo de urgencia");
        }

        Animal animal = new Animal();
        animal.setNombre(animalCompletoNuevoDto.getNombre());
        animal.setRaza(raza);
        animal.setSexo(animalCompletoNuevoDto.getSexo());
        animal.setTamano(animalCompletoNuevoDto.getTamano());
        animal.setFechaNacimiento(animalCompletoNuevoDto.getFechaNacimiento());

        if (animalCompletoNuevoDto.getFechaNacimiento() == null) {
            animal.setEsFechaNacimientoEstimada(false);
        } else {
            animal.setEsFechaNacimientoEstimada(animalCompletoNuevoDto.isFechaNacimientoEstimada());
        }

        animal.setEsterilizado(animalCompletoNuevoDto.getEsterilizado());
        animal.setPpp(animalCompletoNuevoDto.getPpp());

        animal = animalService.agregar(animal);

        FichaAnimal ficha = new FichaAnimal();
        ficha.setAnimal(animal);

        String numeroMicrochip = animalCompletoNuevoDto.getNumeroMicrochip();

        if (numeroMicrochip != null && numeroMicrochip.isBlank()) {
            numeroMicrochip = null;
        }

        ficha.setNumeroMicrochip(numeroMicrochip);

        ficha.setFechaAlta(LocalDateTime.now());

        boolean urgente = animalCompletoNuevoDto.isUrgente();

        ficha.setUrgente(urgente);

        if (urgente) {
            ficha.setMotivoUrgencia(animalCompletoNuevoDto.getMotivoUrgencia());
            ficha.setDetalleUrgencia(animalCompletoNuevoDto.getDetalleUrgencia());
        } else {
            ficha.setMotivoUrgencia(null);
            ficha.setDetalleUrgencia(null);
        }

        ficha.setHistoria(animalCompletoNuevoDto.getHistoria());
        ficha.setDesparasitadoInterno(animalCompletoNuevoDto.getDesparasitadoInterno());
        ficha.setDesparasitadoExterno(animalCompletoNuevoDto.getDesparasitadoExterno());
        ficha.setVacunasAlDia(animalCompletoNuevoDto.getVacunasAlDia());
        ficha.setCompatibilidadPerros(animalCompletoNuevoDto.getCompatibilidadPerros());
        ficha.setCompatibilidadGatos(animalCompletoNuevoDto.getCompatibilidadGatos());
        ficha.setCompatibilidadNinos(animalCompletoNuevoDto.getCompatibilidadNinos());
        ficha.setDisponibleAdopcion(animalCompletoNuevoDto.isDisponibleAdopcion());
        ficha.setDisponibleAcogida(animalCompletoNuevoDto.isDisponibleAcogida());

        fichaAnimalService.agregar(ficha);

        List<MultipartFile> imagenes = animalCompletoNuevoDto.getImagenesArchivos();

        if (imagenes != null && !imagenes.isEmpty()) {

            List<String> archivosAlmacenados = new ArrayList<>();

            try {

                int indicePrincipal = -1;

                if (animalCompletoNuevoDto.getImagenPrincipal() != null) {

                    int indiceSeleccionado = animalCompletoNuevoDto.getImagenPrincipal();

                    if (indiceSeleccionado >= 0 && indiceSeleccionado < imagenes.size()) {

                        MultipartFile archivoSeleccionado = imagenes.get(indiceSeleccionado);

                        if (archivoSeleccionado != null && !archivoSeleccionado.isEmpty()) {
                            indicePrincipal = indiceSeleccionado;
                        }
                    }
                }

                if (indicePrincipal == -1) {

                    boolean encontrado = false;

                    for (int i = 0; i < imagenes.size(); i++) {

                        if (!encontrado) {
                            MultipartFile archivo = imagenes.get(i);

                            if (archivo != null && !archivo.isEmpty()) {
                                indicePrincipal = i;
                                encontrado = true;
                            }
                        }
                    }
                }

                if (indicePrincipal != -1) {

                    int orden = 1;

                    for (int i = 0; i < imagenes.size(); i++) {

                        MultipartFile archivo = imagenes.get(i);

                        if (archivo != null && !archivo.isEmpty()) {

                            String nombreArchivo = archivosService.almacenarImagen(archivo);

                            archivosAlmacenados.add(nombreArchivo);

                            ImagenAnimal imagen = new ImagenAnimal();
                            imagen.setAnimal(animal);
                            imagen.setUrlArchivo(nombreArchivo);

                            if (animal.getNombre() != null && !animal.getNombre().isBlank()) {
                                imagen.setTextoAlternativo("Fotografía de " + animal.getNombre());
                            } else {
                                imagen.setTextoAlternativo("Fotografía del animal");
                            }

                            if (i == indicePrincipal) {
                                imagen.setOrden(0);
                            } else {
                                imagen.setOrden(orden);
                                orden++;
                            }

                            imagenAnimalService.agregar(imagen);
                        }
                    }
                }

            } catch (RuntimeException e) {

                for (String nombreArchivo : archivosAlmacenados) {

                    try {
                        archivosService.eliminarImagen(nombreArchivo);
                    } catch (RuntimeException errorLimpieza) {
                        e.addSuppressed(errorLimpieza);
                    }
                }

                throw e;
            }
        }
    }
}