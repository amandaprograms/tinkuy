package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.dto.FiltrosAnimalesUserDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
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

            if (situacion != null && !situacion.isBlank()) {
                situacionesPorAnimal = obtenerSituacionesAnimales(animalesConFicha);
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

                if (pasaFiltro && especieId != null) {

                    Long especieAnimalId = null;

                    if (animal.getRaza() != null && animal.getRaza().getEspecie() != null) {
                        especieAnimalId = animal.getRaza().getEspecie().getId();
                    }

                    if (especieAnimalId == null || !especieId.equals(especieAnimalId)) {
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

                    boolean cumpleEdad = evaluarFiltroEdad(ficha, animal, edad);

                    if (!cumpleEdad) {
                        pasaFiltro = false;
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

                if (pasaFiltro) {

                    boolean cumpleEsterilizado = evaluarFiltroEsterilizado(animal, esterilizado);

                    if (!cumpleEsterilizado) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {

                    boolean cumpleEstado = evaluarFiltroEstado(ficha, estado);

                    if (!cumpleEstado) {
                        pasaFiltro = false;
                    }
                }

                if (pasaFiltro) {

                    boolean cumpleSituacion = evaluarFiltroSituacion(animal, situacion, situacionesPorAnimal);

                    if (!cumpleSituacion) {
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

        return fichaAnimalRepository.save(fichaAnimal);
    }

    @Override
    @Transactional
    public FichaAnimal editar(FichaAnimal fichaAnimal) {

        obtenerPorId(fichaAnimal.getId());
        return fichaAnimalRepository.save(fichaAnimal);
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas) {

        return calcularSituacionAnimal(ficha, animalesAdoptados, animalesEnAcogida, ultimasSolicitudesActivas);
    }

    @Override
    public String obtenerSituacionAnimal(FichaAnimal ficha) {

        String situacion = null;

        if (ficha != null && ficha.getFechaFallecimiento() == null && ficha.getAnimal() != null) {

            Long animalId = ficha.getAnimal().getId();

            if (animalId != null) {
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
        }

        return situacion;
    }

    @Override
    public Map<Long, String> obtenerSituacionesAnimales(List<FichaAnimal> fichas) {

        Map<Long, String> situacionesPorAnimal = new HashMap<>();

        if (fichas != null && !fichas.isEmpty()) {

            Set<Long> animalesIds = new HashSet<>();

            for (FichaAnimal ficha : fichas) {

                if (ficha != null && ficha.getAnimal() != null && ficha.getAnimal().getId() != null) {

                    animalesIds.add(ficha.getAnimal().getId());
                }
            }

            List<Long> listaAdoptados = estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ADOPCION);

            Set<Long> animalesAdoptados = new HashSet<>();

            for (Long id : listaAdoptados) {
                animalesAdoptados.add(id);
            }

            List<Long> listaAcogida = estanciaAnimalService.obtenerAnimalesConEstanciaVigente(animalesIds, TipoEstanciaEnum.ACOGIDA);

            Set<Long> animalesEnAcogida = new HashSet<>();

            for (Long id : listaAcogida) {
                animalesEnAcogida.add(id);
            }

            Map<Long, Solicitud> ultimasSolicitudesActivas = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);

            for (FichaAnimal ficha : fichas) {

                if (ficha != null && ficha.getAnimal() != null && ficha.getAnimal().getId() != null) {

                    Long animalId = ficha.getAnimal().getId();
                    String situacion = calcularSituacionAnimal(ficha, animalesAdoptados, animalesEnAcogida, ultimasSolicitudesActivas);

                    situacionesPorAnimal.put(animalId, situacion);
                }
            }
        }

        return situacionesPorAnimal;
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

        return fichaAnimalRepository.countAnimalesAdoptados(TipoEstanciaEnum.ADOPCION);
    }

    private String calcularSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas) {

        String situacion = null;

        if (ficha != null && ficha.getFechaFallecimiento() == null && ficha.getAnimal() != null) {

            Long animalId = ficha.getAnimal().getId();

            situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

            boolean estaAdoptado = false;

            if (animalesAdoptados != null && animalId != null && animalesAdoptados.contains(animalId)) {

                estaAdoptado = true;
            }

            boolean estaEnAcogida = false;

            if (animalesEnAcogida != null && animalId != null && animalesEnAcogida.contains(animalId)) {

                estaEnAcogida = true;
            }

            if (estaAdoptado) {

                situacion = SituacionAnimalEnum.ADOPTADO.getEtiqueta();

            } else if (estaEnAcogida) {

                situacion = SituacionAnimalEnum.EN_ACOGIDA.getEtiqueta();

            } else if (ficha.isDisponibleAdopcion() || ficha.isDisponibleAcogida()) {

                Solicitud ultimaSolicitud = null;

                if (ultimasSolicitudesActivas != null && animalId != null) {

                    ultimaSolicitud = ultimasSolicitudesActivas.get(animalId);
                }

                situacion = calcularSituacionPorSolicitud(ultimaSolicitud, ficha);
            }
        }

        return situacion;
    }

    private String calcularSituacionPorSolicitud(Solicitud solicitud, FichaAnimal ficha) {

        String situacionCalculada = obtenerSituacionDisponibilidad(ficha);

        if (solicitud != null && solicitud.getEstadoSolicitud() != null) {

            EstadoSolicitudEnum estado = solicitud.getEstadoSolicitud();
            TipoSolicitudEnum tipo = solicitud.getTipoSolicitud();

            boolean esAcogida = false;

            if (tipo == TipoSolicitudEnum.ACOGIDA) {
                esAcogida = true;
            }

            if (estado == EstadoSolicitudEnum.PENDIENTE || estado == EstadoSolicitudEnum.ESPERANDO_CUESTIONARIO) {

                situacionCalculada = SituacionAnimalEnum.SOLICITADO.getEtiqueta();

            } else if (estado == EstadoSolicitudEnum.EN_TRAMITE || estado == EstadoSolicitudEnum.ESPERANDO_REVISION) {

                if (esAcogida) {

                    situacionCalculada = SituacionAnimalEnum.EN_VALORACION_ACOGIDA.getEtiqueta();

                } else if (estado == EstadoSolicitudEnum.EN_TRAMITE) {

                    situacionCalculada = SituacionAnimalEnum.EN_TRAMITE_ADOPCION.getEtiqueta();

                } else {

                    situacionCalculada = SituacionAnimalEnum.EN_REVISION_ADOPCION.getEtiqueta();
                }

            } else if (estado == EstadoSolicitudEnum.APROBADA) {

                if (esAcogida) {

                    situacionCalculada = SituacionAnimalEnum.EN_ACOGIDA.getEtiqueta();

                } else {

                    situacionCalculada = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();
                }
            }
        }

        return situacionCalculada;
    }

    private String obtenerSituacionDisponibilidad(FichaAnimal ficha) {

        String situacion = SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta();

        if (ficha.isDisponibleAdopcion() && ficha.isDisponibleAcogida()) {

            situacion = SituacionAnimalEnum.DISPONIBLE_ADOPCION_Y_ACOGIDA.getEtiqueta();

        } else if (ficha.isDisponibleAdopcion()) {

            situacion = SituacionAnimalEnum.DISPONIBLE_ADOPCION.getEtiqueta();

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

        if (fechaNacimiento == null || fechaNacimiento.isAfter(fechaReferencia)) {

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
                    if (anios < 1 || anios > 7) {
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

        if (esterilizado != null && !esterilizado.isBlank()) {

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

        return valido;
    }

    private boolean evaluarFiltroEstado(FichaAnimal ficha, String estado) {

        boolean valido = true;

        if (estado != null && !estado.isBlank()) {

            boolean fallecido = false;

            if (ficha.getFechaFallecimiento() != null) {

                fallecido = true;
            }

            if (estado.equalsIgnoreCase("activo") && fallecido) {

                valido = false;

            } else if (estado.equalsIgnoreCase("fallecido") && !fallecido) {

                valido = false;
            }
        }

        return valido;
    }

    private boolean evaluarFiltroSituacion(Animal animal, String situacion, Map<Long, String> situacionesPorAnimal) {

        boolean valido = true;

        if (situacion != null && !situacion.isBlank()) {

            Long animalId = animal.getId();
            String situacionCalculada = null;

            if (animalId != null) {

                situacionCalculada = situacionesPorAnimal.get(animalId);
            }

            if (situacionCalculada != null && situacion != null && situacionCalculada.equalsIgnoreCase(situacion.trim())) {

                valido = true;

            } else {

                valido = false;
            }
        }

        return valido;
    }

    @Override
    public List<FichaAnimal> obtenerAnimalesDisponiblesParaAdopcion() {

        List<EstadoSolicitudEnum> estados = List.of(EstadoSolicitudEnum.EN_TRAMITE, EstadoSolicitudEnum.APROBADA);

        List<FichaAnimal> animalesEnAdopcion = fichaAnimalRepository.findAnimalesDisponiblesParaAdopcion(TipoSolicitudEnum.ADOPCION, estados);

        return animalesEnAdopcion;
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
            boolean urgente = filtros.isUrgente();
            Optional<CategoriaEdadEnum> edadOpt = parsearCategoriaEdad(filtros.getEdad());
            Optional<TamanoAnimalEnum> tamanoOpt = parsearTamanoAnimal(filtros.getTamano());
            Optional<SexoAnimalEnum> sexoOpt = parsearSexoAnimal(filtros.getSexo());

            boolean filtroInvalido = tieneValorInvalido(filtros.getEdad(), edadOpt)
                    || tieneValorInvalido(filtros.getTamano(), tamanoOpt)
                    || tieneValorInvalido(filtros.getSexo(), sexoOpt);

            if (!filtroInvalido) {

                for (FichaAnimal ficha : animalesDisponibles) {

                    boolean pasaFiltro = cumpleFiltrosUsuario(ficha, especieId, edadOpt, tamanoOpt, sexoOpt, urgente);

                    if (pasaFiltro) {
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

        Optional<Animal> animalOpt = Optional.empty();

        if (pasaFiltro && ficha.getAnimal() != null) {
            animalOpt = Optional.of(ficha.getAnimal());
        }

        if (pasaFiltro && animalOpt.isEmpty()) {
            pasaFiltro = false;
        }

        if (pasaFiltro && especieId != null) {

            Animal animal = animalOpt.get();
            Optional<Long> especieAnimalIdOpt = Optional.empty();

            if (animal.getRaza() != null && animal.getRaza().getEspecie() != null && animal.getRaza().getEspecie().getId() != null) {
                especieAnimalIdOpt = Optional.of(animal.getRaza().getEspecie().getId());
            }

            if (especieAnimalIdOpt.isEmpty() || !especieId.equals(especieAnimalIdOpt.get())) {
                pasaFiltro = false;
            }
        }

        if (pasaFiltro && sexoOpt.isPresent()) {
            Animal animal = animalOpt.get();
            if (animal.getSexo() != sexoOpt.get()) {
                pasaFiltro = false;
            }
        }

        if (pasaFiltro && tamanoOpt.isPresent()) {
            Animal animal = animalOpt.get();
            if (animal.getTamano() != tamanoOpt.get()) {
                pasaFiltro = false;
            }
        }

        if (pasaFiltro && edadOpt.isPresent()) {
            Animal animal = animalOpt.get();
            boolean cumpleEdad = evaluarFiltroEdad(ficha, animal, edadOpt.get());
            if (!cumpleEdad) {
                pasaFiltro = false;
            }
        }

        if (pasaFiltro && urgente) {
            if (!ficha.isUrgente()) {
                pasaFiltro = false;
            }
        }

        return pasaFiltro;
    }

    private boolean tieneValorInvalido(String valorCrudo, Optional<?> valorParseado) {

        boolean invalido = false;

        if (valorCrudo != null && !valorCrudo.isBlank() && valorParseado.isEmpty()) {
            invalido = true;
        }

        return invalido;
    }

    private Optional<CategoriaEdadEnum> parsearCategoriaEdad(String valor) {

        Optional<CategoriaEdadEnum> resultado = Optional.empty();

        if (valor != null && !valor.isBlank()) {
            try {
                CategoriaEdadEnum categoria = CategoriaEdadEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                resultado = Optional.of(categoria);
            } catch (IllegalArgumentException ex) {
                resultado = Optional.empty();
            }
        }

        return resultado;
    }

    private Optional<TamanoAnimalEnum> parsearTamanoAnimal(String valor) {

        Optional<TamanoAnimalEnum> resultado = Optional.empty();

        if (valor != null && !valor.isBlank()) {
            try {
                TamanoAnimalEnum tamano = TamanoAnimalEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                resultado = Optional.of(tamano);
            } catch (IllegalArgumentException ex) {
                resultado = Optional.empty();
            }
        }

        return resultado;
    }

    private Optional<SexoAnimalEnum> parsearSexoAnimal(String valor) {

        Optional<SexoAnimalEnum> resultado = Optional.empty();

        if (valor != null && !valor.isBlank()) {
            try {
                SexoAnimalEnum sexo = SexoAnimalEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
                resultado = Optional.of(sexo);
            } catch (IllegalArgumentException ex) {
                resultado = Optional.empty();
            }
        }

        return resultado;
    }
}