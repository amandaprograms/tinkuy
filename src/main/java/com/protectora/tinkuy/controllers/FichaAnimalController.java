package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.services.*;
import com.protectora.tinkuy.web.DescargaRespuestaHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RequiredArgsConstructor
@Controller
public class FichaAnimalController {

    private static final String RUTA_ADMIN = "/animal";
    private static final String RUTA_USER = "/animales";
    private static final String RUTA_VISTA = "animales/";
    private static final String VISTA_LISTADO = RUTA_VISTA + "animalListadoAdminView";
    private static final String VISTA_DETALLE = RUTA_VISTA + "animalDetalleAdminView";
    private static final String VISTA_NUEVO_EDITAR = RUTA_VISTA + "animalNuevoEditarAdminView";
    private static final String REDIRECT_LISTADO = "redirect:/animal/";
    private static final String VISTA_LISTADO_USER = RUTA_VISTA + "animalListadoUserView";
    private static final String VISTA_DETALLE_USER = RUTA_VISTA + "animalDetalleUserView";
    private static final String SECCION_USUARIO = "inicio";
    private static final String SECCION_ADMIN = "animales";

    private final FichaAnimalService fichaAnimalService;
    private final AnimalService animalService;
    private final AnimalCompletoService animalCompletoService;
    private final EspecieService especieService;
    private final RazaService razaService;
    private final EstanciaAnimalService estanciaAnimalService;
    private final CustodiaAnimalService custodiaAnimalService;
    private final DocumentoAdopcionService documentoAdopcionService;
    private final DocumentoAcogidaService documentoAcogidaService;
    private final ImagenAnimalService imagenAnimalService;
    private final ArchivosService archivosService;
    private final AnimalMapper animalMapper;
    private final DescargaRespuestaHelper descargaRespuestaHelper;
    private final SolicitudAnimalService solicitudAnimalService;

    @GetMapping({RUTA_USER, "/"})
    public String showListadoAnimalUser(Model model) {
        List<FichaAnimal> animalesDisponibles = fichaAnimalService.obtenerAnimalesDisponiblesParaAdopcion();
        FiltrosAnimalesUserDto filtrosVaciosDto = new FiltrosAnimalesUserDto();
        String vista = renderizarListadoUser(model, animalesDisponibles, filtrosVaciosDto);
        return vista;
    }

    @GetMapping(RUTA_USER + "/filtros")
    public String procesarFiltrosUser(@ModelAttribute("animalesFiltroDto") FiltrosAnimalesUserDto filtrosDto, Model model) {
        List<FichaAnimal> animalesFiltrados = fichaAnimalService.obtenerResultadoFiltrosUser(filtrosDto);
        String vista = renderizarListadoUser(model, animalesFiltrados, filtrosDto);
        return vista;
    }

    private String renderizarListadoUser(Model model, List<FichaAnimal> fichas, FiltrosAnimalesUserDto filtrosDto) {
        Set<Long> animalesIds = obtenerIdsAnimales(fichas);
        List<ImagenAnimal> imagenesAnimal = animalService.obtenerImagenesPrincipalesPorAnimalIds(animalesIds);
        List<ListadoAnimalesUserDto> animalesDto = animalMapper.toListadoUserDtoList(fichas, imagenesAnimal);

        model.addAttribute("seccionActiva", SECCION_USUARIO);
        model.addAttribute("animalesDto", animalesDto);
        model.addAttribute("animalesFiltroDto", filtrosDto);
        model.addAttribute("especies", especieService.obtenerTodos());
        model.addAttribute("edades", CategoriaEdadEnum.values());
        model.addAttribute("tamanos", TamanoAnimalEnum.values());
        model.addAttribute("sexos", SexoAnimalEnum.values());

        return VISTA_LISTADO_USER;
    }

    @GetMapping(RUTA_USER + "/detalle/{id}")
    public String verDetalleAnimalUsuario(@PathVariable Long id, Model model) {
        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        Long animalId = extraerAnimalId(ficha);
        List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPorAnimalId(animalId);
        DetalleAnimalUserDto detalleDto = animalMapper.toDetalleUserDto(ficha, imagenes);

        model.addAttribute("seccionActiva", SECCION_USUARIO);
        model.addAttribute("animal", detalleDto);

        return VISTA_DETALLE_USER;
    }

    @GetMapping(RUTA_ADMIN + "/")
    public String showListadoAnimalAdminConFiltros(Model model) {
        FiltrosAnimalesAdminDto filtrosInicialesDto = new FiltrosAnimalesAdminDto();
        filtrosInicialesDto.setEstado("Activo");

        List<FichaAnimal> animalesFiltrados = obtenerAnimalesConFichaFiltrados(filtrosInicialesDto);
        String vista = renderizarListado(model, animalesFiltrados, filtrosInicialesDto);
        return vista;
    }

