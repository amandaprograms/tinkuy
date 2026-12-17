package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AceptacionSolicitudDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoCandidaturaAdopcionEnum;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class ResolucionSolicitudServiceImpl implements ResolucionSolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final FichaPersonaRepository fichaPersonaRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;
    private final ArchivosService archivosService;

    @Override
    @Transactional
    public void aceptarSolicitudAdopcion(Long solicitudId, AceptacionSolicitudDto dto) {
        Optional<Solicitud> solicitudOptional = solicitudRepository.findById(solicitudId);
        if (solicitudOptional.isEmpty()) {
            throw new IllegalArgumentException("Solicitud no encontrada");
        }
        Solicitud solicitud = solicitudOptional.get();

        validarPdfObligatorio(dto.getArchivoDocumentoVinculante(), "archivoDocumentoVinculante", "Debes subir el contrato firmado para aceptar la solicitud");

        Persona persona = solicitud.getPersona();
        Optional<FichaPersona> fichaPersonaOptional = fichaPersonaRepository.findById(persona.getId());
        if (fichaPersonaOptional.isEmpty()) {
            throw new ValidacionException("fichaPersona", "Debes completar la ficha de la persona antes de aceptar la solicitud");
        }
        FichaPersona fichaPersona = fichaPersonaOptional.get();
        validarFichaPersonaCompleta(fichaPersona);

        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        if (candidaturas.isEmpty()) {
            throw new ValidacionException("candidatura", "La solicitud no tiene un animal asociado");
        }
        CandidaturaAdopcion candidaturaPrincipal = candidaturas.get(0);
        Animal animal = candidaturaPrincipal.getAnimal();

        Path documentoVinculanteGuardado = null;
        try {
            documentoVinculanteGuardado = archivosService.guardarPdfDocumentoVinculante(dto.getArchivoDocumentoVinculante());
            String urlArchivo = archivosService.obtenerUrlRelativa(documentoVinculanteGuardado);
            String hashSha256 = archivosService.calcularSha256(documentoVinculanteGuardado);
            LocalDateTime ahora = LocalDateTime.now();

            solicitud.setEstadoSolicitud(EstadoSolicitudEnum.APROBADA);
            solicitud.setFechaResolucion(ahora);
            solicitud.setFechaActualizacion(ahora);
            solicitudRepository.save(solicitud);

            for (CandidaturaAdopcion candidatura : candidaturas) {
                candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.FORMALIZADO);
                candidaturaAdopcionRepository.save(candidatura);
            }

            CustodiaAnimal custodia = new CustodiaAnimal();
            custodia.setFechaInicio(ahora);
            custodia.setObservaciones(dto.getObservaciones());
            custodia.setAnimal(animal);
            custodia.setPersona(persona);
            custodia.setSolicitud(solicitud);
            CustodiaAnimal custodiaGuardada = custodiaAnimalRepository.save(custodia);

            DocumentoAdopcion docAdopcion = new DocumentoAdopcion();
            docAdopcion.setFechaRegistro(ahora);
            docAdopcion.setFechaFirma(dto.getFechaFirma());
            docAdopcion.setFechaLimiteEsterilizacion(dto.getFechaLimiteEsterilizacion());
            docAdopcion.setObservaciones(dto.getObservaciones());
            docAdopcion.setUrlArchivo(urlArchivo);
            docAdopcion.setHashIntegridad(hashSha256);
            docAdopcion.setCustodiaAnimal(custodiaGuardada);
            documentoAdopcionRepository.save(docAdopcion);

            Optional<FichaAnimal> fichaAnimalOptional = fichaAnimalRepository.findById(animal.getId());
            if (fichaAnimalOptional.isPresent()) {
                FichaAnimal fichaAnimal = fichaAnimalOptional.get();
                fichaAnimal.setDisponibleAdopcion(false);
                fichaAnimal.setDisponibleAcogida(false);
                fichaAnimalRepository.save(fichaAnimal);
            }
        } catch (RuntimeException ex) {
            if (documentoVinculanteGuardado != null) {
                archivosService.eliminarSilenciosamente(documentoVinculanteGuardado);
            }
            throw ex;
        }
    }

    private void validarFichaPersonaCompleta(FichaPersona ficha) {
        boolean completa = true;
        if (ficha.getTipoDocumentoIdentidad() == null) {
            completa = false;
        }
        if (!hasText(ficha.getNumeroDocumentoIdentidad())) {
            completa = false;
        }
        if (ficha.getFechaNacimiento() == null) {
            completa = false;
        }
        if (!hasText(ficha.getDireccionBasica())) {
            completa = false;
        }
        if (!hasText(ficha.getCodigoPostal())) {
            completa = false;
        }
        if (!hasText(ficha.getCiudad())) {
            completa = false;
        }
        if (!hasText(ficha.getProvinciaEstado())) {
            completa = false;
        }
        if (ficha.getPais() == null) {
            completa = false;
        }
        if (!completa) {
            throw new ValidacionException("fichaPersona", "La ficha de persona está incompleta; complétala antes de aceptar");
        }
    }

    private void validarPdfObligatorio(MultipartFile archivo, String campo, String mensaje) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ValidacionException(campo, mensaje);
        }
        String nombre = archivo.getOriginalFilename();
        boolean esPdf = false;
        if (nombre != null) {
            String minusculas = nombre.toLowerCase();
            if (minusculas.endsWith(".pdf")) {
                esPdf = true;
            }
        }
        if (!esPdf) {
            throw new ValidacionException(campo, "El contrato debe ser un archivo PDF");
        }
    }

    private boolean hasText(String valor) {
        boolean tieneTexto = false;
        if (valor != null) {
            String limpio = valor.trim();
            if (!limpio.isEmpty()) {
                tieneTexto = true;
            }
        }
        return tieneTexto;
    }
}