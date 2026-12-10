package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.services.*;
import com.protectora.tinkuy.web.DescargaRespuestaHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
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

        return renderizarListadoUser(model, animalesDisponibles, filtrosVaciosDto);
    }

    @GetMapping(RUTA_USER + "/filtros")
    public String procesarFiltrosUser(@ModelAttribute("animalesFiltroDto") FiltrosAnimalesUserDto filtrosDto, Model model) {

        List<FichaAnimal> animalesFiltrados = fichaAnimalService.obtenerResultadoFiltrosUser(filtrosDto);

        return renderizarListadoUser(model, animalesFiltrados, filtrosDto);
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
        Optional<Long> animalIdOptional = extraerAnimalId(ficha);

        Long animalId = null;

        if (animalIdOptional.isPresent()) {
            animalId = animalIdOptional.get();
        }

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

        return renderizarListado(model, animalesFiltrados, filtrosInicialesDto);
    }

    @GetMapping(RUTA_ADMIN + "/sinfiltros")
    public String showListadoAnimalAdminSinFiltros(Model model) {

        List<FichaAnimal> animalesConFicha = fichaAnimalService.obtenerAnimalesConFicha();
        FiltrosAnimalesAdminDto filtrosVaciosDto = new FiltrosAnimalesAdminDto();

        return renderizarListado(model, animalesConFicha, filtrosVaciosDto);
    }

    @GetMapping(RUTA_ADMIN + "/filtros")
    public String procesarFiltros(@ModelAttribute("animalesFiltroDto") FiltrosAnimalesAdminDto animalesFiltradosDto, Model model) {

        List<FichaAnimal> animalesFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltradosDto);

        return renderizarListado(model, animalesFiltrados, animalesFiltradosDto);
    }

    @GetMapping(RUTA_ADMIN + "/{id}")
    public String showFichaAnimal(@PathVariable Long id, Model model) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);
        Optional<Long> animalIdOptional = extraerAnimalId(ficha);

        Long animalId = null;

        if (animalIdOptional.isPresent()) {
            animalId = animalIdOptional.get();
        }

        List<ImagenAnimal> imagenes = animalService.obtenerImagenesPorAnimalId(animalId);
        List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
        List<CustodiaAnimal> custodias = custodiaAnimalService.obtenerHistorialCustodiasPorAnimalId(animalId);
        List<DocumentoAdopcion> documentosAdopcion = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
        List<DocumentoAcogida> documentosAcogida = documentoAcogidaService.obtenerDocumentosPorAnimalId(animalId);

        DetalleAnimalAdminDto detalleDto = animalMapper.toDetalleDto(ficha, situacionActual, imagenes, estancias, custodias, documentosAdopcion, documentosAcogida);

        if ("Adoptado".equals(situacionActual) && animalId != null) {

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
        return descargaRespuestaHelper.responderDescargaDocumento(nombreArchivo, archivosService);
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

        boolean bloquearAdopcion = false;
        boolean bloquearAcogida = false;

        if (SituacionAnimalEnum.EN_TRAMITE_ADOPCION.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
        }

        if (SituacionAnimalEnum.ADOPTADO.getEtiqueta().equals(situacionActual)) {
            bloquearAdopcion = true;
            bloquearAcogida = true;
        }

        Optional<Long> animalIdOptional = extraerAnimalId(ficha);

        if (SituacionAnimalEnum.NO_DISPONIBLE.getEtiqueta().equals(situacionActual) && animalIdOptional.isPresent()) {

            Long animalId = animalIdOptional.get();
            Set<Long> animalesIds = Collections.singleton(animalId);
            Map<Long, Solicitud> ultimasSolicitudes = solicitudAnimalService.obtenerUltimasSolicitudesActivas(animalesIds);
            Solicitud ultimaSolicitud = ultimasSolicitudes.get(animalId);

            if (ultimaSolicitud != null) {

                if (ultimaSolicitud.getEstadoSolicitud() == EstadoSolicitudEnum.APROBADA && ultimaSolicitud.getTipoSolicitud() == TipoSolicitudEnum.ADOPCION) {
                    bloquearAdopcion = true;
                    bloquearAcogida = true;
                }
            }
        }

        model.addAttribute("bloquearDisponibilidadAdopcion", bloquearAdopcion);
        model.addAttribute("bloquearDisponibilidadAcogida", bloquearAcogida);
    }

    private String resolverNombreDocumento(Long animalId, String tipo, Long documentoId) {

        String nombreArchivo = "";

        if ("adopcion".equals(tipo)) {

            Optional<DocumentoAdopcion> documento = documentoAdopcionService.obtenerPorIdYAnimalId(documentoId, animalId);

            if (documento.isPresent() && documento.get().getUrlArchivo() != null) {
                nombreArchivo = documento.get().getUrlArchivo();
            }

        } else if ("acogida".equals(tipo)) {

            Optional<DocumentoAcogida> documento = documentoAcogidaService.obtenerPorIdYAnimalId(documentoId, animalId);

            if (documento.isPresent() && documento.get().getUrlArchivo() != null) {
                nombreArchivo = documento.get().getUrlArchivo();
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

                Optional<Long> animalIdOptional = extraerAnimalId(ficha);

                if (animalIdOptional.isPresent()) {
                    animalesIds.add(animalIdOptional.get());
                }
            }
        }

        return animalesIds;
    }

    private Optional<Long> extraerAnimalId(FichaAnimal ficha) {

        Optional<Long> animalId = Optional.empty();

        if (ficha != null) {

            Animal animal = ficha.getAnimal();

            if (animal != null && animal.getId() != null) {
                animalId = Optional.of(animal.getId());
            }
        }

        return animalId;
    }

    private List<FichaAnimal> obtenerAnimalesConFichaFiltrados(FiltrosAnimalesAdminDto filtrosDto) {

        return fichaAnimalService.obtenerResultadoFiltrosAdmin(filtrosDto);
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