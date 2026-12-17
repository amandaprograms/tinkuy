package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class AnimalFallecimientoServiceImpl implements AnimalFallecimientoService {

    private static final String MOTIVO_FALLECIMIENTO = "Fallecimiento del animal";

    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAcogidaRepository documentoAcogidaRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final PropuestaAcogidaRepository propuestaAcogidaRepository;
    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;
    private final SolicitudRepository solicitudRepository;
    private final AnuncioRepository anuncioRepository;

    @Override
    @Transactional
    public void procesarFallecimiento(FichaAnimal ficha, LocalDate fechaFallecimiento) {

        boolean datosValidos = false;

        if (ficha != null && ficha.getAnimal() != null && ficha.getAnimal().getId() != null && fechaFallecimiento != null) {
            datosValidos = true;
        }

        if (datosValidos) {

            Long animalId = ficha.getAnimal().getId();
            LocalDateTime momentoCierre = fechaFallecimiento.atTime(LocalTime.MIDNIGHT);
            String motivoTexto = MOTIVO_FALLECIMIENTO;

            ficha.setDisponibleAdopcion(false);
            ficha.setDisponibleAcogida(false);

            cerrarEstanciasActivas(animalId, momentoCierre, motivoTexto);
            cerrarCustodiasActivas(animalId, momentoCierre, motivoTexto);
            cerrarPropuestasAcogida(animalId, momentoCierre, motivoTexto);
            cerrarCandidaturasAdopcion(animalId, momentoCierre, motivoTexto);
            cerrarAnunciosActivos(animalId, momentoCierre, motivoTexto);
        }
    }

    private void cerrarEstanciasActivas(Long animalId, LocalDateTime momentoCierre, String motivoTexto) {

        List<EstanciaAnimal> estanciasActivas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);

        if (estanciasActivas != null) {

            for (EstanciaAnimal estancia : estanciasActivas) {

                if (estancia != null) {
                    estancia.setFechaFin(momentoCierre);
                    estancia.setMotivoFin(MotivoFinEstanciaCustodiaEnum.FALLECIMIENTO);
                    anadirObservacionEstancia(estancia, motivoTexto);
                    estanciaAnimalRepository.save(estancia);
                    extinguirDocumentosAcogida(estancia.getId(), momentoCierre);
                    cancelarSolicitudAsociada(estancia.getSolicitud(), momentoCierre, motivoTexto);
                }
            }
        }
    }

    private void extinguirDocumentosAcogida(Long estanciaId, LocalDateTime momentoCierre) {

        if (estanciaId != null) {

            List<DocumentoAcogida> documentos = documentoAcogidaRepository.findByEstanciaAnimal_IdAndFechaExtincionIsNull(estanciaId);

            if (documentos != null) {

                for (DocumentoAcogida documento : documentos) {

                    if (documento != null) {
                        documento.setFechaExtincion(momentoCierre.toLocalDate());
                        documentoAcogidaRepository.save(documento);
                    }
                }
            }
        }
    }

    private void cerrarCustodiasActivas(Long animalId, LocalDateTime momentoCierre, String motivoTexto) {

        List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);

        if (custodiasActivas != null) {

            for (CustodiaAnimal custodia : custodiasActivas) {

                if (custodia != null) {
                    custodia.setFechaFin(momentoCierre);
                    custodia.setMotivoFin(MotivoFinEstanciaCustodiaEnum.FALLECIMIENTO);
                    anadirObservacionCustodia(custodia, motivoTexto);
                    custodiaAnimalRepository.save(custodia);
                    extinguirDocumentosAdopcion(custodia.getId(), momentoCierre);
                    cancelarSolicitudAsociada(custodia.getSolicitud(), momentoCierre, motivoTexto);
                }
            }
        }
    }

    private void extinguirDocumentosAdopcion(Long custodiaId, LocalDateTime momentoCierre) {

        if (custodiaId != null) {

            List<DocumentoAdopcion> documentos = documentoAdopcionRepository.findByCustodiaAnimal_IdAndFechaExtincionIsNull(custodiaId);

            if (documentos != null) {

                for (DocumentoAdopcion documento : documentos) {

                    if (documento != null) {
                        documento.setFechaExtincion(momentoCierre.toLocalDate());
                        documento.setMotivoExtincion(MotivoExtincionDocumentoVinculanteEnum.FALLECIMIENTO_ANIMAL);
                        documentoAdopcionRepository.save(documento);
                    }
                }
            }
        }
    }

    private void cerrarPropuestasAcogida(Long animalId, LocalDateTime momentoCierre, String motivoTexto) {

        List<PropuestaAcogida> propuestas = propuestaAcogidaRepository.findByAnimalId(animalId);

        if (propuestas != null) {

            for (PropuestaAcogida propuesta : propuestas) {

                if (propuesta != null && propuesta.getFechaRetirada() == null) {

                    EstadoPropuestaAcogidaEnum estadoActual = propuesta.getEstadoPropuesta();
                    boolean cerrarPropuesta = false;

                    if (estadoActual == EstadoPropuestaAcogidaEnum.PENDIENTE
                            || estadoActual == EstadoPropuestaAcogidaEnum.ACEPTADA) {
                        cerrarPropuesta = true;
                    }

                    if (cerrarPropuesta) {
                        propuesta.setEstadoPropuesta(EstadoPropuestaAcogidaEnum.RETIRADA);
                        propuesta.setFechaRetirada(momentoCierre);
                        propuesta.setMotivoRetirada(motivoTexto);
                        propuestaAcogidaRepository.save(propuesta);
                        cancelarSolicitudAsociada(propuesta.getSolicitud(), momentoCierre, motivoTexto);
                    }
                }
            }
        }
    }

    private void cerrarCandidaturasAdopcion(Long animalId, LocalDateTime momentoCierre, String motivoTexto) {

        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findByAnimalId(animalId);

        if (candidaturas != null) {

            for (CandidaturaAdopcion candidatura : candidaturas) {

                if (candidatura != null && candidatura.getFechaFin() == null) {

                    EstadoCandidaturaAdopcionEnum estadoActual = candidatura.getEstadoCandidatura();
                    boolean cerrarCandidatura = false;

                    if (estadoActual == EstadoCandidaturaAdopcionEnum.PROPUESTO
                            || estadoActual == EstadoCandidaturaAdopcionEnum.FORMALIZADO) {
                        cerrarCandidatura = true;
                    }

                    if (cerrarCandidatura) {
                        candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.CANCELADO);
                        candidatura.setFechaFin(momentoCierre);
                        candidatura.setMotivoFin(motivoTexto);
                        candidaturaAdopcionRepository.save(candidatura);
                        cancelarSolicitudAsociada(candidatura.getSolicitud(), momentoCierre, motivoTexto);
                    }
                }
            }
        }
    }

    private void cerrarAnunciosActivos(Long animalId, LocalDateTime momentoCierre, String motivoTexto) {

        List<Anuncio> anuncios = anuncioRepository.findByAnimalId(animalId);

        if (anuncios != null) {

            for (Anuncio anuncio : anuncios) {

                if (anuncio != null && anuncio.getFechaResolucion() == null) {

                    EstadoAnuncioEnum estadoActual = anuncio.getEstadoAnuncio();
                    boolean cerrarAnuncio = false;

                    if (estadoActual == EstadoAnuncioEnum.PENDIENTE
                            || estadoActual == EstadoAnuncioEnum.PUBLICADO) {
                        cerrarAnuncio = true;
                    }

                    if (cerrarAnuncio) {
                        anuncio.setEstadoAnuncio(EstadoAnuncioEnum.RESUELTO);
                        anuncio.setFechaResolucion(momentoCierre);
                        anuncioRepository.save(anuncio);
                        cancelarSolicitudAsociada(anuncio.getSolicitud(), momentoCierre, motivoTexto);
                    }
                }
            }
        }
    }

    private void cancelarSolicitudAsociada(Solicitud solicitud, LocalDateTime momentoCierre, String motivoTexto) {

        if (solicitud != null && solicitud.getId() != null) {

            Optional<Solicitud> solicitudOptional = solicitudRepository.findById(solicitud.getId());

            if (solicitudOptional.isPresent()) {

                Solicitud solicitudGestionada = solicitudOptional.get();

                if (solicitudGestionada.getFechaCancelacion() == null) {

                    EstadoSolicitudEnum estadoActual = solicitudGestionada.getEstadoSolicitud();
                    boolean cancelarSolicitud = false;

                    if (estadoActual == EstadoSolicitudEnum.PENDIENTE
                            || estadoActual == EstadoSolicitudEnum.ESPERANDO_CUESTIONARIO
                            || estadoActual == EstadoSolicitudEnum.ESPERANDO_REVISION
                            || estadoActual == EstadoSolicitudEnum.EN_TRAMITE) {
                        cancelarSolicitud = true;
                    }

                    if (cancelarSolicitud) {
                        solicitudGestionada.setEstadoSolicitud(EstadoSolicitudEnum.CANCELADA);
                        solicitudGestionada.setFechaCancelacion(momentoCierre);
                        solicitudGestionada.setMotivoCancelacion(motivoTexto);
                        solicitudGestionada.setFechaActualizacion(momentoCierre);
                        solicitudRepository.save(solicitudGestionada);
                    }
                }
            }
        }
    }

    private void anadirObservacionEstancia(EstanciaAnimal estancia, String texto) {

        String actual = estancia.getObservaciones();

        if (actual == null || actual.isBlank()) {
            estancia.setObservaciones(texto);
        } else {
            estancia.setObservaciones(actual + " - " + texto);
        }
    }

    private void anadirObservacionCustodia(CustodiaAnimal custodia, String texto) {

        String actual = custodia.getObservaciones();

        if (actual == null || actual.isBlank()) {
            custodia.setObservaciones(texto);
        } else {
            custodia.setObservaciones(actual + " - " + texto);
        }
    }
}