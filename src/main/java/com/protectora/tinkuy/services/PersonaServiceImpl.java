package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.mappers.PersonaMapper;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final FichaPersonaRepository fichaPersonaRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final DocumentoAcogidaRepository documentoAcogidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PersonaMapper personaMapper;

    @Override
    public DetallePersonaAdminDto obtenerDetalleAdmin(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la persona no puede ser nulo.");
        }

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la persona con id " + id));

        FichaPersona ficha = obtenerFichaPorPersonaId(persona.getId());
        Usuario usuarioAsociado = usuarioRepository.findByPersona_Id(persona.getId()).orElse(null);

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
            fichaEncontrada = fichaPersonaRepository.findById(personaId).orElse(null);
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
                List<CustodiaAnimal> ordenadas = new ArrayList<>(custodias);
                ordenadas.sort((a, b) -> compararVinculaciones(a.getFechaFin(), a.getFechaInicio(), b.getFechaFin(), b.getFechaInicio()));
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
                        dto.setActual(custodia.getFechaFin() == null);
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
                List<EstanciaAnimal> ordenadas = new ArrayList<>(estancias);
                ordenadas.sort((a, b) -> compararVinculaciones(a.getFechaFin(), a.getFechaInicio(), b.getFechaFin(), b.getFechaInicio()));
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
                        dto.setActual(estancia.getFechaFin() == null);
                        resultado.add(dto);
                    }
                }
            }
        }
        return resultado;
    }

    private int compararVinculaciones(
            java.time.LocalDateTime fechaFinA,
            java.time.LocalDateTime fechaInicioA,
            java.time.LocalDateTime fechaFinB,
            java.time.LocalDateTime fechaInicioB
    ) {
        boolean vigenteA = fechaFinA == null;
        boolean vigenteB = fechaFinB == null;
        if (vigenteA != vigenteB) {
            return vigenteA ? -1 : 1;
        }
        if (fechaInicioA == null && fechaInicioB == null) {
            return 0;
        }
        if (fechaInicioA == null) {
            return 1;
        }
        if (fechaInicioB == null) {
            return -1;
        }
        return fechaInicioB.compareTo(fechaInicioA);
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
                        totalAdoptantesActivos++;
                    }
                    if (antiguo) {
                        totalAntiguosAdoptantes++;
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
                        totalAcogidaActivos++;
                    }
                    if (antiguo) {
                        totalAntiguosAcogedores++;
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
        return listarPersonasParaTabla(filtrosDto);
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
        return persona.getId() != null
                && persona.getFechaBaja() == null
                && idsAdoptantesActivos != null
                && idsAdoptantesActivos.contains(persona.getId());
    }

    private boolean determinarSiEsAdoptanteBase(
            Persona persona,
            Set<Long> idsAdoptantes,
            Set<Long> idsAdoptantesFinalizadas,
            boolean esAdoptanteActivo
    ) {
        Long id = persona.getId();
        if (id == null || idsAdoptantes == null || !idsAdoptantes.contains(id)) {
            return false;
        }
        boolean tieneFinalizadas = idsAdoptantesFinalizadas != null && idsAdoptantesFinalizadas.contains(id);
        return tieneFinalizadas || !esAdoptanteActivo;
    }

    private boolean determinarSiEsPersonaAcogidaActiva(Persona persona, Set<Long> idsPersonaAcogidaActiva) {
        return persona.getId() != null
                && persona.getFechaBaja() == null
                && idsPersonaAcogidaActiva != null
                && idsPersonaAcogidaActiva.contains(persona.getId());
    }

    private boolean determinarSiEsPersonaAcogidaBase(
            Persona persona,
            Set<Long> idsPersonaAcogida,
            Set<Long> idsPersonaAcogidaFinalizada,
            boolean esPersonaAcogidaActiva
    ) {
        Long id = persona.getId();
        if (id == null || idsPersonaAcogida == null || !idsPersonaAcogida.contains(id)) {
            return false;
        }
        boolean tieneFinalizadas = idsPersonaAcogidaFinalizada != null && idsPersonaAcogidaFinalizada.contains(id);
        return tieneFinalizadas || !esPersonaAcogidaActiva;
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