    @GetMapping(RUTA_ADMIN + "/sinfiltros")
    public String showListadoAnimalAdminSinFiltros(Model model) {
        List<FichaAnimal> animalesConFicha = fichaAnimalService.obtenerAnimalesConFicha();
        FiltrosAnimalesAdminDto filtrosVaciosDto = new FiltrosAnimalesAdminDto();
        String vista = renderizarListado(model, animalesConFicha, filtrosVaciosDto);
        return vista;
    }

    @GetMapping(RUTA_ADMIN + "/filtros")
    public String procesarFiltros(@ModelAttribute("animalesFiltroDto") FiltrosAnimalesAdminDto animalesFiltradosDto, Model model) {
        List<FichaAnimal> animalesFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltradosDto);
        String vista = renderizarListado(model, animalesFiltrados, animalesFiltradosDto);
        return vista;
    }

    @GetMapping(RUTA_ADMIN + "/{id}")
    public String showFichaAnimal(@PathVariable Long id, Model model) {
        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);
        Long animalId = extraerAnimalId(ficha);

        List<ImagenAnimal> imagenes = animalService.obtenerImagenesPorAnimalId(animalId);
        List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
        List<CustodiaAnimal> custodias = custodiaAnimalService.obtenerHistorialCustodiasPorAnimalId(animalId);
        List<DocumentoAdopcion> documentosAdopcion = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
        List<DocumentoAcogida> documentosAcogida = documentoAcogidaService.obtenerDocumentosPorAnimalId(animalId);

        DetalleAnimalAdminDto detalleDto = animalMapper.toDetalleDto(ficha, situacionActual, imagenes, estancias, custodias, documentosAdopcion, documentosAcogida);

        boolean esAdoptado = SituacionAnimalEnum.ADOPTADO.getEtiqueta().equals(situacionActual);
        if (esAdoptado && animalId != null) {
            Optional<LocalDate> fechaOptional = documentoAdopcionService.obtenerFechaLimiteEsterilizacionPorAnimalId(animalId);
            if (fechaOptional.isPresent()) {
                detalleDto.setFechaLimiteEsterilizacion(fechaOptional.get());
            }
        }

        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("ficha", detalleDto);
        model.addAttribute("situacionActual", situacionActual);

        return VISTA_DETALLE;
    }

    @GetMapping(RUTA_ADMIN + "/{animalId}/documentos/{tipo}/{documentoId}/descargar")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Long animalId, @PathVariable String tipo, @PathVariable Long documentoId) {
        String nombreArchivo = resolverNombreDocumento(animalId, tipo, documentoId);
        ResponseEntity<Resource> respuesta = descargaRespuestaHelper.responderDescargaDocumento(nombreArchivo, archivosService);
        return respuesta;
    }

    @GetMapping(RUTA_ADMIN + "/nuevo")
    public String agregarFichaAnimal(Model model) {
        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("animalCompletoDto", new AnimalCompletoDto());
        cargarDatosFormularioNuevo(model);

        return VISTA_NUEVO_EDITAR;
    }

    @PostMapping(RUTA_ADMIN + "/nuevo")
    public String guardarAnimalNuevo(@Valid @ModelAttribute("animalCompletoDto") AnimalCompletoDto animalCompletoDto, BindingResult bindingResult, Model model) {
        String vista = REDIRECT_LISTADO;

        if (bindingResult.hasErrors()) {
            model.addAttribute("seccionActiva", SECCION_ADMIN);
            cargarDatosFormularioNuevo(model);
            vista = VISTA_NUEVO_EDITAR;
        } else {
            try {
                animalCompletoService.agregarAnimalCompleto(animalCompletoDto);
            } catch (ValidacionException e) {
                if (e.getCampo() != null) {
                    bindingResult.rejectValue(e.getCampo(), e.getCampo(), e.getMessage());
                } else {
                    bindingResult.reject("animalCompletoDto", e.getMessage());
                }

                model.addAttribute("seccionActiva", SECCION_ADMIN);
                cargarDatosFormularioNuevo(model);
                vista = VISTA_NUEVO_EDITAR;
            } catch (IllegalArgumentException e) {
                model.addAttribute("seccionActiva", SECCION_ADMIN);
                bindingResult.reject("animalCompletoDto", e.getMessage());
                cargarDatosFormularioNuevo(model);
                vista = VISTA_NUEVO_EDITAR;
            }
        }

        return vista;
    }

    @GetMapping(RUTA_ADMIN + "/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        FichaAnimal ficha = animalCompletoService.obtenerAnimalCompletoParaEditar(id);
        List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPorAnimalId(id);

        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("animalCompletoDto", animalMapper.toAnimalCompletoDto(ficha, imagenes));
        prepararContextoEdicion(id, ficha, model);

        return VISTA_NUEVO_EDITAR;
    }

    @PostMapping(RUTA_ADMIN + "/{id}/editar")
    public String guardarAnimalEditado(@PathVariable Long id, @Valid @ModelAttribute("animalCompletoDto") AnimalCompletoDto animalCompletoDto, BindingResult bindingResult, Model model) {
        String vista = REDIRECT_LISTADO;

        if (bindingResult.hasErrors()) {
            vista = prepararVistaEdicionConError(id, animalCompletoDto, model, false);
        } else {
            try {
                FichaAnimal fichaActual = animalCompletoService.obtenerAnimalCompletoParaEditar(id);
                if (fichaActual != null && fichaActual.getAnimal() != null && esEsterilizacionBloqueada(fichaActual)) {
                    animalCompletoDto.setEsterilizado(fichaActual.getAnimal().getEsterilizado());
                }
                animalCompletoService.editarAnimalCompleto(id, animalCompletoDto);
            } catch (ValidacionException e) {
                if (e.getCampo() != null) {
                    bindingResult.rejectValue(e.getCampo(), e.getCampo(), e.getMessage());
                } else {
                    bindingResult.reject("animalCompletoDto", e.getMessage());
                }

                vista = prepararVistaEdicionConError(id, animalCompletoDto, model, true);
            } catch (IllegalArgumentException e) {
                bindingResult.reject("animalCompletoDto", e.getMessage());
                vista = prepararVistaEdicionConError(id, animalCompletoDto, model, true);
            }
        }

        return vista;
    }

    @PostMapping(RUTA_ADMIN + "/{id}/cambiarUbicacion")
    public String cambiarUbicacion(@PathVariable Long id,
                                   @RequestParam("ubicacionActual") TipoEstanciaEnum ubicacionActual,
                                   @RequestParam("fechaInicio")
                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
                                   @RequestParam(value = "observaciones", required = false) String observaciones,
                                   @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                   RedirectAttributes redirectAttributes) {
        try {
            estanciaAnimalService.cambiarUbicacion(id, ubicacionActual, fechaInicio, observaciones);
            redirectAttributes.addFlashAttribute("mensajeExito", "Ubicación actualizada correctamente.");
        } catch (ValidacionException | IllegalArgumentException | AnimalNoEncontradoException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }

        return resolverRedireccion(returnUrl, RUTA_ADMIN + "/" + id + "/editar");
    }

    @PostMapping(RUTA_ADMIN + "/{id}/confirmar-entrega")
    public String confirmarEntregaAnimal(@PathVariable Long id,
                                         @RequestParam(value = "fechaEntrega", required = false)
                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrega,
                                         @RequestParam(value = "horaEntrega", required = false)
                                         @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaEntrega,
                                         @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                         RedirectAttributes redirectAttributes) {
        try {
            documentoAdopcionService.confirmarEntregaAnimal(id, fechaEntrega, horaEntrega);
            redirectAttributes.addFlashAttribute("mensajeExito", "Entrega del animal confirmada y estancia actualizada.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }

        return resolverRedireccion(returnUrl, RUTA_ADMIN + "/" + id);
    }

    @PostMapping(RUTA_ADMIN + "/{id}/confirmar-esterilizacion")
    public String confirmarEsterilizacion(@PathVariable Long id,
                                          @RequestParam("fechaEsterilizacionAcreditada")
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEsterilizacionAcreditada,
                                          @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                          RedirectAttributes redirectAttributes) {
        try {
            if (fechaEsterilizacionAcreditada == null) {
                throw new ValidacionException("Debe indicar la fecha de esterilización.");
            }
            animalService.confirmarEsterilizacion(id, fechaEsterilizacionAcreditada);
            redirectAttributes.addFlashAttribute("mensajeExito", "Esterilización confirmada correctamente.");
        } catch (ValidacionException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }

        return resolverRedireccion(returnUrl, RUTA_ADMIN + "/" + id);
    }

    private String resolverRedireccion(String returnUrl, String rutaPorDefecto) {
        String destino = "redirect:" + rutaPorDefecto;
        if (returnUrl != null && !returnUrl.isBlank()) {
            String limpia = returnUrl.trim();
            if (limpia.startsWith("/") && !limpia.startsWith("//")) {
                destino = "redirect:" + limpia;
            }
        }
        return destino;
    }

    private String prepararVistaEdicionConError(Long id, AnimalCompletoDto animalCompletoDto, Model model, boolean incluirImagenesExistentes) {
        FichaAnimal ficha = animalCompletoService.obtenerAnimalCompletoParaEditar(id);

        if (incluirImagenesExistentes) {
            List<ImagenAnimal> imagenes = imagenAnimalService.obtenerPorAnimalId(id);
            AnimalCompletoDto animalActualizado = animalMapper.toAnimalCompletoDto(ficha, imagenes);
            animalCompletoDto.setImagenesExistentes(animalActualizado.getImagenesExistentes());
        }

        model.addAttribute("seccionActiva", SECCION_ADMIN);
        prepararContextoEdicion(id, ficha, model);

        return VISTA_NUEVO_EDITAR;
    }

    private void prepararContextoEdicion(Long id, FichaAnimal ficha, Model model) {
        model.addAttribute("modoEdicion", true);
        model.addAttribute("animalId", id);
        cargarBloqueosDisponibilidad(ficha, model);
        cargarDatosFormularioNuevo(model);
    }

    private String renderizarListado(Model model, List<FichaAnimal> animalesConFicha, FiltrosAnimalesAdminDto filtrosDto) {
        model.addAttribute("seccionActiva", SECCION_ADMIN);
        cargarDatosFiltros(model);
        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFicha, filtrosDto);
        cargarEstadisticas(model);

        return VISTA_LISTADO;
    }

    private void cargarBloqueosDisponibilidad(FichaAnimal ficha, Model model) {
        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);
        model.addAttribute("situacionActual", situacionActual);

        boolean esAdoptado = SituacionAnimalEnum.ADOPTADO.getEtiqueta().equals(situacionActual);
        boolean bloquearAdopcion = false;
        if (esAdoptado) {
            bloquearAdopcion = true;
        } else if (SituacionAnimalEnum.EN_REVISION_ADOPCION.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
        } else if (SituacionAnimalEnum.ESPERANDO_ENTREGA.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
        }
        boolean bloquearAcogida = esAdoptado;

        Long animalId = extraerAnimalId(ficha);
        if (animalId != null && !bloquearAdopcion) {
            Set<Long> animalesIds = new HashSet<>();
            animalesIds.add(animalId);
            Map<Long, Solicitud> ultimasSolicitudes = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);
            Solicitud ultimaSolicitud = null;
            if (ultimasSolicitudes != null) {
                ultimaSolicitud = ultimasSolicitudes.get(animalId);
            }

            if (ultimaSolicitud != null
                    && ultimaSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.APROBADA
                    && ultimaSolicitud.getTipoSolicitud() == TipoSolicitudEnum.ADOPCION) {
                List<DocumentoAdopcion> documentosAnimal = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
                boolean tieneDocumentoVinculanteCerradoParaSolicitud = false;
                if (documentosAnimal != null) {
                    for (DocumentoAdopcion d : documentosAnimal) {
                        if (d != null && d.getCustodiaAnimal() != null && d.getCustodiaAnimal().getSolicitud() != null) {
                            Long solicitudDocId = d.getCustodiaAnimal().getSolicitud().getId();
                            if (ultimaSolicitud.getId() != null && ultimaSolicitud.getId().equals(solicitudDocId)) {
                                if (d.getFechaAnulacion() != null || d.getFechaResolucion() != null || d.getFechaExtincion() != null) {
                                    tieneDocumentoVinculanteCerradoParaSolicitud = true;
                                }
                            }
                        }
                    }
                }
                if (!tieneDocumentoVinculanteCerradoParaSolicitud) {
                    bloquearAdopcion = true;
                }
            }
        }

        boolean esterilizacionBloqueada = esEsterilizacionBloqueada(ficha);

        model.addAttribute("bloquearDisponibilidadAdopcion", bloquearAdopcion);
        model.addAttribute("bloquearDisponibilidadAcogida", bloquearAcogida);
        model.addAttribute("esterilizacionBloqueada", esterilizacionBloqueada);
    }

    private boolean esEsterilizacionBloqueada(FichaAnimal ficha) {
        boolean bloqueada = false;
        Long animalId = extraerAnimalId(ficha);
        if (animalId != null) {
            List<DocumentoAdopcion> documentosAnimal = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
            if (documentosAnimal != null) {
                for (DocumentoAdopcion doc : documentosAnimal) {
                    if (doc != null) {
                        if (doc.getFechaAnulacion() == null && doc.getFechaResolucion() == null && doc.getFechaExtincion() == null) {
                            bloqueada = true;
                        }
                        if (doc.getFechaEsterilizacionAcreditada() != null) {
                            bloqueada = true;
                        }
                    }
                }
            }
        }
        return bloqueada;
    }

    private String resolverNombreDocumento(Long animalId, String tipo, Long documentoId) {
        String nombreArchivo = "";

        if ("adopcion".equals(tipo)) {
            Optional<DocumentoAdopcion> documentoOpt = documentoAdopcionService.obtenerPorIdYAnimalId(documentoId, animalId);
            if (documentoOpt.isPresent()) {
                DocumentoAdopcion doc = documentoOpt.get();
                if (doc.getUrlArchivo() != null && !doc.getUrlArchivo().isBlank()) {
                    nombreArchivo = doc.getUrlArchivo();
                }
            }
        } else if ("acogida".equals(tipo)) {
            Optional<DocumentoAcogida> documentoOpt = documentoAcogidaService.obtenerPorIdYAnimalId(documentoId, animalId);
            if (documentoOpt.isPresent()) {
                DocumentoAcogida doc = documentoOpt.get();
                if (doc.getUrlArchivo() != null && !doc.getUrlArchivo().isBlank()) {
                    nombreArchivo = doc.getUrlArchivo();
                }
            }
        }

        return nombreArchivo;
    }

    private void cargarDatosFiltros(Model model) {
        cargarDatosComunesFormulario(model);
        model.addAttribute("situaciones", SituacionAnimalEnum.values());
        model.addAttribute("edades", CategoriaEdadEnum.values());
        model.addAttribute("estados", EstadoAnimalEnum.values());
    }

    private void cargarDatosFormularioNuevo(Model model) {
        cargarDatosComunesFormulario(model);
        model.addAttribute("motivosUrgencia", MotivoUrgenciaEnum.values());
    }

    private void cargarDatosComunesFormulario(Model model) {
        model.addAttribute("sexos", SexoAnimalEnum.values());
        model.addAttribute("tamanos", TamanoAnimalEnum.values());
        model.addAttribute("especies", especieService.obtenerTodos());
        model.addAttribute("razas", razaService.obtenerTodos());
    }

    private void cargarAnimalesConFichaConImagenEnTabla(Model model, List<FichaAnimal> animalesConFicha, FiltrosAnimalesAdminDto filtrosDto) {
        Set<Long> animalesIds = obtenerIdsAnimales(animalesConFicha);
        Map<Long, String> situacionesPorAnimal = fichaAnimalService.obtenerSituacionesAnimales(animalesConFicha);
        List<ImagenAnimal> imagenesAnimal = animalService.obtenerImagenesPrincipalesPorAnimalIds(animalesIds);
        List<ListadoAnimalesAdminDto> animalesTablaDto = animalMapper.toListadoDtoList(animalesConFicha, imagenesAnimal, situacionesPorAnimal);

        model.addAttribute("animalesTablaDto", animalesTablaDto);
        model.addAttribute("animalesFiltroDto", filtrosDto);
    }

    private Set<Long> obtenerIdsAnimales(List<FichaAnimal> fichas) {
        Set<Long> animalesIds = new HashSet<>();
        if (fichas != null) {
            for (FichaAnimal ficha : fichas) {
                Long animalId = extraerAnimalId(ficha);
                if (animalId != null) {
                    animalesIds.add(animalId);
                }
            }
        }
        return animalesIds;
    }

    private Long extraerAnimalId(FichaAnimal ficha) {
        Long animalId = null;
        if (ficha != null) {
            Animal animal = ficha.getAnimal();
            if (animal != null) {
                if (animal.getId() != null) {
                    animalId = animal.getId();
                }
            }
        }
        return animalId;
    }

    private List<FichaAnimal> obtenerAnimalesConFichaFiltrados(FiltrosAnimalesAdminDto filtrosDto) {
        List<FichaAnimal> resultado = fichaAnimalService.obtenerResultadoFiltrosAdmin(filtrosDto);
        return resultado;
    }

    private void cargarEstadisticas(Model model) {
        long totalRegistrados = fichaAnimalService.obtenerTotalAnimalesRegistrados();
        long totalUrgentes = fichaAnimalService.obtenerTotalUrgentes();
        long totalEnAdopcion = fichaAnimalService.obtenerTotalEnAdopcion();
        long totalAdoptados = fichaAnimalService.obtenerTotalAdoptados();

        EstadisticasAnimalesAdminDto estadisticas = new EstadisticasAnimalesAdminDto(totalRegistrados, totalUrgentes, totalEnAdopcion, totalAdoptados);

        model.addAttribute("estadisticas", estadisticas);
    }
}