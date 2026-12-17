package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AnimalCompletoDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.SituacionAnimalEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.CustodiaAnimalRepository;
import com.protectora.tinkuy.repositories.EstanciaAnimalRepository;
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
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final DocumentoAdopcionService documentoAdopcionService;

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

        TipoEstanciaEnum ubicacionInicial = animalCompletoDto.getUbicacionInicial();
        if (ubicacionInicial != TipoEstanciaEnum.PROTECTORA && ubicacionInicial != TipoEstanciaEnum.OTRO) {

            throw new ValidacionException("ubicacionInicial", "Debes seleccionar una ubicación inicial válida");
        }

        String numeroMicrochip = normalizarMicrochip(animalCompletoDto.getNumeroMicrochip());
        validarMicrochipUnico(numeroMicrochip, null);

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

        LocalDateTime fechaAlta = LocalDateTime.now();

        FichaAnimal ficha = new FichaAnimal();
        ficha.setAnimal(animal);
        ficha.setNumeroMicrochip(numeroMicrochip);
        ficha.setFechaAlta(fechaAlta);

        boolean urgente = false;
        if (animalCompletoDto.isUrgente()) {
            urgente = true;
        }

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

        CustodiaAnimal custodiaInicial = new CustodiaAnimal();
        custodiaInicial.setFechaInicio(fechaAlta);
        custodiaInicial.setFechaFin(null);
        custodiaInicial.setAnimal(animal);
        custodiaInicial.setPersona(null);
        custodiaAnimalRepository.save(custodiaInicial);

        EstanciaAnimal estanciaInicial = new EstanciaAnimal();
        estanciaInicial.setTipoEstancia(ubicacionInicial);
        estanciaInicial.setFechaInicio(fechaAlta);
        estanciaInicial.setFechaFin(null);
        estanciaInicial.setAnimal(animal);
        estanciaAnimalRepository.save(estanciaInicial);

        List<MultipartFile> imagenes = animalCompletoDto.getImagenesAGuardar();

        if (imagenes != null && !imagenes.isEmpty()) {

            List<String> archivosAlmacenados = new ArrayList<>();

            try {

                int indicePrincipal = -1;

                if (animalCompletoDto.getImagenPrincipal() != null) {

                    int indiceSeleccionado = animalCompletoDto.getImagenPrincipal();

                    boolean indiceEnRango = false;

                    if (indiceSeleccionado >= 0 && indiceSeleccionado < imagenes.size()) {
                        indiceEnRango = true;
                    }

                    if (indiceEnRango) {

                        MultipartFile archivoSeleccionado = imagenes.get(indiceSeleccionado);

                        if (archivoSeleccionado != null && !archivoSeleccionado.isEmpty()) {
                            indicePrincipal = indiceSeleccionado;
                        }
                    }
                }

                if (indicePrincipal == -1) {

                    boolean encontrado = false;
                    int indiceBusqueda = 0;

                    for (MultipartFile archivo : imagenes) {

                        if (!encontrado) {
                            if (archivo != null && !archivo.isEmpty()) {
                                indicePrincipal = indiceBusqueda;
                                encontrado = true;
                            }
                        }
                        indiceBusqueda = indiceBusqueda + 1;
                    }
                }

                if (indicePrincipal != -1) {

                    int orden = 1;
                    int indiceActual = 0;

                    for (MultipartFile archivo : imagenes) {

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

                            if (indiceActual == indicePrincipal) {
                                imagen.setOrden(0);
                            } else {
                                imagen.setOrden(orden);
                                orden = orden + 1;
                            }

                            imagenAnimalService.agregar(imagen);
                        }
                        indiceActual = indiceActual + 1;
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

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        return ficha;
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

        boolean marcandoFallecimiento = false;

        if (!yaFallecido && animalCompletoDto.isFallecido()) {
            marcandoFallecimiento = true;
        }

        boolean bloquearUrgencia = false;

        if (yaFallecido || marcandoFallecimiento) {
            bloquearUrgencia = true;
        }

        Raza raza = razaService.obtenerPorId(animalCompletoDto.getRazaId());

        if (!raza.getEspecie().getId().equals(animalCompletoDto.getEspecieId())) {
            throw new ValidacionException("La raza seleccionada no pertenece a la especie indicada");
        }

        boolean faltaMotivoUrgencia = false;

        if (!bloquearUrgencia && animalCompletoDto.isUrgente() && animalCompletoDto.getMotivoUrgencia() == null) {
            faltaMotivoUrgencia = true;
        }

        if (faltaMotivoUrgencia) {
            throw new ValidacionException("Debes indicar el motivo de urgencia");
        }

        String numeroMicrochip = normalizarMicrochip(animalCompletoDto.getNumeroMicrochip());
        validarMicrochipUnico(numeroMicrochip, ficha.getId());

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

        ficha.setNumeroMicrochip(numeroMicrochip);

        if (!bloquearUrgencia) {
            boolean urgenteEditado = false;
            if (animalCompletoDto.isUrgente()) {
                urgenteEditado = true;
            }
            ficha.setUrgente(urgenteEditado);

            if (urgenteEditado) {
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

        if (SituacionAnimalEnum.ESPERANDO_ENTREGA.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
        }

        if (SituacionAnimalEnum.ADOPTADO.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
            bloquearAcogida = true;
        }

        if (SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta().equals(situacionActual)) {

            Long animalId = ficha.getAnimal().getId();
            boolean tieneDocumentoVinculanteCerrado = false;
            List<DocumentoAdopcion> documentosAnimal = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
            if (documentosAnimal != null) {
                for (DocumentoAdopcion doc : documentosAnimal) {
                    if (doc != null) {
                        if (doc.getFechaAnulacion() != null || doc.getFechaResolucion() != null || doc.getFechaExtincion() != null) {
                            tieneDocumentoVinculanteCerrado = true;
                        }
                    }
                }
            }

            if (!tieneDocumentoVinculanteCerrado) {
                Set<Long> animalesIds = new HashSet<>();
                animalesIds.add(animalId);

                Map<Long, Solicitud> ultimasSolicitudes =
                        solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

                Solicitud ultimaSolicitud = ultimasSolicitudes.get(animalId);

                boolean adopcionAprobada = false;

                if (ultimaSolicitud != null) {
                    if (ultimaSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.APROBADA) {
                        if (ultimaSolicitud.getTipoSolicitud() == TipoSolicitudEnum.ADOPCION) {
                            adopcionAprobada = true;
                        }
                    }
                }

                if (adopcionAprobada) {
                    bloquearAdopcion = true;
                    bloquearAcogida = true;
                }
            }
        }

        boolean fichaNoDisponible = false;

        if (ficha.getFechaFallecimiento() != null || animalCompletoDto.isFallecido()) {
            fichaNoDisponible = true;
        }

        if (fichaNoDisponible) {

            ficha.setDisponibleAdopcion(false);
            ficha.setDisponibleAcogida(false);

        } else {

            if (!bloquearAdopcion) {
                boolean dispAdopcion = false;
                if (animalCompletoDto.isDisponibleAdopcion()) {
                    dispAdopcion = true;
                }
                ficha.setDisponibleAdopcion(dispAdopcion);
            }

            if (!bloquearAcogida) {
                boolean dispAcogida = false;
                if (animalCompletoDto.isDisponibleAcogida()) {
                    dispAcogida = true;
                }
                ficha.setDisponibleAcogida(dispAcogida);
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

            boolean fechaAnteriorNacimiento = false;

            if (animal.getFechaNacimiento() != null) {
                if (fechaFallecimiento.isBefore(animal.getFechaNacimiento())) {
                    fechaAnteriorNacimiento = true;
                }
            }

            if (fechaAnteriorNacimiento) {
                throw new ValidacionException(
                        "fechaFallecimiento",
                        "La fecha de fallecimiento no puede ser anterior a la fecha de nacimiento"
                );
            }

            ficha.setFechaFallecimiento(fechaFallecimiento);
            boolean estimadaFallecimiento = false;
            if (animalCompletoDto.isFechaFallecimientoEstimada()) {
                estimadaFallecimiento = true;
            }
            ficha.setEsFechaFallecimientoEstimada(estimadaFallecimiento);

            if (!yaFallecido) {
                animalFallecimientoService.procesarFallecimiento(ficha, fechaFallecimiento);
            }
        }

        List<Long> imagenesAEliminar = animalCompletoDto.getImagenesAEliminar();
        List<MultipartFile> imagenesNuevas = animalCompletoDto.getImagenesAGuardar();
        String ordenImagenes = animalCompletoDto.getOrdenImagenes();

        boolean hayImagenesAEliminar = false;

        if (imagenesAEliminar != null && !imagenesAEliminar.isEmpty()) {

            for (Long imagenId : imagenesAEliminar) {

                if (imagenId != null) {
                    hayImagenesAEliminar = true;
                }
            }
        }

        boolean hayImagenesNuevas = false;

        if (imagenesNuevas != null && !imagenesNuevas.isEmpty()) {

            for (MultipartFile archivo : imagenesNuevas) {

                if (archivo != null && !archivo.isEmpty()) {
                    hayImagenesNuevas = true;
                }
            }
        }

        boolean hayOrdenImagenes = false;

        if (ordenImagenes != null && !ordenImagenes.isBlank()) {
            hayOrdenImagenes = true;
        }

        List<Long> idsGuardadosSolicitados = new ArrayList<>();
        int cantidadClavesNuevas = 0;

        if (hayOrdenImagenes) {

            String[] clavesOrdenadas = ordenImagenes.split(",");

            for (String clave : clavesOrdenadas) {

                if (clave.startsWith("guardada-")) {

                    try {
                        Long imagenId = Long.parseLong(clave.substring("guardada-".length()));
                        idsGuardadosSolicitados.add(imagenId);
                    } catch (NumberFormatException e) {
                        throw new ValidacionException("El orden de las fotografías no es válido");
                    }

                } else if (clave.startsWith("nueva-")) {
                    cantidadClavesNuevas = cantidadClavesNuevas + 1;
                } else {
                    throw new ValidacionException("Se ha recibido una fotografía no válida");
                }
            }
        }

        boolean ordenGuardadoCambiado = false;

        if (hayOrdenImagenes) {

            List<ImagenAnimal> imagenesActuales = imagenAnimalService.obtenerPorAnimalId(animal.getId());
            List<Long> idsGuardadosActuales = new ArrayList<>();

            for (ImagenAnimal imagenActual : imagenesActuales) {

                if (imagenActual != null && imagenActual.getId() != null) {
                    idsGuardadosActuales.add(imagenActual.getId());
                }
            }

            if (!idsGuardadosSolicitados.equals(idsGuardadosActuales)) {
                ordenGuardadoCambiado = true;
            }
        }

        boolean hayCambiosEnImagenes = false;

        if (hayImagenesAEliminar || hayImagenesNuevas || ordenGuardadoCambiado) {
            hayCambiosEnImagenes = true;
        }

        if (hayCambiosEnImagenes) {

            if (hayImagenesAEliminar) {

                for (Long imagenId : imagenesAEliminar) {

                    if (imagenId != null) {
                        imagenAnimalGestionService.eliminarImagen(id, imagenId);
                    }
                }
            }

            List<Long> idsImagenesNuevas = new ArrayList<>();

            if (hayImagenesNuevas) {
                idsImagenesNuevas = imagenAnimalGestionService.agregarImagenes(id, imagenesNuevas);
            }

            List<Long> idsOrdenados = new ArrayList<>();

            if (hayOrdenImagenes) {

                String[] clavesOrdenadas = ordenImagenes.split(",");
                int indiceImagenNueva = 0;

                for (String clave : clavesOrdenadas) {

                    if (clave.startsWith("guardada-")) {

                        Long imagenId = Long.parseLong(clave.substring("guardada-".length()));
                        idsOrdenados.add(imagenId);

                    } else if (clave.startsWith("nueva-")) {

                        if (indiceImagenNueva < idsImagenesNuevas.size()) {
                            idsOrdenados.add(idsImagenesNuevas.get(indiceImagenNueva));
                            indiceImagenNueva = indiceImagenNueva + 1;
                        } else {
                            throw new ValidacionException("El orden de las fotografías no es válido");
                        }
                    }
                }

                if (cantidadClavesNuevas != idsImagenesNuevas.size()) {
                    throw new ValidacionException("El orden de las fotografías no es válido");
                }
            }

            imagenAnimalGestionService.reordenarImagenes(id, idsOrdenados);
        }
    }

    private String normalizarMicrochip(String microchipCrudo) {

        String microchipNormalizado = null;

        if (microchipCrudo != null && !microchipCrudo.isBlank()) {
            microchipNormalizado = microchipCrudo.trim();
        }

        return microchipNormalizado;
    }

    private void validarMicrochipUnico(String numeroMicrochip, Long fichaActualId) {

        if (numeroMicrochip != null) {

            List<FichaAnimal> fichasExistentes = fichaAnimalService.obtenerAnimalesConFicha();

            for (FichaAnimal fichaExistente : fichasExistentes) {

                if (fichaExistente != null && fichaExistente.getNumeroMicrochip() != null) {

                    String chipExistente = fichaExistente.getNumeroMicrochip().trim();

                    if (numeroMicrochip.equalsIgnoreCase(chipExistente)) {

                        boolean mismaFicha = false;

                        if (fichaActualId != null && fichaActualId.equals(fichaExistente.getId())) {
                            mismaFicha = true;
                        }

                        if (!mismaFicha) {
                            throw new ValidacionException(
                                    "numeroMicrochip",
                                    "Ya existe otro animal registrado con este número de microchip"
                            );
                        }
                    }
                }
            }
        }
    }
}