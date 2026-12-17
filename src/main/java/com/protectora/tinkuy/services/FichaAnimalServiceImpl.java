package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.dto.FiltrosAnimalesUserDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
import com.protectora.tinkuy.repositories.DocumentoAdopcionRepository;
import com.protectora.tinkuy.repositories.EstanciaAnimalRepository;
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
    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final SolicitudAnimalService solicitudAnimalService;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;

    @Override
    public FichaAnimal obtenerPorId(Long id) {
        Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findByIdConRelaciones(id);
        if (fichaOpt.isEmpty()) {
            throw new AnimalNoEncontradoException("No se ha encontrado el animal");
        }
        FichaAnimal ficha = fichaOpt.get();
        return ficha;
    }

    @Override
    public List<FichaAnimal> obtenerAnimalesConFicha() {
        List<FichaAnimal> fichas = fichaAnimalRepository.findAnimalesConFicha();
        return fichas;
    }

    @Override
    public List<FichaAnimal> obtenerResultadoFiltrosAdmin(FiltrosAnimalesAdminDto filtrosDto) {
        List<FichaAnimal> animalesFiltrados = new ArrayList<>();
        List<FichaAnimal> animalesConFicha = obtenerAnimalesConFicha();

        if (filtrosDto == null) {
            for (FichaAnimal ficha : animalesConFicha) {
                if (ficha != null) {
                    animalesFiltrados.add(ficha);
                }
            }
        } else {
            SexoAnimalEnum sexo = filtrosDto.getSexo();
            TamanoAnimalEnum tamano = filtrosDto.getTamano();
            CategoriaEdadEnum edad = filtrosDto.getEdad();
            Boolean ppp = filtrosDto.getPpp();
            Boolean urgente = filtrosDto.getUrgente();
            String estado = filtrosDto.getEstado();
            String esterilizado = filtrosDto.getEsterilizado();
            String situacion = filtrosDto.getSituacion();
            Long especieId = filtrosDto.getEspecieId();

            Map<Long, String> situacionesPorAnimal = new HashMap<>();

            if (situacion != null) {
                if (!situacion.isBlank()) {
                    situacionesPorAnimal = obtenerSituacionesAnimales(animalesConFicha);
                }
            }

            for (FichaAnimal ficha : animalesConFicha) {
                boolean pasaFiltro = true;

                if (ficha == null) {
                    pasaFiltro = false;
                }

                Animal animal = null;

                if (pasaFiltro) {
                    animal = ficha.getAnimal();
                    if (animal == null) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {
                    if (especieId != null) {
                        Long especieAnimalId = null;
                        if (animal.getRaza() != null) {
                            if (animal.getRaza().getEspecie() != null) {
                                especieAnimalId = animal.getRaza().getEspecie().getId();
                            }
                        }
                        if (especieAnimalId == null) {
                            pasaFiltro = false;
                        } else if (!especieId.equals(especieAnimalId)) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    if (sexo != null) {
                        if (animal.getSexo() != sexo) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    if (tamano != null) {
                        if (animal.getTamano() != tamano) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    if (edad != null) {
                        boolean edadValida = evaluarFiltroEdad(ficha, animal, edad);
                        if (!edadValida) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    if (Boolean.TRUE.equals(ppp)) {
                        if (!Boolean.TRUE.equals(animal.getPpp())) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    if (Boolean.TRUE.equals(urgente)) {
                        if (!ficha.isUrgente()) {
                            pasaFiltro = false;
                        }
                    }
                }

                if (pasaFiltro) {
                    boolean esterilizadoValido = evaluarFiltroEsterilizado(animal, esterilizado);
                    if (!esterilizadoValido) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {
                    boolean estadoValido = evaluarFiltroEstado(ficha, estado);
                    if (!estadoValido) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {
                    boolean situacionValida = evaluarFiltroSituacion(animal, situacion, situacionesPorAnimal);
                    if (!situacionValida) {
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
    @Transactional
    public FichaAnimal agregar(FichaAnimal fichaAnimal) {
        FichaAnimal guardada = fichaAnimalRepository.save(fichaAnimal);
        return guardada;
    }

    @Override
    @Transactional
    public FichaAnimal editar(FichaAnimal fichaAnimal) {
        obtenerPorId(fichaAnimal.getId());
        FichaAnimal editada = fichaAnimalRepository.save(fichaAnimal);
        return editada;
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas) {
        Set<Long> animalesEsperandoEntrega = new HashSet<>();
        String situacion = calcularSituacionAnimal(
                ficha,
                animalesAdoptados,
                animalesEnAcogida,
                animalesEsperandoEntrega,
                ultimasSolicitudesActivas
        );
        return situacion;
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha) {
        String situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

        if (ficha != null) {
            if (ficha.getFechaFallecimiento() == null) {
                if (ficha.getAnimal() != null) {
                    Long animalId = ficha.getAnimal().getId();
                    if (animalId != null) {
                        List<FichaAnimal> unicaFicha = new ArrayList<>();
                        unicaFicha.add(ficha);
                        Map<Long, String> mapa = obtenerSituacionesAnimales(unicaFicha);
                        if (mapa.containsKey(animalId)) {
                            situacion = mapa.get(animalId);
                        }
                    }
                }
            }
        }

        return situacion;
    }

    @Override
    public Map<Long, String> obtenerSituacionesAnimales(List<FichaAnimal> fichas) {
        Map<Long, String> situacionesPorAnimal = new HashMap<>();

        if (fichas != null) {
            if (!fichas.isEmpty()) {
                Set<Long> animalesIds = new HashSet<>();

                for (FichaAnimal ficha : fichas) {
                    if (ficha != null) {
                        if (ficha.getFechaFallecimiento() == null) {
                            if (ficha.getAnimal() != null) {
                                if (ficha.getAnimal().getId() != null) {
                                    animalesIds.add(ficha.getAnimal().getId());
                                }
                            }
                        }
                    }
                }

                if (!animalesIds.isEmpty()) {
                    List<Long> listaAdoptados = estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ADOPCION);
                    Set<Long> animalesAdoptados = new HashSet<>();
                    if (listaAdoptados != null) {
                        for (Long id : listaAdoptados) {
                            animalesAdoptados.add(id);
                        }
                    }

                    List<Long> listaAcogida = estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ACOGIDA);
                    Set<Long> animalesEnAcogida = new HashSet<>();
                    if (listaAcogida != null) {
                        for (Long id : listaAcogida) {
                            animalesEnAcogida.add(id);
                        }
                    }

                    Set<Long> animalesEsperandoEntrega = obtenerAnimalesEsperandoEntrega(animalesIds, animalesAdoptados);
                    Map<Long, Solicitud> ultimasSolicitudesActivas = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

                    for (FichaAnimal ficha : fichas) {
                        if (ficha != null) {
                            if (ficha.getFechaFallecimiento() == null) {
                                if (ficha.getAnimal() != null) {
                                    if (ficha.getAnimal().getId() != null) {
                                        Long animalId = ficha.getAnimal().getId();
                                        String situacion = calcularSituacionAnimal(
                                                ficha,
                                                animalesAdoptados,
                                                animalesEnAcogida,
                                                animalesEsperandoEntrega,
                                                ultimasSolicitudesActivas
                                        );
                                        situacionesPorAnimal.put(animalId, situacion);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return situacionesPorAnimal;
    }

    private boolean tieneDocumentoVinculanteCerradoParaSolicitudActual(Long animalId, Solicitud solicitudActual) {
        boolean cerrado = false;

        if (animalId != null && solicitudActual != null && solicitudActual.getId() != null) {
            List<DocumentoAdopcion> documentos = documentoAdopcionRepository.obtenerDocumentosPorAnimalId(animalId);
            if (documentos != null && !documentos.isEmpty()) {
                for (DocumentoAdopcion doc : documentos) {
                    if (doc != null && obtenerFechaCierreDocumento(doc) != null) {
                        Solicitud solicitudDoc = null;
                        if (doc.getCustodiaAnimal() != null) {
                            solicitudDoc = doc.getCustodiaAnimal().getSolicitud();
                        }

                        if (solicitudDoc != null && solicitudActual.getId().equals(solicitudDoc.getId())) {
                            cerrado = true;
                        }
                    }
                }
            }
        }

        return cerrado;
    }

    private LocalDate obtenerFechaCierreDocumento(DocumentoAdopcion doc) {
        LocalDate fechaCierre = null;

        if (doc != null) {
            if (doc.getFechaAnulacion() != null) {
                fechaCierre = doc.getFechaAnulacion();
            } else if (doc.getFechaResolucion() != null) {
                fechaCierre = doc.getFechaResolucion();
            } else if (doc.getFechaExtincion() != null) {
                fechaCierre = doc.getFechaExtincion();
            }
        }

        return fechaCierre;
    }

    private Set<Long> obtenerAnimalesEsperandoEntrega(Set<Long> animalesIds, Set<Long> animalesAdoptados) {
        Set<Long> resultado = new HashSet<>();

        if (animalesIds != null) {
            if (!animalesIds.isEmpty()) {
                List<Long> idsConDocumentoAbierto = documentoAdopcionRepository.obtenerAnimalesConDocumentoAdopcionAbierto(animalesIds);
                if (idsConDocumentoAbierto != null) {
                    for (Long animalId : idsConDocumentoAbierto) {
                        if (animalId != null) {
                            boolean yaAdoptado = false;
                            if (animalesAdoptados != null) {
                                if (animalesAdoptados.contains(animalId)) {
                                    yaAdoptado = true;
                                }
                            }
                            boolean tieneEstanciaAdopcionAbierta = false;
                            if (!yaAdoptado) {
                                List<EstanciaAnimal> estanciasAbiertas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
                                if (estanciasAbiertas != null) {
                                    for (EstanciaAnimal estancia : estanciasAbiertas) {
                                        if (estancia != null) {
                                            if (estancia.getTipoEstancia() == TipoEstanciaEnum.ADOPCION) {
                                                tieneEstanciaAdopcionAbierta = true;
                                            }
                                        }
                                    }
                                }
                            }
                            if (!yaAdoptado) {
                                if (!tieneEstanciaAdopcionAbierta) {
                                    resultado.add(animalId);
                                }
                            }
                        }
                    }
                }
            }
        }

        return resultado;
    }

    @Override
    public Long obtenerTotalAnimalesRegistrados() {
        Long total = fichaAnimalRepository.count();
        return total;
    }

    @Override
    public Long obtenerTotalUrgentes() {
        Long total = fichaAnimalRepository.countByUrgenteTrueAndFechaFallecimientoIsNull();
        return total;
    }

    @Override
    public Long obtenerTotalEnAdopcion() {
        Long total = fichaAnimalRepository.countByDisponibleAdopcionTrueAndFechaFallecimientoIsNull();
        return total;
    }

    @Override
    public Long obtenerTotalAdoptados() {
        Long total = fichaAnimalRepository.countAnimalesAdoptados(TipoEstanciaEnum.ADOPCION);
        return total;
    }

    private String calcularSituacionAnimal(
            FichaAnimal ficha,
            Set<Long> animalesAdoptados,
            Set<Long> animalesEnAcogida,
            Set<Long> animalesEsperandoEntrega,
            Map<Long, Solicitud> ultimasSolicitudesActivas) {

        String situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

        if (ficha != null && ficha.getFechaFallecimiento() == null && ficha.getAnimal() != null) {
            Long animalId = ficha.getAnimal().getId();

            boolean estaAdoptado = false;
            if (animalId != null && animalesAdoptados != null && animalesAdoptados.contains(animalId)) {
                estaAdoptado = true;
            }
            boolean estaEnAcogida = false;
            if (animalId != null && animalesEnAcogida != null && animalesEnAcogida.contains(animalId)) {
                estaEnAcogida = true;
            }
            boolean esperandoEntrega = false;
            if (animalId != null && animalesEsperandoEntrega != null && animalesEsperandoEntrega.contains(animalId)) {
                esperandoEntrega = true;
            }

            Solicitud ultimaSolicitud = null;
            if (ultimasSolicitudesActivas != null && animalId != null) {
                ultimaSolicitud = ultimasSolicitudesActivas.get(animalId);
            }

            boolean tieneDocumentoVinculanteCerradoParaActual = tieneDocumentoVinculanteCerradoParaSolicitudActual(animalId, ultimaSolicitud);

            boolean tieneAdopcionAprobadaSinDocumentoVinculanteCerrado = false;
            if (ultimaSolicitud != null
                    && ultimaSolicitud.getTipoSolicitud() == TipoSolicitudEnum.ADOPCION
                    && ultimaSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.APROBADA
                    && !tieneDocumentoVinculanteCerradoParaActual) {
                tieneAdopcionAprobadaSinDocumentoVinculanteCerrado = true;
            }

            if (estaAdoptado) {
                situacion = SituacionAnimalEnum.ADOPTADO.getEtiqueta();
            } else if (esperandoEntrega) {
                situacion = SituacionAnimalEnum.ESPERANDO_ENTREGA.getEtiqueta();
            } else if (tieneAdopcionAprobadaSinDocumentoVinculanteCerrado) {
                situacion = SituacionAnimalEnum.EN_REVISION_ADOPCION.getEtiqueta();
            } else if (estaEnAcogida) {
                situacion = SituacionAnimalEnum.EN_ACOGIDA.getEtiqueta();
            } else {
                situacion = calcularSituacionPorSolicitud(ultimaSolicitud, ficha, tieneDocumentoVinculanteCerradoParaActual);
            }
        }

        return situacion;
    }

    private String calcularSituacionPorSolicitud(Solicitud solicitud, FichaAnimal ficha, boolean tieneDocumentoVinculanteCerrado) {
        String situacion = obtenerSituacionDisponibilidad(ficha);

        if (solicitud != null && solicitud.getEstadoSolicitud() != null) {
            EstadoSolicitudEnum estado = solicitud.getEstadoSolicitud();
            TipoSolicitudEnum tipo = solicitud.getTipoSolicitud();

            if (tipo == TipoSolicitudEnum.ADOPCION && estado == EstadoSolicitudEnum.APROBADA && !tieneDocumentoVinculanteCerrado) {
                situacion = SituacionAnimalEnum.EN_REVISION_ADOPCION.getEtiqueta();
            } else if (tipo == TipoSolicitudEnum.ACOGIDA && estado == EstadoSolicitudEnum.APROBADA) {
                situacion = SituacionAnimalEnum.EN_VALORACION_ACOGIDA.getEtiqueta();
            } else if (estado == EstadoSolicitudEnum.PENDIENTE && (ficha.isDisponibleAdopcion() || ficha.isDisponibleAcogida())) {
                situacion = SituacionAnimalEnum.SOLICITADO.getEtiqueta();
            }
        }

        return situacion;
    }

    private String obtenerSituacionDisponibilidad(FichaAnimal ficha) {
        String situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

        if (ficha.isDisponibleAdopcion()) {
            if (ficha.isDisponibleAcogida()) {
                situacion = SituacionAnimalEnum.DISPONIBLE_ADOPCION_Y_ACOGIDA.getEtiqueta();
            } else {
                situacion = SituacionAnimalEnum.DISPONIBLE_ADOPCION.getEtiqueta();
            }
        } else if (ficha.isDisponibleAcogida()) {
            situacion = SituacionAnimalEnum.DISPONIBLE_ACOGIDA.getEtiqueta();
        }

        return situacion;
    }

    private boolean evaluarFiltroEdad(FichaAnimal ficha, Animal animal, CategoriaEdadEnum edad) {
        boolean valido = true;

        LocalDate fechaNacimiento = animal.getFechaNacimiento();
        LocalDate fechaReferencia = LocalDate.now();

        if (ficha.getFechaFallecimiento() != null) {
            fechaReferencia = ficha.getFechaFallecimiento();
        }

        if (fechaNacimiento == null) {
            valido = false;
        } else if (fechaNacimiento.isAfter(fechaReferencia)) {
            valido = false;
        } else {
            long anios = ChronoUnit.YEARS.between(fechaNacimiento, fechaReferencia);

            switch (edad) {
                case CACHORRO:
                    if (anios >= 1) {
                        valido = false;
                    }
                    break;
                case ADULTO:
                    if (anios < 1) {
                        valido = false;
                    }
                    if (anios > 7) {
                        valido = false;
                    }
                    break;
                case SENIOR:
                    if (anios < 8) {
                        valido = false;
                    }
                    break;
            }
        }

        return valido;
    }

    private boolean evaluarFiltroEsterilizado(Animal animal, String esterilizado) {
        boolean valido = true;

        if (esterilizado != null) {
            if (!esterilizado.isBlank()) {
                Boolean esEsterilizado = animal.getEsterilizado();

                if (esterilizado.equalsIgnoreCase("true")) {
                    if (!Boolean.TRUE.equals(esEsterilizado)) {
                        valido = false;
                    }
                } else if (esterilizado.equalsIgnoreCase("false")) {
                    if (!Boolean.FALSE.equals(esEsterilizado)) {
                        valido = false;
                    }
                } else if (esterilizado.equalsIgnoreCase("desconocido")) {
                    if (esEsterilizado != null) {
                        valido = false;
                    }
                }
            }
        }

        return valido;
    }

    private boolean evaluarFiltroEstado(FichaAnimal ficha, String estado) {
        boolean valido = true;

        if (estado != null) {
            if (!estado.isBlank()) {
                boolean fallecido = false;
                if (ficha.getFechaFallecimiento() != null) {
                    fallecido = true;
                }

                if (estado.equalsIgnoreCase("activo")) {
                    if (fallecido) {
                        valido = false;
                    }
                } else if (estado.equalsIgnoreCase("fallecido")) {
                    if (!fallecido) {
                        valido = false;
                    }
                }
            }
        }

        return valido;
    }

    private boolean evaluarFiltroSituacion(Animal animal, String situacion, Map<Long, String> situacionesPorAnimal) {
        boolean valido = true;

        if (situacion != null) {
            if (!situacion.isBlank()) {
                Long animalId = animal.getId();
                String situacionCalculada = null;

                if (animalId != null) {
                    situacionCalculada = situacionesPorAnimal.get(animalId);
                }

                valido = false;
                if (situacionCalculada != null) {
                    if (situacionCalculada.equalsIgnoreCase(situacion.trim())) {
                        valido = true;
                    }
                }
            }
        }

        return valido;
    }

    @Override
    public List<FichaAnimal> obtenerAnimalesDisponiblesParaAdopcion() {
        List<FichaAnimal> candidatas = fichaAnimalRepository.findAnimalesCandidatosDisponiblesAdopcion();
        List<FichaAnimal> resultado = new ArrayList<>();

        if (candidatas != null) {
            if (!candidatas.isEmpty()) {
                Map<Long, String> situacionesPorAnimal = obtenerSituacionesAnimales(candidatas);
                Set<String> situacionesPermitidas = new HashSet<>();
                situacionesPermitidas.add(SituacionAnimalEnum.DISPONIBLE_ADOPCION.getEtiqueta());
                situacionesPermitidas.add(SituacionAnimalEnum.DISPONIBLE_ADOPCION_Y_ACOGIDA.getEtiqueta());
                situacionesPermitidas.add(SituacionAnimalEnum.SOLICITADO.getEtiqueta());

                for (FichaAnimal ficha : candidatas) {
                    if (ficha != null) {
                        if (ficha.getAnimal() != null) {
                            if (ficha.getAnimal().getId() != null) {
                                Long animalId = ficha.getAnimal().getId();
                                String situacion = situacionesPorAnimal.get(animalId);
                                if (situacion != null) {
                                    if (situacionesPermitidas.contains(situacion)) {
                                        resultado.add(ficha);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return resultado;
    }

    @Override
    public List<FichaAnimal> obtenerResultadoFiltrosUser(FiltrosAnimalesUserDto filtros) {
        List<FichaAnimal> animalesFiltrados = new ArrayList<>();
        List<FichaAnimal> animalesDisponibles = obtenerAnimalesDisponiblesParaAdopcion();

        if (filtros == null) {
            for (FichaAnimal ficha : animalesDisponibles) {
                if (ficha != null) {
                    animalesFiltrados.add(ficha);
                }
            }
        } else {
            Long especieId = filtros.getEspecieId();
            boolean urgente = false;
            if (filtros.isUrgente()) {
                urgente = true;
            }
            Optional<CategoriaEdadEnum> edadOpt = parsearCategoriaEdad(filtros.getEdad());
            Optional<TamanoAnimalEnum> tamanoOpt = parsearTamanoAnimal(filtros.getTamano());
            Optional<SexoAnimalEnum> sexoOpt = parsearSexoAnimal(filtros.getSexo());

            boolean filtroInvalido = false;
            if (tieneValorInvalido(filtros.getEdad(), edadOpt)) {
                filtroInvalido = true;
            }
            if (tieneValorInvalido(filtros.getTamano(), tamanoOpt)) {
                filtroInvalido = true;
            }
            if (tieneValorInvalido(filtros.getSexo(), sexoOpt)) {
                filtroInvalido = true;
            }

            if (!filtroInvalido) {
                for (FichaAnimal ficha : animalesDisponibles) {
                    boolean cumple = cumpleFiltrosUsuario(ficha, especieId, edadOpt, tamanoOpt, sexoOpt, urgente);
                    if (cumple) {
                        animalesFiltrados.add(ficha);
                    }
                }
            }
        }

        return animalesFiltrados;
    }

    private boolean cumpleFiltrosUsuario(
            FichaAnimal ficha,
            Long especieId,
            Optional<CategoriaEdadEnum> edadOpt,
            Optional<TamanoAnimalEnum> tamanoOpt,
            Optional<SexoAnimalEnum> sexoOpt,
            boolean urgente) {

        boolean pasaFiltro = true;

        if (ficha == null) {
            pasaFiltro = false;
        }

        Animal animal = null;
        if (pasaFiltro) {
            animal = ficha.getAnimal();
            if (animal == null) {
                pasaFiltro = false;
            }
        }

        if (pasaFiltro) {
            if (especieId != null) {
                Long especieAnimalId = null;
                if (animal.getRaza() != null) {
                    if (animal.getRaza().getEspecie() != null) {
                        especieAnimalId = animal.getRaza().getEspecie().getId();
                    }
                }
                if (especieAnimalId == null) {
                    pasaFiltro = false;
                } else if (!especieId.equals(especieAnimalId)) {
                    pasaFiltro = false;
                }
            }
        }

        if (pasaFiltro) {
            if (sexoOpt.isPresent()) {
                if (animal.getSexo() != sexoOpt.get()) {
                    pasaFiltro = false;
                }
            }
        }

        if (pasaFiltro) {
            if (tamanoOpt.isPresent()) {
                if (animal.getTamano() != tamanoOpt.get()) {
                    pasaFiltro = false;
                }
            }
        }

        if (pasaFiltro) {
            if (edadOpt.isPresent()) {
                boolean edadOk = evaluarFiltroEdad(ficha, animal, edadOpt.get());
                if (!edadOk) {
                    pasaFiltro = false;
                }
            }
        }

        if (pasaFiltro) {
            if (urgente) {
                if (!ficha.isUrgente()) {
                    pasaFiltro = false;
                }
            }
        }

        return pasaFiltro;
    }

    private boolean tieneValorInvalido(String valorCrudo, Optional<?> valorParseado) {
        boolean invalido = false;
        if (valorCrudo != null) {
            if (!valorCrudo.isBlank()) {
                if (valorParseado.isEmpty()) {
                    invalido = true;
                }
            }
        }
        return invalido;
    }

    private Optional<CategoriaEdadEnum> parsearCategoriaEdad(String valor) {
        Optional<CategoriaEdadEnum> resultado = Optional.empty();
        if (valor != null) {
            if (!valor.isBlank()) {
                try {
                    CategoriaEdadEnum categoria = CategoriaEdadEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                    resultado = Optional.of(categoria);
                } catch (IllegalArgumentException ex) {
                    resultado = Optional.empty();
                }
            }
        }
        return resultado;
    }

    private Optional<TamanoAnimalEnum> parsearTamanoAnimal(String valor) {
        Optional<TamanoAnimalEnum> resultado = Optional.empty();
        if (valor != null) {
            if (!valor.isBlank()) {
                try {
                    TamanoAnimalEnum tamano = TamanoAnimalEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                    resultado = Optional.of(tamano);
                } catch (IllegalArgumentException ex) {
                    resultado = Optional.empty();
                }
            }
        }
        return resultado;
    }

    private Optional<SexoAnimalEnum> parsearSexoAnimal(String valor) {
        Optional<SexoAnimalEnum> resultado = Optional.empty();
        if (valor != null) {
            if (!valor.isBlank()) {
                try {
                    SexoAnimalEnum sexo = SexoAnimalEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                    resultado = Optional.of(sexo);
                } catch (IllegalArgumentException ex) {
                    resultado = Optional.empty();
                }
            }
        }
        return resultado;
    }
}