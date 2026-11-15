package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
import com.protectora.tinkuy.models.FiltrosAnimalesAdmin;
import com.protectora.tinkuy.repositories.FichaAnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class FichaAnimalServiceImpl implements FichaAnimalService {

    private final FichaAnimalRepository fichaAnimalRepository;
    private final EstanciaAnimalService estanciaAnimalService;
    private final SolicitudAnimalService solicitudAnimalService;

    @Override
    public FichaAnimal obtenerPorId(Long id) {

        FichaAnimal ficha = fichaAnimalRepository.findByIdConRelaciones(id).orElseThrow(() -> new AnimalNoEncontradoException("No se ha encontrado el animal"));

        return ficha;
    }

    @Override
    public List<FichaAnimal> obtenerAnimalesConFicha() {

        return fichaAnimalRepository.findAnimalesConFicha();
    }

    @Override
    public List<FichaAnimal> obtenerResultadoFiltros(FiltrosAnimalesAdmin filtros) {

        List<FichaAnimal> animalesFiltrados = new ArrayList<>();

        if (filtros == null) {

            animalesFiltrados = obtenerAnimalesConFicha();

        } else {

            SexoAnimalEnum sexo = filtros.sexo();
            TamanoAnimalEnum tamano = filtros.tamano();
            CategoriaEdadEnum edad = filtros.edad();
            Boolean ppp = filtros.ppp();
            Boolean urgente = filtros.urgente();
            String estado = filtros.estado();
            String esterilizado = filtros.esterilizado();
            String situacion = filtros.situacion();
            Long especieId = filtros.especieId();

            List<FichaAnimal> animalesConFicha = obtenerAnimalesConFicha();

            Map<Long, String> situacionesPorAnimal = new HashMap<>();

            if (situacion != null && !situacion.isBlank()) {
                situacionesPorAnimal = obtenerSituacionesAnimales(animalesConFicha);
            }

            for (FichaAnimal ficha : animalesConFicha) {

                boolean pasaFiltro = true;
                Animal animal = ficha.getAnimal();

                if (pasaFiltro && especieId != null) {

                    if (!especieId.equals(animal.getRaza().getEspecie().getId())) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && sexo != null) {

                    if (animal.getSexo() != sexo) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && tamano != null) {

                    if (animal.getTamano() != tamano) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && edad != null) {

                    LocalDate fechaNacimiento = animal.getFechaNacimiento();
                    LocalDate fechaReferencia = LocalDate.now();

                    if (ficha.getFechaFallecimiento() != null) {
                        fechaReferencia = ficha.getFechaFallecimiento();
                    }

                    if (fechaNacimiento == null || fechaNacimiento.isAfter(fechaReferencia)) {

                        pasaFiltro = false;

                    } else {

                        long anios = ChronoUnit.YEARS.between(
                                fechaNacimiento, fechaReferencia);

                        switch (edad) {

                            case CACHORRO:
                                if (anios >= 1) {
                                    pasaFiltro = false;
                                }
                                break;

                            case ADULTO:
                                if (anios < 1 || anios > 7) {
                                    pasaFiltro = false;
                                }
                                break;

                            case SENIOR:
                                if (anios < 8) {
                                    pasaFiltro = false;
                                }
                                break;
                        }
                    }
                }

                if (pasaFiltro && Boolean.TRUE.equals(ppp)) {

                    if (!Boolean.TRUE.equals(animal.getPpp())) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && Boolean.TRUE.equals(urgente)) {

                    if (!ficha.isUrgente()) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && esterilizado != null && !esterilizado.isBlank()) {

                    Boolean esEsterilizado = animal.getEsterilizado();

                    if (esterilizado.equalsIgnoreCase("true")
                            && !Boolean.TRUE.equals(esEsterilizado)) {

                        pasaFiltro = false;

                    } else if (esterilizado.equalsIgnoreCase("false")
                            && !Boolean.FALSE.equals(esEsterilizado)) {

                        pasaFiltro = false;

                    } else if (esterilizado.equalsIgnoreCase("desconocido")
                            && esEsterilizado != null) {

                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && estado != null && !estado.isBlank()) {

                    boolean fallecido = false;

                    if (ficha.getFechaFallecimiento() != null) {
                        fallecido = true;
                    }

                    if ((estado.equalsIgnoreCase("activo") && fallecido)
                            || (estado.equalsIgnoreCase("fallecido") && !fallecido)) {

                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro && situacion != null && !situacion.isBlank()) {

                    String situacionCalculada = situacionesPorAnimal.get(animal.getId());

                    if (situacionCalculada == null
                            || !situacionCalculada.equalsIgnoreCase(situacion.trim())) {

                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {
                    animalesFiltrados.add(ficha);
                }
            }
        }

        return animalesFiltrados;
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha) {

        String situacion = null;

        if (ficha != null && ficha.getFechaFallecimiento() == null) {

            Long animalId = ficha.getAnimal().getId();

            Set<Long> animalesIds = new HashSet<>();
            animalesIds.add(animalId);

            Set<Long> animalesAdoptados = new HashSet<>();
            Set<Long> animalesEnAcogida = new HashSet<>();

            if (estanciaAnimalService.estaAdoptado(animalId)) {
                animalesAdoptados.add(animalId);
            }

            if (estanciaAnimalService.estaEnAcogida(animalId)) {
                animalesEnAcogida.add(animalId);
            }

            Map<Long, Solicitud> ultimasSolicitudesActivas = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

            situacion = calcularSituacionAnimal(ficha, animalesAdoptados, animalesEnAcogida, ultimasSolicitudesActivas);
        }

        return situacion;
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas) {

        return calcularSituacionAnimal(ficha, animalesAdoptados, animalesEnAcogida, ultimasSolicitudesActivas);
    }

    private String calcularSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas) {

        String situacion = null;

        if (ficha != null && ficha.getFechaFallecimiento() == null) {

            Long animalId = ficha.getAnimal().getId();

            situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

            if (animalesAdoptados.contains(animalId)) {

                situacion = SituacionAnimalEnum.ADOPTADO.getEtiqueta();

            } else if (animalesEnAcogida.contains(animalId)) {

                situacion = SituacionAnimalEnum.EN_ACOGIDA.getEtiqueta();

            } else if (ficha.isDisponibleAdopcion() || ficha.isDisponibleAcogida()) {

                Solicitud ultimaSolicitud = ultimasSolicitudesActivas.get(animalId);

                situacion = calcularSituacionPorSolicitud(ultimaSolicitud);
            }
        }

        return situacion;
    }

    @Override
    public Map<Long, String> obtenerSituacionesAnimales(List<FichaAnimal> fichas) {

        Map<Long, String> situacionesPorAnimal = new HashMap<>();

        if (fichas != null && !fichas.isEmpty()) {

            Set<Long> animalesIds = new HashSet<>();

            for (FichaAnimal ficha : fichas) {
                animalesIds.add(ficha.getAnimal().getId());
            }

            Set<Long> animalesAdoptados = new HashSet<>(estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ADOPTANTE));

            Set<Long> animalesEnAcogida = new HashSet<>(estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ACOGIDA));

            Map<Long, Solicitud> ultimasSolicitudesActivas = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

            for (FichaAnimal ficha : fichas) {

                Long animalId = ficha.getAnimal().getId();

                String situacion = calcularSituacionAnimal(ficha, animalesAdoptados, animalesEnAcogida, ultimasSolicitudesActivas);

                situacionesPorAnimal.put(animalId, situacion);
            }
        }

        return situacionesPorAnimal;
    }


    private String calcularSituacionPorSolicitud(Solicitud solicitud) {

        String situacionCalculada = SituacionAnimalEnum.DISPONIBLE.getEtiqueta();

        if (solicitud != null && solicitud.getEstadoSolicitud() != null) {

            EstadoSolicitudEnum estado = solicitud.getEstadoSolicitud();
            TipoSolicitudEnum tipo = solicitud.getTipoSolicitud();

            boolean esAcogida = tipo == TipoSolicitudEnum.ACOGIDA;

            switch (estado) {

                case PENDIENTE:
                case ESPERANDO_CUESTIONARIO:
                    situacionCalculada = SituacionAnimalEnum.SOLICITADO.getEtiqueta();
                    break;

                case EN_TRAMITE:
                case ESPERANDO_REVISION:

                    if (esAcogida) {

                        situacionCalculada =
                                SituacionAnimalEnum.EN_VALORACION_ACOGIDA.getEtiqueta();

                    } else if (estado == EstadoSolicitudEnum.EN_TRAMITE) {

                        situacionCalculada =
                                SituacionAnimalEnum.EN_TRAMITE_ADOPCION.getEtiqueta();

                    } else {

                        situacionCalculada =
                                SituacionAnimalEnum.EN_REVISION_ADOPCION.getEtiqueta();
                    }
                    break;

                case APROBADA:

                    if (esAcogida) {

                        situacionCalculada =
                                SituacionAnimalEnum.EN_ACOGIDA.getEtiqueta();

                    } else {

                        situacionCalculada =
                                SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();
                    }
                    break;

                default:
                    break;
            }
        }

        return situacionCalculada;
    }

    @Override
    public Long obtenerTotalAnimalesRegistrados() {

        return fichaAnimalRepository.count();
    }

    @Override
    public Long obtenerTotalUrgentes() {

        return fichaAnimalRepository.countByUrgenteTrueAndFechaFallecimientoIsNull();
    }

    @Override
    public Long obtenerTotalEnAdopcion() {

        return fichaAnimalRepository.countByDisponibleAdopcionTrueAndFechaFallecimientoIsNull();
    }

    @Override
    public Long obtenerTotalAdoptados() {

        return fichaAnimalRepository.countAnimalesAdoptados(TipoEstanciaEnum.ADOPTANTE);
    }
}
