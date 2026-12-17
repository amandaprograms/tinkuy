package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoCandidaturaAdopcionEnum;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.MotivoFinEstanciaCustodiaEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class GestionAdopcionServiceImpl implements GestionAdopcionService {

    private final SolicitudRepository solicitudRepository;
    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final AnimalRepository animalRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final ArchivosService archivosService;

    @Transactional
    @Override
    public void formalizarAdopcion(Long solicitudId,
                                   MultipartFile archivoDocumentoVinculante,
                                   LocalDate fechaFirma,
                                   LocalDate fechaLimiteEsterilizacion,
                                   String observaciones) {
        if (solicitudId == null) {
            throw new IllegalArgumentException("El identificador de la solicitud es obligatorio");
        }
        Optional<Solicitud> solicitudOpt = solicitudRepository.findById(solicitudId);
        if (solicitudOpt.isEmpty()) {
            throw new IllegalArgumentException("Solicitud no encontrada");
        }
        Solicitud solicitud = solicitudOpt.get();
        if (solicitud.getEstadoSolicitud() != EstadoSolicitudEnum.APROBADA) {
            throw new ValidacionException("estadoSolicitud", "Solo se pueden formalizar solicitudes aprobadas");
        }
        if (fechaFirma == null) {
            throw new ValidacionException("fechaFirma", "La fecha de firma es obligatoria");
        }
        if (fechaFirma.isAfter(LocalDate.now())) {
            throw new ValidacionException("fechaFirma", "La fecha de firma no puede ser posterior a hoy");
        }
        boolean hayArchivo = false;
        if (archivoDocumentoVinculante != null) {
            if (!archivoDocumentoVinculante.isEmpty()) {
                hayArchivo = true;
            }
        }
        if (!hayArchivo) {
            throw new ValidacionException("archivoDocumentoVinculante", "Debes adjuntar el DocumentoVinculante en PDF");
        }

        Optional<CustodiaAnimal> custodiaExistenteOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitud.getId());
        if (custodiaExistenteOpt.isPresent()) {
            Long custodiaExistenteId = custodiaExistenteOpt.get().getId();
            List<DocumentoAdopcion> documentosVigentes = documentoAdopcionRepository
                    .findVigentesByCustodiaAnimalId(custodiaExistenteId);
            if (documentosVigentes != null && !documentosVigentes.isEmpty()) {
                throw new ValidacionException("archivoDocumentoVinculante", "Ya existe un DocumentoVinculante de adopción vigente para esta solicitud");
            }
            boolean yaTuvoDocumentoVinculante = false;
            if (custodiaExistenteId != null) {
                List<DocumentoAdopcion> todosDocumentos = documentoAdopcionRepository.findAll();
                if (todosDocumentos != null) {
                    for (DocumentoAdopcion doc : todosDocumentos) {
                        if (doc != null && doc.getCustodiaAnimal() != null && custodiaExistenteId.equals(doc.getCustodiaAnimal().getId())) {
                            yaTuvoDocumentoVinculante = true;
                        }
                    }
                }
            }
            if (yaTuvoDocumentoVinculante) {
                throw new ValidacionException("archivoDocumentoVinculante", "Esta solicitud ya tuvo un DocumentoVinculante de adopción formalizado");
            }
        }

        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        CandidaturaAdopcion candidatura = null;
        Long animalIdCandidatura = null;
        if (candidaturas != null) {
            for (CandidaturaAdopcion c : candidaturas) {
                if (c != null) {
                    if (c.getAnimal() != null && c.getAnimal().getId() != null && animalIdCandidatura == null) {
                        animalIdCandidatura = c.getAnimal().getId();
                    }
                    if (candidatura == null) {
                        if (c.getEstadoCandidatura() != EstadoCandidaturaAdopcionEnum.DESCARTADO) {
                            if (c.getEstadoCandidatura() != EstadoCandidaturaAdopcionEnum.CANCELADO) {
                                candidatura = c;
                            }
                        }
                    }
                }
            }
        }
        if (candidatura == null) {
            validarAnimalNoFallecido(
                    animalIdCandidatura,
                    "No se puede formalizar ni subir el contrato porque el animal ha fallecido"
            );
            throw new ValidacionException("candidatura", "La solicitud no tiene una candidatura válida para formalizar");
        }

        Animal animal = candidatura.getAnimal();
        Persona persona = solicitud.getPersona();
        if (animal == null) {
            throw new ValidacionException("animal", "La candidatura no tiene animal asociado");
        }
        if (persona == null) {
            throw new ValidacionException("persona", "La solicitud no tiene persona asociada");
        }
        validarAnimalNoFallecido(animal.getId(), "No se puede formalizar ni subir el contrato porque el animal ha fallecido");

        boolean yaEsterilizado = false;
        if (Boolean.TRUE.equals(animal.getEsterilizado())) {
            yaEsterilizado = true;
        }

        LocalDate fechaLimiteEfectiva = null;
        if (!yaEsterilizado) {
            if (fechaLimiteEsterilizacion == null) {
                throw new ValidacionException(
                        "fechaLimiteEsterilizacion",
                        "Debes indicar una fecha límite de esterilización porque el animal no está esterilizado"
                );
            }
            if (fechaLimiteEsterilizacion.isBefore(LocalDate.now())) {
                throw new ValidacionException(
                        "fechaLimiteEsterilizacion",
                        "La fecha límite de esterilización no puede ser anterior a hoy"
                );
            }
            fechaLimiteEfectiva = fechaLimiteEsterilizacion;
        }

        Path rutaGuardada = null;
        try {
            rutaGuardada = archivosService.guardarPdfDocumentoVinculante(archivoDocumentoVinculante);
            String urlRelativa = archivosService.obtenerUrlRelativa(rutaGuardada);
            String hashSha256 = archivosService.calcularSha256(rutaGuardada);
            LocalDateTime ahora = LocalDateTime.now();
            LocalDateTime inicioCustodia = fechaFirma.atStartOfDay();
            if (fechaFirma.equals(LocalDate.now())) {
                inicioCustodia = LocalDateTime.of(fechaFirma, LocalTime.now());
            }
            String observacionesLimpias = normalizarTexto(observaciones);

            List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animal.getId());
            if (custodiasActivas != null) {
                for (CustodiaAnimal custodiaPrevia : custodiasActivas) {
                    if (custodiaPrevia != null) {
                        custodiaPrevia.setFechaFin(inicioCustodia);
                        custodiaPrevia.setMotivoFin(MotivoFinEstanciaCustodiaEnum.ADOPCION);
                        custodiaAnimalRepository.save(custodiaPrevia);
                    }
                }
            }

            CustodiaAnimal custodia = new CustodiaAnimal();
            custodia.setFechaInicio(inicioCustodia);
            custodia.setFechaFin(null);
            custodia.setObservaciones(observacionesLimpias);
            custodia.setAnimal(animal);
            custodia.setPersona(persona);
            custodia.setSolicitud(solicitud);
            CustodiaAnimal custodiaGuardada = custodiaAnimalRepository.save(custodia);

            DocumentoAdopcion documento = new DocumentoAdopcion();
            documento.setFechaRegistro(ahora);
            documento.setFechaFirma(fechaFirma);
            documento.setFechaAnulacion(null);
            documento.setMotivoAnulacion(null);
            documento.setFechaResolucion(null);
            documento.setMotivoResolucion(null);
            documento.setFechaExtincion(null);
            documento.setFechaLimiteEsterilizacion(fechaLimiteEfectiva);
            documento.setFechaEsterilizacionAcreditada(null);
            documento.setObservaciones(observacionesLimpias);
            documento.setUrlArchivo(urlRelativa);
            documento.setHashIntegridad(hashSha256);
            documento.setCustodiaAnimal(custodiaGuardada);
            documentoAdopcionRepository.save(documento);

            if (candidatura.getEstadoCandidatura() != EstadoCandidaturaAdopcionEnum.FORMALIZADO) {
                candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.FORMALIZADO);
                candidaturaAdopcionRepository.save(candidatura);
            }

            solicitud.setFechaActualizacion(ahora);
            solicitudRepository.save(solicitud);
        } catch (RuntimeException e) {
            archivosService.eliminarSilenciosamente(rutaGuardada);
            throw e;
        }
    }

    @Transactional
    @Override
    public void confirmarEsterilizacion(Long solicitudId, LocalDate fechaEsterilizacionAcreditada) {
        if (solicitudId == null) {
            throw new IllegalArgumentException("El identificador de la solicitud es obligatorio");
        }
        LocalDate fechaAcreditada = LocalDate.now();
        if (fechaEsterilizacionAcreditada != null) {
            fechaAcreditada = fechaEsterilizacionAcreditada;
        }
        Optional<CustodiaAnimal> custodiaOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitudId);
        if (custodiaOpt.isEmpty()) {
            throw new ValidacionException("custodiaAnimal", "No existe una custodia registrada para esta solicitud");
        }
        CustodiaAnimal custodia = custodiaOpt.get();
        Animal animal = custodia.getAnimal();
        if (animal != null) {
            validarAnimalNoFallecido(animal.getId(), "No se puede confirmar la esterilización porque el animal ha fallecido");
        }
        List<DocumentoAdopcion> documentos = documentoAdopcionRepository
                .findVigentesByCustodiaAnimalId(custodia.getId());
        DocumentoAdopcion documentoObjetivo = null;
        if (documentos != null) {
            if (!documentos.isEmpty()) {
                documentoObjetivo = documentos.get(0);
            }
        }
        if (documentoObjetivo == null) {
            throw new ValidacionException("documentoAdopcion", "No existe un documento de adopción vigente para esta solicitud");
        }
        documentoObjetivo.setFechaEsterilizacionAcreditada(fechaAcreditada);
        documentoAdopcionRepository.save(documentoObjetivo);
        if (animal != null) {
            animal.setEsterilizado(Boolean.TRUE);
            animalRepository.save(animal);
        }
    }

    private void validarAnimalNoFallecido(Long animalId, String mensajeError) {
        if (animalId != null) {
            Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findById(animalId);
            if (fichaOpt.isPresent()) {
                FichaAnimal ficha = fichaOpt.get();
                if (ficha.getFechaFallecimiento() != null) {
                    throw new ValidacionException("animal", mensajeError);
                }
            }
        }
    }

    private String normalizarTexto(String texto) {
        String resultado = null;
        if (texto != null) {
            String recortado = texto.trim();
            if (!recortado.isEmpty()) {
                resultado = recortado;
            }
        }
        return resultado;
    }
}