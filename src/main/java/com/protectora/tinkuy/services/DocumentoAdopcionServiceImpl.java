package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.DocumentoVinculanteAdopcionMapper;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class DocumentoAdopcionServiceImpl implements DocumentoAdopcionService {

    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final PersonaRepository personaRepository;
    private final SolicitudAnimalService solicitudAnimalService;
    private final AnimalFallecimientoService animalFallecimientoService;
    private final DocumentoVinculanteAdopcionMapper documentoVinculanteAdopcionMapper;

    @Override
    public Optional<LocalDate> obtenerFechaLimiteEsterilizacionPorAnimalId(Long animalId) {
        Optional<LocalDate> fechaLimite = Optional.empty();
        if (animalId != null) {
            fechaLimite = documentoAdopcionRepository.obtenerFechaLimiteEsterilizacionPorAnimalId(animalId);
        }
        return fechaLimite;
    }

    @Override
    public List<DocumentoAdopcion> obtenerDocumentosPorAnimalId(Long animalId) {
        List<DocumentoAdopcion> documentos = new ArrayList<>();
        if (animalId != null) {
            documentos = documentoAdopcionRepository.obtenerDocumentosPorAnimalId(animalId);
        }
        return documentos;
    }

    @Override
    public Optional<DocumentoAdopcion> obtenerPorIdYAnimalId(Long id, Long animalId) {
        Optional<DocumentoAdopcion> documento = Optional.empty();
        if (id != null && animalId != null) {
            documento = documentoAdopcionRepository.findByIdAndCustodiaAnimal_Animal_Id(id, animalId);
        }
        return documento;
    }

    @Override
    public Optional<DocumentoAdopcion> obtenerPorIdYPersonaId(Long id, Long personaId) {
        Optional<DocumentoAdopcion> documento = Optional.empty();
        if (id != null && personaId != null) {
            documento = documentoAdopcionRepository.obtenerPorIdYPersonaId(id, personaId);
        }
        return documento;
    }

    @Override
    @Transactional
    public void confirmarEntregaAnimal(Long animalId) {
        confirmarEntregaAnimal(animalId, null, null);
    }

    @Override
    @Transactional
    public void confirmarEntregaAnimal(Long animalId, LocalDate fechaEntrega, LocalTime horaEntrega) {
        if (animalId == null) {
            throw new IllegalArgumentException("El identificador del animal es obligatorio");
        }
        FichaAnimal ficha = fichaAnimalRepository.findByIdConRelaciones(animalId)
                .orElseThrow(() -> new ValidacionException("animal", "No se ha encontrado la ficha del animal"));
        List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        if (custodiasActivas == null || custodiasActivas.isEmpty()) {
            throw new ValidacionException("custodia", "No existe una custodia activa para confirmar la entrega");
        }
        CustodiaAnimal custodiaActiva = custodiasActivas.get(0);
        List<DocumentoAdopcion> documentosVinculantesVigentes = documentoAdopcionRepository
                .findVigentesByCustodiaAnimalId(custodiaActiva.getId());
        if (documentosVinculantesVigentes == null || documentosVinculantesVigentes.isEmpty()) {
            throw new ValidacionException("documentoVinculante", "No existe un contrato de adopción vigente para confirmar la entrega");
        }

        LocalDate fechaEfectiva = LocalDate.now();
        if (fechaEntrega != null) {
            fechaEfectiva = fechaEntrega;
        }
        LocalTime horaEfectiva = LocalTime.now();
        if (horaEntrega != null) {
            horaEfectiva = horaEntrega;
        }
        LocalDateTime momentoEntrega = LocalDateTime.of(fechaEfectiva, horaEfectiva);

        List<EstanciaAnimal> estanciasAbiertas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        boolean yaTieneEstanciaAdopcionAbierta = false;
        if (estanciasAbiertas != null) {
            for (EstanciaAnimal estancia : estanciasAbiertas) {
                if (estancia != null) {
                    if (estancia.getTipoEstancia() == TipoEstanciaEnum.ADOPCION) {
                        yaTieneEstanciaAdopcionAbierta = true;
                    } else {
                        estancia.setFechaFin(momentoEntrega);
                        estancia.setMotivoFin(MotivoFinEstanciaCustodiaEnum.ADOPCION);
                        estanciaAnimalRepository.save(estancia);
                    }
                }
            }
        }
        if (!yaTieneEstanciaAdopcionAbierta) {
            EstanciaAnimal nuevaEstanciaAdopcion = new EstanciaAnimal();
            nuevaEstanciaAdopcion.setTipoEstancia(TipoEstanciaEnum.ADOPCION);
            nuevaEstanciaAdopcion.setFechaInicio(momentoEntrega);
            nuevaEstanciaAdopcion.setFechaFin(null);
            nuevaEstanciaAdopcion.setAnimal(ficha.getAnimal());
            nuevaEstanciaAdopcion.setPersona(custodiaActiva.getPersona());
            nuevaEstanciaAdopcion.setSolicitud(custodiaActiva.getSolicitud());
            estanciaAnimalRepository.save(nuevaEstanciaAdopcion);
        }
        if (ficha.getFechaFallecimiento() == null) {
            ficha.setDisponibleAdopcion(false);
            ficha.setDisponibleAcogida(false);
            fichaAnimalRepository.save(ficha);
        }
    }

    @Override
    @Transactional
    public void aplicarAccionDocumentoVinculante(Long animalId,
                                                 String accionDocumentoVinculante,
                                                 String motivo,
                                                 LocalDate fechaAccion) {
        aplicarAccionDocumentoVinculante(animalId, accionDocumentoVinculante, null, null, null, motivo, fechaAccion, TipoEstanciaEnum.PROTECTORA.name(), null, null, null);
    }

    @Override
    @Transactional
    public void aplicarAccionDocumentoVinculante(Long animalId,
                                                 String accionDocumentoVinculante,
                                                 String motivo,
                                                 LocalDate fechaAccion,
                                                 String ubicacionActual) {
        aplicarAccionDocumentoVinculante(animalId, accionDocumentoVinculante, null, null, null, motivo, fechaAccion, ubicacionActual, null, null, null);
    }

    @Override
    @Transactional
    public void aplicarAccionDocumentoVinculante(Long animalId,
                                                 String accionDocumentoVinculante,
                                                 String motivo,
                                                 LocalDate fechaAccion,
                                                 String ubicacionActual,
                                                 Long personaId) {
        aplicarAccionDocumentoVinculante(animalId, accionDocumentoVinculante, null, null, null, motivo, fechaAccion, ubicacionActual, personaId, null, null);
    }

    @Override
    @Transactional
    public void aplicarAccionDocumentoVinculante(Long animalId,
                                                 String accionDocumentoVinculante,
                                                 MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion,
                                                 MotivoResolucionDocumentoVinculanteEnum motivoResolucion,
                                                 MotivoExtincionDocumentoVinculanteEnum motivoExtincion,
                                                 String detalleObservaciones,
                                                 LocalDate fechaAccion,
                                                 String ubicacionActual,
                                                 Long personaId) {
        aplicarAccionDocumentoVinculante(animalId, accionDocumentoVinculante, motivoAnulacion, motivoResolucion, motivoExtincion, detalleObservaciones, fechaAccion, ubicacionActual, personaId, null, null);
    }

    @Override
    @Transactional
    public void aplicarAccionDocumentoVinculante(Long animalId,
                                                 String accionDocumentoVinculante,
                                                 MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion,
                                                 MotivoResolucionDocumentoVinculanteEnum motivoResolucion,
                                                 MotivoExtincionDocumentoVinculanteEnum motivoExtincion,
                                                 String detalleObservaciones,
                                                 LocalDate fechaAccion,
                                                 String ubicacionActual,
                                                 Long personaId,
                                                 LocalDate fechaFallecimiento,
                                                 Boolean fechaFallecimientoEstimada) {
        if (animalId == null) {
            throw new IllegalArgumentException("El identificador del animal es obligatorio");
        }
        AccionDocumentoVinculanteEnum accion = documentoVinculanteAdopcionMapper.parsearAccion(accionDocumentoVinculante);
        if (accion == null) {
            throw new ValidacionException("accionDocumentoVinculante", "La acción seleccionada sobre el contrato no es válida");
        }
        TipoEstanciaEnum nuevaUbicacion = parsearUbicacionCierre(ubicacionActual);
        if (nuevaUbicacion != TipoEstanciaEnum.PROTECTORA && nuevaUbicacion != TipoEstanciaEnum.OTRO) {
            throw new ValidacionException("ubicacionActual", "Debes seleccionar una ubicación actual válida (Protectora u Otro)");
        }
        String detalleLimpio = "";
        if (detalleObservaciones != null) {
            detalleLimpio = detalleObservaciones.trim();
        }
        if (accion == AccionDocumentoVinculanteEnum.ANULAR && motivoAnulacion == null && detalleLimpio.isEmpty()) {
            throw new ValidacionException("motivoAnulacion", "Debes indicar un motivo de anulación para el contrato");
        }
        if (accion == AccionDocumentoVinculanteEnum.RESOLVER && motivoResolucion == null && detalleLimpio.isEmpty()) {
            throw new ValidacionException("motivoResolucion", "Debes indicar un motivo de resolución para el contrato");
        }
        if (fechaAccion == null) {
            throw new ValidacionException("fechaAccion", "Debes indicar la fecha de la acción escogida sobre el contrato");
        }
        LocalDate hoy = LocalDate.now();
        if (fechaAccion.isAfter(hoy)) {
            throw new ValidacionException("fechaAccion", "La fecha de la acción no puede ser posterior a hoy");
        }

        List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        if (custodiasActivas == null || custodiasActivas.isEmpty()) {
            throw new ValidacionException("custodia", "El animal no tiene una custodia activa asociada a un contrato");
        }
        CustodiaAnimal custodiaActiva = custodiasActivas.get(0);
        List<DocumentoAdopcion> documentosVigentes = documentoAdopcionRepository
                .findVigentesByCustodiaAnimalId(custodiaActiva.getId());
        if (documentosVigentes == null || documentosVigentes.isEmpty()) {
            throw new ValidacionException("contrato", "No existe un contrato de adopción vigente para este animal");
        }

        for (DocumentoAdopcion doc : documentosVigentes) {
            if (doc != null && doc.getFechaFirma() != null && fechaAccion.isBefore(doc.getFechaFirma())) {
                throw new ValidacionException("fechaAccion", "La fecha de la acción debe ser posterior o igual a la fecha de firma del contrato");
            }
        }

        LocalDateTime fechaCierreEfectiva = fechaAccion.atStartOfDay();
        String resumenMotivo = construirResumenMotivo(accion, motivoAnulacion, motivoResolucion, motivoExtincion, detalleLimpio);
        for (DocumentoAdopcion doc : documentosVigentes) {
            if (accion == AccionDocumentoVinculanteEnum.ANULAR) {
                doc.setFechaAnulacion(fechaAccion);
                doc.setMotivoAnulacion(motivoAnulacion);
                doc.setFechaExtincion(null);
            } else if (accion == AccionDocumentoVinculanteEnum.RESOLVER) {
                doc.setFechaResolucion(fechaAccion);
                doc.setMotivoResolucion(motivoResolucion);
                doc.setFechaExtincion(null);
            } else if (accion == AccionDocumentoVinculanteEnum.EXTINGUIR) {
                doc.setFechaExtincion(fechaAccion);
                doc.setMotivoExtincion(motivoExtincion);
            }
            if (!resumenMotivo.isEmpty()) {
                doc.setObservaciones(concatenarObservacion(doc.getObservaciones(), resumenMotivo));
            }
            documentoAdopcionRepository.save(doc);
        }
        boolean esFallecimientoAnimal = false;
        if (accion == AccionDocumentoVinculanteEnum.EXTINGUIR && motivoExtincion == MotivoExtincionDocumentoVinculanteEnum.FALLECIMIENTO_ANIMAL) {
            esFallecimientoAnimal = true;
        }
        MotivoFinEstanciaCustodiaEnum motivoCierre = resolverMotivoCierreDocumentoVinculante(accion, esFallecimientoAnimal);
        LocalDateTime fechaFinCustodia = fechaCierreEfectiva;
        if (custodiaActiva.getFechaInicio() != null && fechaFinCustodia.isBefore(custodiaActiva.getFechaInicio())) {
            fechaFinCustodia = custodiaActiva.getFechaInicio();
        }
        custodiaActiva.setFechaFin(fechaFinCustodia);
        custodiaActiva.setMotivoFin(motivoCierre);
        if (!resumenMotivo.isEmpty()) {
            custodiaActiva.setObservaciones(concatenarObservacion(custodiaActiva.getObservaciones(), resumenMotivo));
        }
        custodiaAnimalRepository.save(custodiaActiva);
        boolean yaEstaEnUbicacionDestino = false;
        List<EstanciaAnimal> estanciasAbiertas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        if (estanciasAbiertas != null) {
            for (EstanciaAnimal estancia : estanciasAbiertas) {
                if (estancia != null && estancia.getFechaFin() == null) {
                    if (estancia.getTipoEstancia() == nuevaUbicacion) {
                        yaEstaEnUbicacionDestino = true;
                    } else {
                        LocalDateTime fechaFinEstancia = fechaCierreEfectiva;
                        if (estancia.getFechaInicio() != null && fechaFinEstancia.isBefore(estancia.getFechaInicio())) {
                            fechaFinEstancia = estancia.getFechaInicio();
                        }
                        estancia.setFechaFin(fechaFinEstancia);
                        estancia.setMotivoFin(motivoCierre);
                        if (!resumenMotivo.isEmpty()) {
                            estancia.setObservaciones(concatenarObservacion(estancia.getObservaciones(), resumenMotivo));
                        }
                        estanciaAnimalRepository.save(estancia);
                    }
                }
            }
        }
        Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findByIdConRelaciones(animalId);
        if (fichaOpt.isPresent()) {
            FichaAnimal ficha = fichaOpt.get();
            if (esFallecimientoAnimal) {
                LocalDate fechaFallecimientoEfectiva = fechaAccion;
                if (fechaFallecimiento != null) {
                    fechaFallecimientoEfectiva = fechaFallecimiento;
                }
                if (ficha.getFechaFallecimiento() == null) {
                    ficha.setFechaFallecimiento(fechaFallecimientoEfectiva);
                }
                boolean estimada = false;
                if (Boolean.TRUE.equals(fechaFallecimientoEstimada)) {
                    estimada = true;
                }
                ficha.setEsFechaFallecimientoEstimada(estimada);
                animalFallecimientoService.procesarFallecimiento(ficha, fechaFallecimientoEfectiva);
                fichaAnimalRepository.save(ficha);
            } else if (ficha.getFechaFallecimiento() == null) {
                if (ficha.getAnimal() != null) {
                    boolean mismaCustodiaProtectora = false;
                    if (custodiaActiva.getPersona() == null) {
                        mismaCustodiaProtectora = true;
                    }
                    List<CustodiaAnimal> custodiasRestantesActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
                    boolean yaTieneCustodiaProtectoraActiva = false;
                    if (custodiasRestantesActivas != null) {
                        for (CustodiaAnimal c : custodiasRestantesActivas) {
                            if (c != null && c.getFechaFin() == null && c.getPersona() == null) {
                                yaTieneCustodiaProtectoraActiva = true;
                            }
                        }
                    }
                    if (!mismaCustodiaProtectora && !yaTieneCustodiaProtectoraActiva) {
                        LocalDateTime inicioNuevaCustodia = fechaCierreEfectiva;
                        if (custodiaActiva.getFechaInicio() != null && inicioNuevaCustodia.isBefore(custodiaActiva.getFechaInicio())) {
                            inicioNuevaCustodia = custodiaActiva.getFechaInicio();
                        }
                        CustodiaAnimal nuevaCustodia = new CustodiaAnimal();
                        nuevaCustodia.setFechaInicio(inicioNuevaCustodia);
                        nuevaCustodia.setFechaFin(null);
                        nuevaCustodia.setAnimal(ficha.getAnimal());
                        nuevaCustodia.setPersona(null);
                        custodiaAnimalRepository.save(nuevaCustodia);
                    }
                    if (!yaEstaEnUbicacionDestino) {
                        List<EstanciaAnimal> estanciasRestantesAbiertas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
                        boolean tieneEstanciaAbierta = false;
                        if (estanciasRestantesAbiertas != null) {
                            for (EstanciaAnimal estancia : estanciasRestantesAbiertas) {
                                if (estancia != null && estancia.getFechaFin() == null) {
                                    tieneEstanciaAbierta = true;
                                }
                            }
                        }
                        if (!tieneEstanciaAbierta) {
                            Persona personaAsignada = null;
                            if (personaId != null && nuevaUbicacion != TipoEstanciaEnum.PROTECTORA) {
                                personaAsignada = personaRepository.findById(personaId)
                                        .orElseThrow(() -> new ValidacionException("personaId", "La persona seleccionada no existe"));
                            }
                            EstanciaAnimal nuevaEstancia = new EstanciaAnimal();
                            nuevaEstancia.setTipoEstancia(nuevaUbicacion);
                            nuevaEstancia.setFechaInicio(fechaCierreEfectiva);
                            nuevaEstancia.setFechaFin(null);
                            nuevaEstancia.setAnimal(ficha.getAnimal());
                            nuevaEstancia.setPersona(personaAsignada);
                            estanciaAnimalRepository.save(nuevaEstancia);
                        }
                    }
                }
                ficha.setDisponibleAdopcion(false);
                ficha.setDisponibleAcogida(false);
                fichaAnimalRepository.save(ficha);
            }
        }
    }

    private String construirResumenMotivo(AccionDocumentoVinculanteEnum accion,
                                          MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion,
                                          MotivoResolucionDocumentoVinculanteEnum motivoResolucion,
                                          MotivoExtincionDocumentoVinculanteEnum motivoExtincion,
                                          String detalleLimpio) {
        String etiqueta = "";
        if (accion == AccionDocumentoVinculanteEnum.ANULAR) {
            if (motivoAnulacion != null) {
                etiqueta = motivoAnulacion.getEtiqueta();
            }
        } else if (accion == AccionDocumentoVinculanteEnum.RESOLVER) {
            if (motivoResolucion != null) {
                etiqueta = motivoResolucion.getEtiqueta();
            }
        } else if (accion == AccionDocumentoVinculanteEnum.EXTINGUIR) {
            if (motivoExtincion != null) {
                etiqueta = motivoExtincion.getEtiqueta();
            }
        }
        String motivoTexto = detalleLimpio;
        if (!etiqueta.isEmpty() && !detalleLimpio.isEmpty()) {
            motivoTexto = etiqueta + " (" + detalleLimpio + ")";
        } else if (!etiqueta.isEmpty()) {
            motivoTexto = etiqueta;
        }
        return motivoTexto;
    }

    private String concatenarObservacion(String actual, String nueva) {
        String resultado = actual;
        if (nueva != null && !nueva.isBlank()) {
            String limpia = nueva.trim();
            if (actual == null || actual.isBlank()) {
                resultado = limpia;
            } else if (!actual.contains(limpia)) {
                resultado = actual.trim() + " | " + limpia;
            }
        }
        return resultado;
    }

    private MotivoFinEstanciaCustodiaEnum resolverMotivoCierreDocumentoVinculante(AccionDocumentoVinculanteEnum accion,
                                                                                  boolean esFallecimientoAnimal) {
        MotivoFinEstanciaCustodiaEnum motivo = MotivoFinEstanciaCustodiaEnum.EXTINCION_CONTRATO;
        if (esFallecimientoAnimal) {
            motivo = MotivoFinEstanciaCustodiaEnum.FALLECIMIENTO;
        } else if (accion == AccionDocumentoVinculanteEnum.ANULAR) {
            motivo = MotivoFinEstanciaCustodiaEnum.ANULACION_CONTRATO;
        } else if (accion == AccionDocumentoVinculanteEnum.RESOLVER) {
            motivo = MotivoFinEstanciaCustodiaEnum.RESOLUCION_CONTRATO;
        }
        return motivo;
    }

    private TipoEstanciaEnum parsearUbicacionCierre(String ubicacionActual) {
        TipoEstanciaEnum resultado = null;
        if (ubicacionActual != null && !ubicacionActual.isBlank()) {
            try {
                resultado = TipoEstanciaEnum.valueOf(ubicacionActual.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                resultado = null;
            }
        }
        return resultado;
    }
}