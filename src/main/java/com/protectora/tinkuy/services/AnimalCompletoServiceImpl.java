package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AnimalCompletoDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.SituacionAnimalEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RequiredArgsConstructor
@Service
public class AnimalCompletoServiceImpl implements AnimalCompletoService {

    private final AnimalService animalService;
    private final FichaAnimalService fichaAnimalService;
    private final RazaService razaService;
    private final ImagenAnimalService imagenAnimalService;
    private final ImagenAnimalGestionService imagenAnimalGestionService;
    private final ArchivosService archivosService;
    private final SolicitudAnimalService solicitudAnimalService;
    private final AnimalFallecimientoService animalFallecimientoService;

    @Override
    @Transactional
    public void agregarAnimalCompleto(AnimalCompletoDto animalCompletoDto) {

        Raza raza = razaService.obtenerPorId(animalCompletoDto.getRazaId());

        if (!raza.getEspecie().getId().equals(animalCompletoDto.getEspecieId())) {

            throw new ValidacionException("La raza seleccionada no pertenece a la especie indicada");
        }

        if (animalCompletoDto.isUrgente() && animalCompletoDto.getMotivoUrgencia() == null) {

            throw new ValidacionException("Debes indicar el motivo de urgencia");
        }

        Animal animal = new Animal();
        animal.setNombre(animalCompletoDto.getNombre());
        animal.setRaza(raza);
        animal.setSexo(animalCompletoDto.getSexo());
        animal.setTamano(animalCompletoDto.getTamano());
        animal.setFechaNacimiento(animalCompletoDto.getFechaNacimiento());

        if (animalCompletoDto.getFechaNacimiento() == null) {

            animal.setEsFechaNacimientoEstimada(false);
        } else {

            animal.setEsFechaNacimientoEstimada(animalCompletoDto.isFechaNacimientoEstimada());
        }

        animal.setEsterilizado(animalCompletoDto.getEsterilizado());
        animal.setPpp(animalCompletoDto.getPpp());

        animal = animalService.agregar(animal);

        FichaAnimal ficha = new FichaAnimal();
        ficha.setAnimal(animal);

        String numeroMicrochip = animalCompletoDto.getNumeroMicrochip();

        if (numeroMicrochip != null && numeroMicrochip.isBlank()) {
            numeroMicrochip = null;
        }

        ficha.setNumeroMicrochip(numeroMicrochip);
        ficha.setFechaAlta(LocalDateTime.now());

        boolean urgente = animalCompletoDto.isUrgente();

        ficha.setUrgente(urgente);

        if (urgente) {
            ficha.setMotivoUrgencia(animalCompletoDto.getMotivoUrgencia());
            ficha.setDetalleUrgencia(animalCompletoDto.getDetalleUrgencia());
        } else {
            ficha.setMotivoUrgencia(null);
            ficha.setDetalleUrgencia(null);
        }

        ficha.setHistoria(animalCompletoDto.getHistoria());
        ficha.setDesparasitadoInterno(animalCompletoDto.getDesparasitadoInterno());
        ficha.setDesparasitadoExterno(animalCompletoDto.getDesparasitadoExterno());
        ficha.setVacunasAlDia(animalCompletoDto.getVacunasAlDia());
        ficha.setCompatibilidadPerros(animalCompletoDto.getCompatibilidadPerros());
        ficha.setCompatibilidadGatos(animalCompletoDto.getCompatibilidadGatos());
        ficha.setCompatibilidadNinos(animalCompletoDto.getCompatibilidadNinos());
        ficha.setDisponibleAdopcion(animalCompletoDto.isDisponibleAdopcion());
        ficha.setDisponibleAcogida(animalCompletoDto.isDisponibleAcogida());

        fichaAnimalService.agregar(ficha);

        List<MultipartFile> imagenes = animalCompletoDto.getImagenesAGuardar();

        if (imagenes != null && !imagenes.isEmpty()) {

            List<String> archivosAlmacenados = new ArrayList<>();

            try {

                int indicePrincipal = -1;

                if (animalCompletoDto.getImagenPrincipal() != null) {

                    int indiceSeleccionado = animalCompletoDto.getImagenPrincipal();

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

    @Override
    @Transactional(readOnly = true)
    public FichaAnimal obtenerAnimalCompletoParaEditar(Long id) {

        return fichaAnimalService.obtenerPorId(id);
    }

    @Override
    @Transactional
    public void editarAnimalCompleto(Long id, AnimalCompletoDto animalCompletoDto) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        Animal animal = ficha.getAnimal();

        boolean yaFallecido = false;

        if (ficha.getFechaFallecimiento() != null) {
            yaFallecido = true;
        }

        if (yaFallecido) {
            animalCompletoDto.setFallecido(true);
        }

        boolean marcandoFallecimiento = !yaFallecido && animalCompletoDto.isFallecido();
        boolean bloquearUrgencia = yaFallecido || marcandoFallecimiento;

        Raza raza = razaService.obtenerPorId(animalCompletoDto.getRazaId());

        if (!raza.getEspecie().getId().equals(animalCompletoDto.getEspecieId())) {
            throw new ValidacionException("La raza seleccionada no pertenece a la especie indicada");
        }

        if (!bloquearUrgencia
                && animalCompletoDto.isUrgente()
                && animalCompletoDto.getMotivoUrgencia() == null) {
            throw new ValidacionException("Debes indicar el motivo de urgencia");
        }

        animal.setNombre(animalCompletoDto.getNombre());
        animal.setRaza(raza);
        animal.setSexo(animalCompletoDto.getSexo());
        animal.setTamano(animalCompletoDto.getTamano());
        animal.setFechaNacimiento(animalCompletoDto.getFechaNacimiento());

        if (animalCompletoDto.getFechaNacimiento() == null) {
            animal.setEsFechaNacimientoEstimada(false);
        } else {
            animal.setEsFechaNacimientoEstimada(animalCompletoDto.isFechaNacimientoEstimada());
        }

        animal.setEsterilizado(animalCompletoDto.getEsterilizado());
        animal.setPpp(animalCompletoDto.getPpp());

        String numeroMicrochip = animalCompletoDto.getNumeroMicrochip();

        if (numeroMicrochip != null && numeroMicrochip.isBlank()) {
            numeroMicrochip = null;
        }

        ficha.setNumeroMicrochip(numeroMicrochip);

        if (!bloquearUrgencia) {
            ficha.setUrgente(animalCompletoDto.isUrgente());

            if (animalCompletoDto.isUrgente()) {
                ficha.setMotivoUrgencia(animalCompletoDto.getMotivoUrgencia());
                ficha.setDetalleUrgencia(animalCompletoDto.getDetalleUrgencia());
            } else {
                ficha.setMotivoUrgencia(null);
                ficha.setDetalleUrgencia(null);
            }
        }

        ficha.setHistoria(animalCompletoDto.getHistoria());
        ficha.setDesparasitadoInterno(animalCompletoDto.getDesparasitadoInterno());
        ficha.setDesparasitadoExterno(animalCompletoDto.getDesparasitadoExterno());
        ficha.setVacunasAlDia(animalCompletoDto.getVacunasAlDia());
        ficha.setCompatibilidadPerros(animalCompletoDto.getCompatibilidadPerros());
        ficha.setCompatibilidadGatos(animalCompletoDto.getCompatibilidadGatos());
        ficha.setCompatibilidadNinos(animalCompletoDto.getCompatibilidadNinos());

        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);

        boolean bloquearAdopcion = false;
        boolean bloquearAcogida = false;

        if (SituacionAnimalEnum.EN_TRAMITE_ADOPCION.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
        }

        if (SituacionAnimalEnum.ADOPTADO.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
            bloquearAcogida = true;
        }

        if (SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta().equals(situacionActual)) {

            Long animalId = ficha.getAnimal().getId();

            Set<Long> animalesIds = new HashSet<>();
            animalesIds.add(animalId);

            Map<Long, Solicitud> ultimasSolicitudes =
                    solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

            Solicitud ultimaSolicitud = ultimasSolicitudes.get(animalId);

            if (ultimaSolicitud != null
                    && ultimaSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.APROBADA
                    && ultimaSolicitud.getTipoSolicitud() == TipoSolicitudEnum.ADOPCION) {

                bloquearAdopcion = true;
                bloquearAcogida = true;
            }
        }

        if (ficha.getFechaFallecimiento() != null || animalCompletoDto.isFallecido()) {

            ficha.setDisponibleAdopcion(false);
            ficha.setDisponibleAcogida(false);

        } else {

            if (!bloquearAdopcion) {
                ficha.setDisponibleAdopcion(animalCompletoDto.isDisponibleAdopcion());
            }

            if (!bloquearAcogida) {
                ficha.setDisponibleAcogida(animalCompletoDto.isDisponibleAcogida());
            }
        }

        if (animalCompletoDto.isFallecido()) {

            LocalDate fechaFallecimiento = animalCompletoDto.getFechaFallecimiento();

            if (fechaFallecimiento == null) {
                throw new ValidacionException(
                        "fechaFallecimiento",
                        "Debes indicar la fecha de fallecimiento"
                );
            }

            if (fechaFallecimiento.isAfter(LocalDate.now())) {
                throw new ValidacionException(
                        "fechaFallecimiento",
                        "La fecha de fallecimiento no puede ser futura"
                );
            }

            if (animal.getFechaNacimiento() != null &&
                    fechaFallecimiento.isBefore(animal.getFechaNacimiento())) {
                throw new ValidacionException(
                        "fechaFallecimiento",
                        "La fecha de fallecimiento no puede ser anterior a la fecha de nacimiento"
                );
            }

            ficha.setFechaFallecimiento(fechaFallecimiento);
            ficha.setEsFechaFallecimientoEstimada(
                    animalCompletoDto.isFechaFallecimientoEstimada()
            );

            if (!yaFallecido) {
                animalFallecimientoService.procesarFallecimiento(ficha, fechaFallecimiento);
            }
        }

        List<Long> imagenesAEliminar = animalCompletoDto.getImagenesAEliminar();

        if (imagenesAEliminar != null && !imagenesAEliminar.isEmpty()) {

            for (Long imagenId : imagenesAEliminar) {

                if (imagenId != null) {
                    imagenAnimalGestionService.eliminarImagen(id, imagenId);
                }
            }
        }

        List<MultipartFile> imagenesNuevas = animalCompletoDto.getImagenesAGuardar();

        List<Long> idsImagenesNuevas = new ArrayList<>();

        if (imagenesNuevas != null && !imagenesNuevas.isEmpty()) {
            idsImagenesNuevas = imagenAnimalGestionService.agregarImagenes(id, imagenesNuevas);
        }

        String ordenImagenes = animalCompletoDto.getOrdenImagenes();

        List<Long> idsOrdenados = new ArrayList<>();

        if (ordenImagenes != null && !ordenImagenes.isBlank()) {

            String[] clavesOrdenadas = ordenImagenes.split(",");
            int indiceImagenNueva = 0;

            for (String clave : clavesOrdenadas) {

                if (clave.startsWith("guardada-")) {

                    try {
                        Long imagenId = Long.parseLong(clave.substring("guardada-".length()));
                        idsOrdenados.add(imagenId);
                    } catch (NumberFormatException e) {
                        throw new ValidacionException("El orden de las fotografías no es válido");
                    }

                } else if (clave.startsWith("nueva-")) {

                    if (indiceImagenNueva < idsImagenesNuevas.size()) {
                        idsOrdenados.add(idsImagenesNuevas.get(indiceImagenNueva));
                        indiceImagenNueva++;
                    } else {
                        throw new ValidacionException("El orden de las fotografías no es válido");
                    }

                } else {
                    throw new ValidacionException("Se ha recibido una fotografía no válida");
                }
            }
        }

        imagenAnimalGestionService.reordenarImagenes(id, idsOrdenados);
    }
}
