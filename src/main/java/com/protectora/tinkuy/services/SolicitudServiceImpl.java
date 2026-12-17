package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.DetalleSolicitudAdminDto;
import com.protectora.tinkuy.dto.EstadisticasSolicitudesAdminDto;
import com.protectora.tinkuy.dto.FiltrosSolicitudesAdminDto;
import com.protectora.tinkuy.dto.ListadoSolicitudesAdminDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoCandidaturaAdopcionEnum;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.SolicitudAdminMapper;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class SolicitudServiceImpl implements SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;
    private final PropuestaAcogidaRepository propuestaAcogidaRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAdopcionRepository documentoVinculanteAdopcionRepository;
    private final SolicitudAdminMapper solicitudAdminMapper;

    @Override
    public Solicitud obtenerPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la solicitud es obligatorio");
        }
        Optional<Solicitud> optional = solicitudRepository.findById(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Solicitud no encontrada");
        }
        Solicitud solicitud = optional.get();
        return solicitud;
    }

    @Override
    public DetalleSolicitudAdminDto obtenerDetalleParaAdmin(Long id) {
        Solicitud solicitud = obtenerPorId(id);
        Animal animalAsociado = null;
        String vinculoEtiqueta = null;
        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        boolean tieneCandidaturas = false;
        if (candidaturas != null) {
            if (!candidaturas.isEmpty()) {
                tieneCandidaturas = true;
            }
        }
        if (tieneCandidaturas) {
            CandidaturaAdopcion candidatura = candidaturas.get(0);
            animalAsociado = candidatura.getAnimal();
            vinculoEtiqueta = "Candidatura de adopción";
        } else {
            List<PropuestaAcogida> propuestas = propuestaAcogidaRepository.findBySolicitudId(solicitud.getId());
            boolean tienePropuestas = false;
            if (propuestas != null) {
                if (!propuestas.isEmpty()) {
                    tienePropuestas = true;
                }
            }
            if (tienePropuestas) {
                PropuestaAcogida propuesta = propuestas.get(0);
                animalAsociado = propuesta.getAnimal();
                vinculoEtiqueta = "Propuesta de acogida";
            }
        }
        DetalleSolicitudAdminDto dto = solicitudAdminMapper.toDetalleAdminDto(solicitud, animalAsociado, vinculoEtiqueta);
        return dto;
    }

    @Override
    public List<ListadoSolicitudesAdminDto> obtenerTodasParaAdmin() {
        List<Solicitud> solicitudes = solicitudRepository.findAllConPersonaOrdenadas();
        List<ListadoSolicitudesAdminDto> resultado = new ArrayList<>();
        if (solicitudes != null) {
            for (Solicitud solicitud : solicitudes) {
                if (solicitud != null) {
                    Animal animal = resolverAnimalDeSolicitud(solicitud, null);
                    String nombreAnimal = formatearNombreAnimal(animal);
                    ListadoSolicitudesAdminDto dto = solicitudAdminMapper.toListadoAdminDtoSinMapa(solicitud, nombreAnimal);
                    dto.setDocumentoVinculanteFormalizado(tieneDocumentoVinculanteAdopcionFormalizado(solicitud.getId()));
                    dto.setAnimalFallecido(esAnimalFallecido(animal));
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    @Override
    public List<ListadoSolicitudesAdminDto> filtrarParaAdmin(FiltrosSolicitudesAdminDto filtros) {
        List<ListadoSolicitudesAdminDto> todas = obtenerTodasParaAdmin();
        List<ListadoSolicitudesAdminDto> filtradas = new ArrayList<>();
        if (filtros == null) {
            filtradas.addAll(todas);
        } else {
            LocalDateTime inicioDesde = null;
            if (filtros.getFechaDesde() != null) {
                inicioDesde = filtros.getFechaDesde().atStartOfDay();
            }
            LocalDateTime finHasta = null;
            if (filtros.getFechaHasta() != null) {
                finHasta = filtros.getFechaHasta().atTime(LocalTime.MAX);
            }
            for (ListadoSolicitudesAdminDto item : todas) {
                boolean cumple = true;
                if (filtros.getTipo() != null) {
                    if (item.getTipo() != filtros.getTipo()) {
                        cumple = false;
                    }
                }
                if (cumple) {
                    if (filtros.getEstado() != null) {
                        if (item.getEstado() != filtros.getEstado()) {
                            cumple = false;
                        }
                    }
                }
                if (cumple) {
                    if (inicioDesde != null) {
                        if (item.getFechaSolicitud() == null) {
                            cumple = false;
                        } else {
                            if (item.getFechaSolicitud().isBefore(inicioDesde)) {
                                cumple = false;
                            }
                        }
                    }
                }
                if (cumple) {
                    if (finHasta != null) {
                        if (item.getFechaSolicitud() == null) {
                            cumple = false;
                        } else {
                            if (item.getFechaSolicitud().isAfter(finHasta)) {
                                cumple = false;
                            }
                        }
                    }
                }
                if (cumple) {
                    filtradas.add(item);
                }
            }
        }
        return filtradas;
    }

    @Override
    public EstadisticasSolicitudesAdminDto obtenerEstadisticasAdmin() {
        long total = solicitudRepository.count();
        long aceptadas = solicitudRepository.countByEstadoSolicitud(EstadoSolicitudEnum.APROBADA);
        long rechazadas = solicitudRepository.countByEstadoSolicitud(EstadoSolicitudEnum.RECHAZADA);
        long canceladas = solicitudRepository.countByEstadoSolicitud(EstadoSolicitudEnum.CANCELADA);
        EstadisticasSolicitudesAdminDto estadisticas = new EstadisticasSolicitudesAdminDto(total, aceptadas, rechazadas, canceladas);
        return estadisticas;
    }

    @Transactional
    @Override
    public void aceptarSolicitud(Long solicitudId) {
        Solicitud solicitud = obtenerPorId(solicitudId);
        validarEstadoPendiente(solicitud);
        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        validarCandidaturaPresente(candidaturas);
        CandidaturaAdopcion candidatura = candidaturas.get(0);
        Animal animal = candidatura.getAnimal();
        Persona persona = solicitud.getPersona();
        validarAnimalYPersona(animal, persona);
        LocalDateTime ahora = LocalDateTime.now();
        candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.FORMALIZADO);
        candidatura.setFechaFin(null);
        candidatura.setMotivoFin(null);
        candidaturaAdopcionRepository.save(candidatura);
        descartarCompetidorasYRechazarPendientes(animal.getId(), candidatura.getId(), ahora);
        bloquearDisponibilidadAdopcion(animal);
        solicitud.setEstadoSolicitud(EstadoSolicitudEnum.APROBADA);
        solicitud.setFechaResolucion(ahora);
        solicitudRepository.save(solicitud);
    }

    @Transactional
    @Override
    public void rechazarSolicitud(Long solicitudId, String motivo) {
        Solicitud solicitud = obtenerPorId(solicitudId);
        validarEstadoPendiente(solicitud);
        LocalDateTime ahora = LocalDateTime.now();
        String motivoLimpio = normalizarTexto(motivo);
        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        if (candidaturas != null) {
            for (CandidaturaAdopcion candidatura : candidaturas) {
                if (candidatura != null) {
                    candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.DESCARTADO);
                    candidatura.setFechaFin(ahora);
                    candidatura.setMotivoFin(motivoLimpio);
                    candidaturaAdopcionRepository.save(candidatura);
                }
            }
        }
        solicitud.setEstadoSolicitud(EstadoSolicitudEnum.RECHAZADA);
        solicitud.setFechaResolucion(ahora);
        solicitud.setMotivoRechazo(motivoLimpio);
        solicitudRepository.save(solicitud);
    }

    @Transactional
    @Override
    public void cancelarSolicitud(Long solicitudId, String motivo) {
        Solicitud solicitud = obtenerPorId(solicitudId);
        validarEstadoCancelable(solicitud);
        List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
        validarSinDocumentoVinculanteAdopcion(solicitud, candidaturas);
        LocalDateTime ahora = LocalDateTime.now();
        String motivoLimpio = normalizarTexto(motivo);
        if (candidaturas != null) {
            for (CandidaturaAdopcion candidatura : candidaturas) {
                if (candidatura != null) {
                    candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.CANCELADO);
                    candidatura.setFechaFin(ahora);
                    candidatura.setMotivoFin(motivoLimpio);
                    candidaturaAdopcionRepository.save(candidatura);
                }
            }
        }
        solicitud.setEstadoSolicitud(EstadoSolicitudEnum.CANCELADA);
        solicitud.setFechaCancelacion(ahora);
        solicitud.setFechaResolucion(ahora);
        solicitud.setMotivoCancelacion(motivoLimpio);
        solicitudRepository.save(solicitud);
        marcarFichaNoDisponibleTrasCancelar(solicitud, candidaturas);
    }

    @Transactional
    @Override
    public void actualizarComentarioInterno(Long solicitudId, String comentarioInterno) {
        Solicitud solicitud = obtenerPorId(solicitudId);
        String textoLimpio = normalizarTexto(comentarioInterno);
        LocalDateTime ahora = LocalDateTime.now();
        solicitud.setComentariosInternos(textoLimpio);
        solicitud.setFechaActualizacion(ahora);
        solicitudRepository.save(solicitud);
    }

    private void marcarFichaNoDisponibleTrasCancelar(Solicitud solicitud, List<CandidaturaAdopcion> candidaturas) {
        Animal animal = resolverAnimalDeSolicitud(solicitud, candidaturas);
        if (animal != null && animal.getId() != null) {
            Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findById(animal.getId());
            if (fichaOpt.isPresent()) {
                FichaAnimal ficha = fichaOpt.get();
                if (ficha.getFechaFallecimiento() == null) {
                    ficha.setDisponibleAdopcion(false);
                    ficha.setDisponibleAcogida(false);
                    fichaAnimalRepository.save(ficha);
                }
            }
        }
    }

    private Animal resolverAnimalDeSolicitud(Solicitud solicitud, List<CandidaturaAdopcion> candidaturas) {
        Animal animalEncontrado = null;
        if (candidaturas != null) {
            for (CandidaturaAdopcion candidatura : candidaturas) {
                if (animalEncontrado == null && candidatura != null && candidatura.getAnimal() != null) {
                    animalEncontrado = candidatura.getAnimal();
                }
            }
        }
        if (animalEncontrado == null && solicitud != null && solicitud.getId() != null) {
            List<CandidaturaAdopcion> candidaturasSolicitud = candidaturaAdopcionRepository.findBySolicitudId(solicitud.getId());
            if (candidaturasSolicitud != null) {
                for (CandidaturaAdopcion candidatura : candidaturasSolicitud) {
                    if (animalEncontrado == null && candidatura != null && candidatura.getAnimal() != null) {
                        animalEncontrado = candidatura.getAnimal();
                    }
                }
            }
        }
        if (animalEncontrado == null && solicitud != null && solicitud.getId() != null) {
            List<PropuestaAcogida> propuestas = propuestaAcogidaRepository.findBySolicitudId(solicitud.getId());
            if (propuestas != null) {
                for (PropuestaAcogida propuesta : propuestas) {
                    if (animalEncontrado == null && propuesta != null && propuesta.getAnimal() != null) {
                        animalEncontrado = propuesta.getAnimal();
                    }
                }
            }
        }
        return animalEncontrado;
    }

    private String formatearNombreAnimal(Animal animal) {
        String nombreLimpio = "-";
        if (animal != null && animal.getNombre() != null && !animal.getNombre().isBlank()) {
            nombreLimpio = animal.getNombre().trim();
        }
        return nombreLimpio;
    }

    private boolean esAnimalFallecido(Animal animal) {
        boolean fallecido = false;
        if (animal != null && animal.getId() != null) {
            Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findById(animal.getId());
            if (fichaOpt.isPresent()) {
                FichaAnimal ficha = fichaOpt.get();
                if (ficha.getFechaFallecimiento() != null) {
                    fallecido = true;
                }
            }
        }
        return fallecido;
    }

    private boolean tieneDocumentoVinculanteAdopcionFormalizado(Long solicitudId) {
        boolean formalizada = false;
        if (solicitudId != null) {
            Optional<CustodiaAnimal> custodiaOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitudId);
            if (custodiaOpt.isPresent() && custodiaOpt.get().getId() != null) {
                Long custodiaId = custodiaOpt.get().getId();
                List<DocumentoAdopcion> documentos = documentoVinculanteAdopcionRepository.findAll();
                if (documentos != null) {
                    for (DocumentoAdopcion doc : documentos) {
                        if (doc != null
                                && doc.getCustodiaAnimal() != null
                                && custodiaId.equals(doc.getCustodiaAnimal().getId())) {
                            formalizada = true;
                        }
                    }
                }
            }
        }
        return formalizada;
    }

    private void validarEstadoPendiente(Solicitud solicitud) {
        EstadoSolicitudEnum estadoActual = solicitud.getEstadoSolicitud();
        if (estadoActual == null) {
            throw new ValidacionException("estadoSolicitud", "La solicitud no tiene un estado válido");
        }
        if (estadoActual != EstadoSolicitudEnum.PENDIENTE) {
            throw new ValidacionException("estadoSolicitud", "Solo se pueden gestionar solicitudes en estado pendiente");
        }
    }

    private void validarEstadoCancelable(Solicitud solicitud) {
        EstadoSolicitudEnum estadoActual = solicitud.getEstadoSolicitud();
        if (estadoActual == null || estadoActual != EstadoSolicitudEnum.APROBADA) {
            throw new ValidacionException("estadoSolicitud", "Solo se pueden cancelar solicitudes aprobadas");
        }
    }

    private void validarSinDocumentoVinculanteAdopcion(Solicitud solicitud, List<CandidaturaAdopcion> candidaturas) {
        if (solicitud != null && solicitud.getId() != null && tieneDocumentoVinculanteAdopcionVigenteParaSolicitud(solicitud.getId())) {
            throw new ValidacionException("solicitud", "No se puede cancelar una solicitud que ya tiene un contrato de adopción formalizado");
        }

        if (candidaturas != null) {
            for (CandidaturaAdopcion candidatura : candidaturas) {
                if (candidatura != null && candidatura.getAnimal() != null && candidatura.getAnimal().getId() != null) {
                    List<DocumentoAdopcion> documentos = documentoVinculanteAdopcionRepository
                            .obtenerDocumentosPorAnimalId(candidatura.getAnimal().getId());
                    if (documentos != null) {
                        for (DocumentoAdopcion documento : documentos) {
                            if (documento != null && esDocumentoVinculanteActivo(documento, solicitud)) {
                                throw new ValidacionException("solicitud", "No se puede cancelar una solicitud que ya tiene un contrato de adopción formalizado");
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean tieneDocumentoVinculanteAdopcionVigenteParaSolicitud(Long solicitudId) {
        boolean tieneVigente = false;
        if (solicitudId != null) {
            Optional<CustodiaAnimal> custodiaOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitudId);
            if (custodiaOpt.isPresent() && custodiaOpt.get().getId() != null) {
                Long custodiaId = custodiaOpt.get().getId();
                List<DocumentoAdopcion> vigentes = documentoVinculanteAdopcionRepository.findVigentesByCustodiaAnimalId(custodiaId);
                if (vigentes != null) {
                    for (DocumentoAdopcion doc : vigentes) {
                        if (esDocumentoVinculanteVigente(doc)) {
                            tieneVigente = true;
                        }
                    }
                }
            }
        }
        return tieneVigente;
    }

    private boolean esDocumentoVinculanteVigente(DocumentoAdopcion documento) {
        boolean vigente = false;
        if (documento != null
                && documento.getFechaAnulacion() == null
                && documento.getFechaResolucion() == null
                && documento.getFechaExtincion() == null) {
            vigente = true;
        }
        return vigente;
    }

    private boolean esDocumentoVinculanteActivo(DocumentoAdopcion documento, Solicitud solicitud) {
        boolean activo = false;
        if (esDocumentoVinculanteVigente(documento) && documento.getCustodiaAnimal() != null) {
            if (solicitud != null && solicitud.getId() != null
                    && documento.getCustodiaAnimal().getSolicitud() != null
                    && solicitud.getId().equals(documento.getCustodiaAnimal().getSolicitud().getId())) {
                activo = true;
            } else {
                Persona personaSolicitud = null;
                if (solicitud != null) {
                    personaSolicitud = solicitud.getPersona();
                }
                if (personaSolicitud != null && personaSolicitud.getId() != null
                        && documento.getCustodiaAnimal().getPersona() != null
                        && personaSolicitud.getId().equals(documento.getCustodiaAnimal().getPersona().getId())) {
                    activo = true;
                }
            }
        }
        return activo;
    }

    private void validarCandidaturaPresente(List<CandidaturaAdopcion> candidaturas) {
        if (candidaturas == null) {
            throw new ValidacionException("solicitud", "No existe una candidatura de adopción asociada a la solicitud");
        }
        if (candidaturas.isEmpty()) {
            throw new ValidacionException("solicitud", "No existe una candidatura de adopción asociada a la solicitud");
        }
    }

    private void validarAnimalYPersona(Animal animal, Persona persona) {
        if (animal == null) {
            throw new ValidacionException("solicitud", "La solicitud no tiene un animal asociado");
        }
        if (persona == null) {
            throw new ValidacionException("solicitud", "La solicitud no tiene una persona solicitante asociada");
        }
    }

    private void descartarCompetidorasYRechazarPendientes(Long animalId, Long candidaturaAdjudicadaId, LocalDateTime ahora) {
        List<CandidaturaAdopcion> candidaturasDelAnimal = candidaturaAdopcionRepository.findByAnimalId(animalId);
        Set<Long> solicitudesRechazadasIds = new HashSet<>();
        if (candidaturasDelAnimal != null) {
            for (CandidaturaAdopcion otraCandidatura : candidaturasDelAnimal) {
                if (otraCandidatura != null) {
                    boolean esOtra = false;
                    if (otraCandidatura.getId() != null) {
                        if (!otraCandidatura.getId().equals(candidaturaAdjudicadaId)) {
                            esOtra = true;
                        }
                    }
                    boolean estaPropuesta = false;
                    if (otraCandidatura.getEstadoCandidatura() == EstadoCandidaturaAdopcionEnum.PROPUESTO) {
                        estaPropuesta = true;
                    }
                    boolean debeDescartar = false;
                    if (esOtra) {
                        if (estaPropuesta) {
                            debeDescartar = true;
                        }
                    }
                    if (debeDescartar) {
                        otraCandidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.DESCARTADO);
                        otraCandidatura.setFechaFin(ahora);
                        otraCandidatura.setMotivoFin("Animal adoptado en otra solicitud");
                        candidaturaAdopcionRepository.save(otraCandidatura);
                        Solicitud otraSolicitud = otraCandidatura.getSolicitud();
                        if (otraSolicitud != null) {
                            if (otraSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.PENDIENTE) {
                                boolean yaProcesada = false;
                                if (otraSolicitud.getId() != null) {
                                    if (solicitudesRechazadasIds.contains(otraSolicitud.getId())) {
                                        yaProcesada = true;
                                    }
                                }
                                if (!yaProcesada) {
                                    otraSolicitud.setEstadoSolicitud(EstadoSolicitudEnum.RECHAZADA);
                                    otraSolicitud.setFechaResolucion(ahora);
                                    otraSolicitud.setMotivoRechazo("Animal adoptado en otra solicitud");
                                    solicitudRepository.save(otraSolicitud);
                                    if (otraSolicitud.getId() != null) {
                                        solicitudesRechazadasIds.add(otraSolicitud.getId());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void bloquearDisponibilidadAdopcion(Animal animal) {
        if (animal != null) {
            if (animal.getId() != null) {
                Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findById(animal.getId());
                if (fichaOpt.isPresent()) {
                    FichaAnimal ficha = fichaOpt.get();
                    ficha.setDisponibleAdopcion(false);
                    fichaAnimalRepository.save(ficha);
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