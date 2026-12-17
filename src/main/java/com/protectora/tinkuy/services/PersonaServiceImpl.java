package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.PersonaMapper;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final FichaPersonaRepository fichaPersonaRepository;
    private final PaisRepository paisRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final DocumentoAcogidaRepository documentoAcogidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudRepository solicitudRepository;
    private final PersonaMapper personaMapper;

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la persona no puede ser nulo.");
        }

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la persona con id " + id));

        if (persona.getFechaBaja() != null) {
            throw new ValidacionException("La persona ya se encuentra dada de baja.");
        }

        List<CustodiaAnimal> custodias = custodiaAnimalRepository.findByPersonaId(id);
        if (custodias != null) {
            for (CustodiaAnimal custodia : custodias) {
                if (custodia != null && custodia.getFechaFin() == null) {
                    throw new ValidacionException("No se puede dar de baja a la persona porque tiene custodias activas.");
                }
            }
        }

        for (TipoEstanciaEnum tipo : TipoEstanciaEnum.values()) {
            List<EstanciaAnimal> estanciasPorTipo = estanciaAnimalRepository.findByPersonaIdAndTipoEstancia(id, tipo);
            if (estanciasPorTipo != null) {
                for (EstanciaAnimal estancia : estanciasPorTipo) {
                    if (estancia != null && estancia.getFechaFin() == null) {
                        throw new ValidacionException("No se puede dar de baja a la persona porque tiene estancias activas.");
                    }
                }
            }
        }

        LocalDateTime ahora = LocalDateTime.now();
        persona.setFechaBaja(ahora);
        persona.setFechaActualizacion(ahora);
        personaRepository.save(persona);

        Optional<Usuario> usuarioOpt = usuarioRepository.findByPersona_Id(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(false);
            usuario.setFechaBaja(ahora);
            usuario.setFechaActualizacion(ahora);
            usuarioRepository.save(usuario);
        }

        List<Solicitud> solicitudes = solicitudRepository.findByPersona_Id(id);
        if (solicitudes != null) {
            String motivoBaja = "Cancelada por baja de la persona";
            for (Solicitud solicitud : solicitudes) {
                if (solicitud != null && esSolicitudAbiertaOAprobada(solicitud.getEstadoSolicitud())) {
                    solicitud.setEstadoSolicitud(EstadoSolicitudEnum.CANCELADA);
                    solicitud.setFechaCancelacion(ahora);
                    solicitud.setFechaResolucion(ahora);
                    solicitud.setFechaActualizacion(ahora);
                    solicitud.setMotivoCancelacion(motivoBaja);
                    solicitudRepository.save(solicitud);
                }
            }
        }
    }

    private boolean esSolicitudAbiertaOAprobada(EstadoSolicitudEnum estado) {
        boolean abiertaOAprobada = false;
        if (estado != null) {
            if (estado == EstadoSolicitudEnum.PENDIENTE
                    || estado == EstadoSolicitudEnum.ESPERANDO_CUESTIONARIO
                    || estado == EstadoSolicitudEnum.ESPERANDO_REVISION
                    || estado == EstadoSolicitudEnum.EN_TRAMITE
                    || estado == EstadoSolicitudEnum.APROBADA) {
                abiertaOAprobada = true;
            }
        }
        return abiertaOAprobada;
    }

    @Override
    public PersonaEdicionDto obtenerDtoEdicion(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la persona no puede ser nulo");
        }

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la persona con id " + id));

        FichaPersona ficha = obtenerFichaPorPersonaId(persona.getId());
        return personaMapper.toEdicionDto(persona, ficha);
    }

    @Override
    @Transactional
    public void editarPersona(Long id, PersonaEdicionDto dto) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la persona no puede ser nulo");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de edición son obligatorios");
        }

        String prefijoNormalizado = normalizarTextoOpcional(dto.getPrefijoPais());
        String telefonoNormalizado = normalizarTextoOpcional(dto.getTelefono());

        if (prefijoNormalizado != null && telefonoNormalizado == null) {
            throw new ValidacionException("telefono", "El teléfono es obligatorio");
        }
        if (telefonoNormalizado != null && prefijoNormalizado == null) {
            throw new ValidacionException("prefijoPais", "El prefijo es obligatorio");
        }

        if (dto.getFechaNacimiento() != null && dto.getFechaNacimiento().isAfter(LocalDate.now().minusYears(18))) {
            throw new ValidacionException("fechaNacimiento", "La persona debe ser mayor de 18 años");
        }

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la persona con id " + id));

        validarDuplicadosEdicion(id, dto);

        LocalDateTime ahora = LocalDateTime.now();
        personaMapper.actualizarPersonaDesdeEdicion(dto, persona);
        persona.setFechaActualizacion(ahora);
        personaRepository.save(persona);

        FichaPersona ficha = obtenerFichaPorPersonaId(persona.getId());
        if (ficha == null) {
            ficha = new FichaPersona();
            ficha.setPersona(persona);
        }
        personaMapper.actualizarFichaDesdeEdicion(dto, ficha);

        if (dto.getPaisId() != null) {
            Pais pais = paisRepository.findById(dto.getPaisId())
                    .orElseThrow(() -> new ValidacionException("paisId", "El país seleccionado no existe."));
            ficha.setPais(pais);
        }

        fichaPersonaRepository.save(ficha);
    }

    private void validarDuplicadosEdicion(Long personaId, PersonaEdicionDto dto) {
        String emailNormalizado = normalizarTextoOpcional(dto.getEmail());
        if (emailNormalizado != null) {
            emailNormalizado = emailNormalizado.toLowerCase(Locale.ROOT);
            if (personaRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, personaId)) {
                throw new ValidacionException("email", "Ya existe una persona registrada con este correo electrónico");
            }
        }

        String numeroDocNormalizado = normalizarTextoOpcional(dto.getNumeroDocumentoIdentidad());
        if (dto.getTipoDocumentoIdentidad() != null && numeroDocNormalizado != null) {
            numeroDocNormalizado = numeroDocNormalizado.toUpperCase(Locale.ROOT);
            if (fichaPersonaRepository.existsByTipoDocumentoIdentidadAndNumeroDocumentoIdentidadAndPersona_IdNot(
                    dto.getTipoDocumentoIdentidad(),
                    numeroDocNormalizado,
                    personaId
            )) {
                throw new ValidacionException("numeroDocumentoIdentidad", "Ya existe una persona registrada con documento");
            }
        }
    }

    private String normalizarTextoOpcional(String valor) {
        String resultado = null;
        if (valor != null && !valor.isBlank()) {
            resultado = valor.trim();
        }
        return resultado;
    }

    @Override
    public DetallePersonaAdminDto obtenerDetalleAdmin(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la persona no puede ser nulo");
        }

        Optional<Persona> personaOpt = personaRepository.findById(id);
        if (personaOpt.isEmpty()) {
            throw new IllegalArgumentException("No se ha encontrado la persona con id " + id);
        }
        Persona persona = personaOpt.get();

        FichaPersona ficha = obtenerFichaPorPersonaId(persona.getId());

        Usuario usuarioAsociado = null;
        Optional<Usuario> usuarioOpt = usuarioRepository.findByPersona_Id(persona.getId());
        if (usuarioOpt.isPresent()) {
            usuarioAsociado = usuarioOpt.get();
        }

        Set<Long> idsAdoptantes = custodiaAnimalRepository.findPersonaIdsAdoptantes();
        Set<Long> idsAdoptantesActivos = custodiaAnimalRepository.findPersonaIdsAdoptantesActivos();
        Set<Long> idsAdoptantesFinalizadas = custodiaAnimalRepository.findPersonaIdsAdoptantesConFinalizadas();

        Set<Long> idsAcogida = estanciaAnimalRepository.findPersonaIdsPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsAcogidaActivos = estanciaAnimalRepository.findPersonaIdsActivosPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsAcogidaFinalizadas = estanciaAnimalRepository.findPersonaIdsConEstanciaFinalizadaPorTipo(TipoEstanciaEnum.ACOGIDA);

        boolean esAdoptanteActivo = determinarSiEsAdoptanteActivo(persona, idsAdoptantesActivos);
        boolean esAdoptante = determinarSiEsAdoptanteBase(
                persona,
                idsAdoptantes,
                idsAdoptantesFinalizadas,
                esAdoptanteActivo
        );
        boolean esPersonaAcogidaActiva = determinarSiEsPersonaAcogidaActiva(persona, idsAcogidaActivos);
        boolean esPersonaAcogida = determinarSiEsPersonaAcogidaBase(
                persona,
                idsAcogida,
                idsAcogidaFinalizadas,
                esPersonaAcogidaActiva
        );

        List<HistorialCustodiaDto> historialCustodias = construirHistorialCustodias(persona.getId());
        List<HistorialEstanciaDto> historialAcogidas = construirHistorialAcogidas(persona.getId());

        List<DocumentoAdopcionDto> documentosAdopcion = obtenerDocumentosAdopcionPersona(persona.getId());
        List<DocumentoAcogidaDto> documentosAcogida = obtenerDocumentosAcogidaPersona(persona.getId());

        DetallePersonaAdminDto detalle = personaMapper.toDetalleDto(
                persona,
                ficha,
                usuarioAsociado,
                esAdoptante,
                esAdoptanteActivo,
                esPersonaAcogida,
                esPersonaAcogidaActiva,
                historialCustodias,
                historialAcogidas,
                documentosAdopcion,
                documentosAcogida
        );
        return detalle;
    }

    private List<DocumentoAdopcionDto> obtenerDocumentosAdopcionPersona(Long personaId) {
        List<DocumentoAdopcionDto> resultado = new ArrayList<>();
        if (personaId != null) {
            List<DocumentoAdopcion> documentos = documentoAdopcionRepository.obtenerDocumentosPorPersonaId(personaId);
            if (documentos != null) {
                for (DocumentoAdopcion doc : documentos) {
                    if (doc != null) {
                        DocumentoAdopcionDto dto = new DocumentoAdopcionDto();
                        dto.setId(doc.getId());
                        dto.setFechaFirma(doc.getFechaFirma());
                        dto.setFechaLimiteEsterilizacion(doc.getFechaLimiteEsterilizacion());
                        dto.setFechaEsterilizacionAcreditada(doc.getFechaEsterilizacionAcreditada());
                        dto.setUrlArchivo(doc.getUrlArchivo());
                        dto.setFechaAnulacion(doc.getFechaAnulacion());
                        dto.setFechaResolucion(doc.getFechaResolucion());
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private List<DocumentoAcogidaDto> obtenerDocumentosAcogidaPersona(Long personaId) {
        List<DocumentoAcogidaDto> resultado = new ArrayList<>();
        if (personaId != null) {
            List<DocumentoAcogida> documentos = documentoAcogidaRepository.obtenerDocumentosPorPersonaId(personaId);
            if (documentos != null) {
                for (DocumentoAcogida doc : documentos) {
                    if (doc != null) {
                        DocumentoAcogidaDto dto = new DocumentoAcogidaDto();
                        dto.setId(doc.getId());
                        if (doc.getTipoDocumentoAcogida() != null) {
                            dto.setTipoDocumentoAcogida(doc.getTipoDocumentoAcogida().name());
                        }
                        dto.setFechaFirma(doc.getFechaFirma());
                        dto.setFechaFinPrevista(doc.getFechaFinPrevista());
                        dto.setUrlArchivo(doc.getUrlArchivo());
                        dto.setFechaAnulacion(doc.getFechaAnulacion());
                        dto.setFechaResolucion(doc.getFechaResolucion());
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private FichaPersona obtenerFichaPorPersonaId(Long personaId) {
        FichaPersona fichaEncontrada = null;
        if (personaId != null) {
            Optional<FichaPersona> fichaOpt = fichaPersonaRepository.findById(personaId);
            if (fichaOpt.isPresent()) {
                fichaEncontrada = fichaOpt.get();
            }
            if (fichaEncontrada == null) {
                List<FichaPersona> fichas = fichaPersonaRepository.findAll();
                Map<Long, FichaPersona> mapa = indexarFichasPorPersonaId(fichas);
                fichaEncontrada = mapa.get(personaId);
            }
        }
        return fichaEncontrada;
    }

    private List<HistorialCustodiaDto> construirHistorialCustodias(Long personaId) {
        List<HistorialCustodiaDto> resultado = new ArrayList<>();
        if (personaId != null) {
            List<CustodiaAnimal> custodias = custodiaAnimalRepository.findByPersonaId(personaId);
            if (custodias != null) {
                List<CustodiaAnimal> ordenadas = new ArrayList<>();
                for (CustodiaAnimal item : custodias) {
                    ordenadas.add(item);
                }
                ordenadas.sort(new Comparator<CustodiaAnimal>() {
                    @Override
                    public int compare(CustodiaAnimal a, CustodiaAnimal b) {
                        int comparacion = compararVinculaciones(a.getFechaFin(), a.getFechaInicio(), b.getFechaFin(), b.getFechaInicio());
                        return comparacion;
                    }
                });
                for (CustodiaAnimal custodia : ordenadas) {
                    if (custodia != null) {
                        HistorialCustodiaDto dto = new HistorialCustodiaDto();
                        Animal animal = custodia.getAnimal();
                        String nombreAnimal = obtenerNombreAnimal(animal);
                        dto.setNombreResponsable(nombreAnimal);
                        dto.setNombreAnimal(nombreAnimal);
                        if (animal != null) {
                            dto.setAnimalId(animal.getId());
                        }
                        dto.setFechaInicio(custodia.getFechaInicio());
                        dto.setFechaFin(custodia.getFechaFin());
                        dto.setMotivoFin(custodia.getMotivoFin());
                        dto.setObservaciones(custodia.getObservaciones());
                        boolean esActual = false;
                        if (custodia.getFechaFin() == null) {
                            esActual = true;
                        }
                        dto.setActual(esActual);
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private List<HistorialEstanciaDto> construirHistorialAcogidas(Long personaId) {
        List<HistorialEstanciaDto> resultado = new ArrayList<>();
        if (personaId != null) {
            List<EstanciaAnimal> estancias = estanciaAnimalRepository.findByPersonaIdAndTipoEstancia(
                    personaId,
                    TipoEstanciaEnum.ACOGIDA
            );
            if (estancias != null) {
                List<EstanciaAnimal> ordenadas = new ArrayList<>();
                for (EstanciaAnimal item : estancias) {
                    ordenadas.add(item);
                }
                ordenadas.sort(new Comparator<EstanciaAnimal>() {
                    @Override
                    public int compare(EstanciaAnimal a, EstanciaAnimal b) {
                        int comparacion = compararVinculaciones(a.getFechaFin(), a.getFechaInicio(), b.getFechaFin(), b.getFechaInicio());
                        return comparacion;
                    }
                });
                for (EstanciaAnimal estancia : ordenadas) {
                    if (estancia != null) {
                        HistorialEstanciaDto dto = new HistorialEstanciaDto();
                        Animal animal = estancia.getAnimal();
                        if (animal != null) {
                            dto.setAnimalId(animal.getId());
                            dto.setNombreAnimal(obtenerNombreAnimal(animal));
                        }
                        dto.setTipoEstancia(estancia.getTipoEstancia());
                        dto.setFechaInicio(estancia.getFechaInicio());
                        dto.setFechaFin(estancia.getFechaFin());
                        dto.setMotivoFin(estancia.getMotivoFin());
                        dto.setObservaciones(estancia.getObservaciones());
                        boolean esActual = false;
                        if (estancia.getFechaFin() == null) {
                            esActual = true;
                        }
                        dto.setActual(esActual);
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private int compararVinculaciones(
            LocalDateTime fechaFinA,
            LocalDateTime fechaInicioA,
            LocalDateTime fechaFinB,
            LocalDateTime fechaInicioB
    ) {
        int resultadoComparacion = 0;
        boolean vigenteA = false;
        if (fechaFinA == null) {
            vigenteA = true;
        }
        boolean vigenteB = false;
        if (fechaFinB == null) {
            vigenteB = true;
        }

        if (vigenteA != vigenteB) {
            if (vigenteA) {
                resultadoComparacion = -1;
            } else {
                resultadoComparacion = 1;
            }
        } else if (fechaInicioA == null && fechaInicioB == null) {
            resultadoComparacion = 0;
        } else if (fechaInicioA == null) {
            resultadoComparacion = 1;
        } else if (fechaInicioB == null) {
            resultadoComparacion = -1;
        } else {
            resultadoComparacion = fechaInicioB.compareTo(fechaInicioA);
        }

        return resultadoComparacion;
    }

    private String obtenerNombreAnimal(Animal animal) {
        String nombre = null;
        if (animal != null && animal.getNombre() != null && !animal.getNombre().isBlank()) {
            nombre = animal.getNombre().trim();
        }
        return nombre;
    }

    @Override
    public EstadisticasPersonasAdminDto obtenerEstadisticasAdmin() {
        List<Persona> personas = personaRepository.findAll();
        Set<Long> idsPersonasVigentes = new HashSet<>();

        if (personas != null) {
            for (Persona persona : personas) {
                if (persona != null && persona.getId() != null && persona.getFechaBaja() == null) {
                    idsPersonasVigentes.add(persona.getId());
                }
            }
        }

        Set<Long> idsAdoptantes = custodiaAnimalRepository.findPersonaIdsAdoptantes();
        Set<Long> idsAdoptantesActivos = custodiaAnimalRepository.findPersonaIdsAdoptantesActivos();
        Set<Long> idsAdoptantesFinalizadas = custodiaAnimalRepository.findPersonaIdsAdoptantesConFinalizadas();

        Set<Long> idsAcogida = estanciaAnimalRepository.findPersonaIdsPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsAcogidaActivos = estanciaAnimalRepository.findPersonaIdsActivosPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsAcogidaFinalizadas = estanciaAnimalRepository.findPersonaIdsConEstanciaFinalizadaPorTipo(TipoEstanciaEnum.ACOGIDA);

        long totalAntiguosAdoptantes = 0;
        long totalAdoptantesActivos = 0;
        if (personas != null) {
            for (Persona persona : personas) {
                if (persona != null && persona.getId() != null && persona.getFechaBaja() == null) {
                    boolean activo = determinarSiEsAdoptanteActivo(persona, idsAdoptantesActivos);
                    boolean antiguo = determinarSiEsAdoptanteBase(persona, idsAdoptantes, idsAdoptantesFinalizadas, activo);
                    if (activo) {
                        totalAdoptantesActivos = totalAdoptantesActivos + 1;
                    }
                    if (antiguo) {
                        totalAntiguosAdoptantes = totalAntiguosAdoptantes + 1;
                    }
                }
            }
        }

        long totalAntiguosAcogedores = 0;
        long totalAcogidaActivos = 0;
        if (personas != null) {
            for (Persona persona : personas) {
                if (persona != null && persona.getId() != null && persona.getFechaBaja() == null) {
                    boolean activo = determinarSiEsPersonaAcogidaActiva(persona, idsAcogidaActivos);
                    boolean antiguo = determinarSiEsPersonaAcogidaBase(persona, idsAcogida, idsAcogidaFinalizadas, activo);
                    if (activo) {
                        totalAcogidaActivos = totalAcogidaActivos + 1;
                    }
                    if (antiguo) {
                        totalAntiguosAcogedores = totalAntiguosAcogedores + 1;
                    }
                }
            }
        }

        EstadisticasPersonasAdminDto estadisticas = new EstadisticasPersonasAdminDto();
        estadisticas.setTotalAdoptantes(totalAntiguosAdoptantes);
        estadisticas.setTotalAdoptantesActivos(totalAdoptantesActivos);
        estadisticas.setTotalAcogida(totalAntiguosAcogedores);
        estadisticas.setTotalAcogidaActivos(totalAcogidaActivos);
        return estadisticas;
    }

    @Override
    public List<ListadoPersonasDto> obtenerResultadoFiltrosAdmin(FiltrosPersonaAdminDto filtrosDto) {
        List<ListadoPersonasDto> resultado = listarPersonasParaTabla(filtrosDto);
        return resultado;
    }

    @Override
    public List<ListadoPersonasDto> listarPersonasParaTabla(FiltrosPersonaAdminDto filtro) {
        List<Persona> personas = personaRepository.findAll();
        List<FichaPersona> fichas = fichaPersonaRepository.findAll();
        Map<Long, FichaPersona> fichasPorPersonaId = indexarFichasPorPersonaId(fichas);
        List<ListadoPersonasDto> resultado = new ArrayList<>();
        String estadoNormalizado = normalizarEstado(filtro);
        Boolean consentimientoRgpd = obtenerConsentimientoRgpd(filtro);
        String vinculacionNormalizada = normalizarVinculacion(filtro);

        Set<Long> idsAdoptantes = custodiaAnimalRepository.findPersonaIdsAdoptantes();
        Set<Long> idsAdoptantesActivos = custodiaAnimalRepository.findPersonaIdsAdoptantesActivos();
        Set<Long> idsAdoptantesFinalizadas = custodiaAnimalRepository.findPersonaIdsAdoptantesConFinalizadas();
        Set<Long> idsPersonaAcogida = estanciaAnimalRepository.findPersonaIdsPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsPersonaAcogidaActiva = estanciaAnimalRepository.findPersonaIdsActivosPorTipoEstancia(TipoEstanciaEnum.ACOGIDA);
        Set<Long> idsPersonaAcogidaFinalizada = estanciaAnimalRepository.findPersonaIdsConEstanciaFinalizadaPorTipo(TipoEstanciaEnum.ACOGIDA);

        if (personas != null) {
            for (Persona persona : personas) {
                if (persona != null) {
                    FichaPersona ficha = fichasPorPersonaId.get(persona.getId());
                    boolean esAdoptanteActivo = determinarSiEsAdoptanteActivo(persona, idsAdoptantesActivos);
                    boolean esAdoptante = determinarSiEsAdoptanteBase(
                            persona,
                            idsAdoptantes,
                            idsAdoptantesFinalizadas,
                            esAdoptanteActivo
                    );
                    boolean esPersonaAcogidaActiva = determinarSiEsPersonaAcogidaActiva(persona, idsPersonaAcogidaActiva);
                    boolean esPersonaAcogida = determinarSiEsPersonaAcogidaBase(
                            persona,
                            idsPersonaAcogida,
                            idsPersonaAcogidaFinalizada,
                            esPersonaAcogidaActiva
                    );

                    if (pasaFiltros(
                            persona,
                            estadoNormalizado,
                            consentimientoRgpd,
                            vinculacionNormalizada,
                            esAdoptante,
                            esAdoptanteActivo,
                            esPersonaAcogida,
                            esPersonaAcogidaActiva
                    )) {
                        ListadoPersonasDto dto = personaMapper.toDto(
                                persona,
                                ficha,
                                esAdoptante,
                                esAdoptanteActivo,
                                esPersonaAcogida,
                                esPersonaAcogidaActiva
                        );
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private Map<Long, FichaPersona> indexarFichasPorPersonaId(List<FichaPersona> fichas) {
        Map<Long, FichaPersona> mapaFichas = new HashMap<>();
        if (fichas != null) {
            for (FichaPersona ficha : fichas) {
                if (ficha != null) {
                    Long personaId = ficha.getId();
                    if (personaId == null && ficha.getPersona() != null) {
                        personaId = ficha.getPersona().getId();
                    }
                    if (personaId != null && !mapaFichas.containsKey(personaId)) {
                        mapaFichas.put(personaId, ficha);
                    }
                }
            }
        }
        return mapaFichas;
    }

    private boolean determinarSiEsAdoptanteActivo(Persona persona, Set<Long> idsAdoptantesActivos) {
        boolean activo = false;
        if (persona.getId() != null
                && persona.getFechaBaja() == null
                && idsAdoptantesActivos != null
                && idsAdoptantesActivos.contains(persona.getId())) {
            activo = true;
        }
        return activo;
    }

    private boolean determinarSiEsAdoptanteBase(
            Persona persona,
            Set<Long> idsAdoptantes,
            Set<Long> idsAdoptantesFinalizadas,
            boolean esAdoptanteActivo
    ) {
        boolean base = false;
        Long id = persona.getId();
        if (id != null && idsAdoptantes != null && idsAdoptantes.contains(id)) {
            boolean tieneFinalizadas = false;
            if (idsAdoptantesFinalizadas != null && idsAdoptantesFinalizadas.contains(id)) {
                tieneFinalizadas = true;
            }
            if (tieneFinalizadas || !esAdoptanteActivo) {
                base = true;
            }
        }
        return base;
    }

    private boolean determinarSiEsPersonaAcogidaActiva(Persona persona, Set<Long> idsPersonaAcogidaActiva) {
        boolean activa = false;
        if (persona.getId() != null
                && persona.getFechaBaja() == null
                && idsPersonaAcogidaActiva != null
                && idsPersonaAcogidaActiva.contains(persona.getId())) {
            activa = true;
        }
        return activa;
    }

    private boolean determinarSiEsPersonaAcogidaBase(
            Persona persona,
            Set<Long> idsPersonaAcogida,
            Set<Long> idsPersonaAcogidaFinalizada,
            boolean esPersonaAcogidaActiva
    ) {
        boolean base = false;
        Long id = persona.getId();
        if (id != null && idsPersonaAcogida != null && idsPersonaAcogida.contains(id)) {
            boolean tieneFinalizadas = false;
            if (idsPersonaAcogidaFinalizada != null && idsPersonaAcogidaFinalizada.contains(id)) {
                tieneFinalizadas = true;
            }
            if (tieneFinalizadas || !esPersonaAcogidaActiva) {
                base = true;
            }
        }
        return base;
    }

    private String normalizarEstado(FiltrosPersonaAdminDto filtro) {
        String estado = "";
        if (filtro != null && filtro.getEstado() != null) {
            estado = filtro.getEstado().trim();
        }
        return estado;
    }

    private Boolean obtenerConsentimientoRgpd(FiltrosPersonaAdminDto filtro) {
        Boolean consentimiento = null;
        if (filtro != null) {
            consentimiento = filtro.getConsentimientoRgpd();
        }
        return consentimiento;
    }

    private String normalizarVinculacion(FiltrosPersonaAdminDto filtro) {
        String vinculacion = "";
        if (filtro != null && filtro.getVinculacion() != null) {
            vinculacion = filtro.getVinculacion().trim();
        }
        return vinculacion;
    }

    private boolean pasaFiltros(
            Persona persona,
            String estado,
            Boolean consentimientoRgpd,
            String vinculacion,
            boolean esAdoptante,
            boolean esAdoptanteActivo,
            boolean esPersonaAcogida,
            boolean esPersonaAcogidaActiva
    ) {
        boolean pasa = true;
        if (estado != null && !estado.isBlank()) {
            if ("VIGENTE".equalsIgnoreCase(estado)) {
                if (persona.getFechaBaja() != null) {
                    pasa = false;
                }
            } else if ("DADO_DE_BAJA".equalsIgnoreCase(estado)) {
                if (persona.getFechaBaja() == null) {
                    pasa = false;
                }
            }
        }
        if (pasa && consentimientoRgpd != null) {
            if (Boolean.TRUE.equals(consentimientoRgpd)) {
                if (persona.getFechaConsentimientoRgpd() == null) {
                    pasa = false;
                }
            } else {
                if (persona.getFechaConsentimientoRgpd() != null) {
                    pasa = false;
                }
            }
        }
        if (pasa && vinculacion != null && !vinculacion.isBlank()) {
            if ("ADOPTANTE".equalsIgnoreCase(vinculacion)) {
                if (!esAdoptante) {
                    pasa = false;
                }
            } else if ("ADOPTANTE_ACTIVO".equalsIgnoreCase(vinculacion)) {
                if (!esAdoptanteActivo) {
                    pasa = false;
                }
            } else if ("ACOGIDA".equalsIgnoreCase(vinculacion)) {
                if (!esPersonaAcogida) {
                    pasa = false;
                }
            } else if ("ACOGIDA_ACTIVO".equalsIgnoreCase(vinculacion)) {
                if (!esPersonaAcogidaActiva) {
                    pasa = false;
                }
            }
        }
        return pasa;
    }
}