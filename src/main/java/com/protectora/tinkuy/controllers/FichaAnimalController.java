package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.mappers.AnimalesFiltrosAdminMapper;
import com.protectora.tinkuy.models.FiltrosAnimalesAdmin;
import com.protectora.tinkuy.services.*;
import com.protectora.tinkuy.web.DescargaRespuestaHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RequiredArgsConstructor
@RequestMapping("/animales")
@Controller
public class FichaAnimalController {

    private static final String RUTA_VISTA = "animales/";
    private static final String VISTA_LISTADO = RUTA_VISTA + "animalListadoAdminView";
    private static final String VISTA_DETALLE = RUTA_VISTA + "animalDetalleAdminView";
    private static final String VISTA_NUEVO = RUTA_VISTA + "animalNuevoAdminView";

    private final FichaAnimalService fichaAnimalService;
    private final AnimalService animalService;
    private final AnimalCompletoNuevoService animalCompletoNuevoService;
    private final EspecieService especieService;
    private final RazaService razaService;
    private final EstanciaAnimalService estanciaAnimalService;
    private final CustodiaAnimalService custodiaAnimalService;
    private final DocumentoAdopcionService documentoAdopcionService;
    private final DocumentoAcogidaService documentoAcogidaService;
    private final ArchivosService archivosService;
    private final AnimalMapper animalMapper;
    private final AnimalesFiltrosAdminMapper animalesFiltrosAdminMapper;
    private final DescargaRespuestaHelper descargaRespuestaHelper;

    @ModelAttribute
    public void cargarDatosComunes(Model model) {

        model.addAttribute("seccionActiva", "animales");
    }

    @GetMapping("/")
    public String showListadoAnimalAdminConFiltros(Model model) {

        FiltrosAnimalesAdminDto filtrosInicialesDto = new FiltrosAnimalesAdminDto();
        filtrosInicialesDto.setEstado("Activo");

        List<FichaAnimal> animalesFiltrados = obtenerAnimalesConFichaFiltrados(filtrosInicialesDto);

        return renderizarListado(model, animalesFiltrados, filtrosInicialesDto);
    }

    @GetMapping("/sinfiltros")
    public String showListadoAnimalAdminSinFiltros(Model model) {

        List<FichaAnimal> animalesConFicha = fichaAnimalService.obtenerAnimalesConFicha();
        FiltrosAnimalesAdminDto filtrosVaciosDto = new FiltrosAnimalesAdminDto();

        return renderizarListado(model, animalesConFicha, filtrosVaciosDto);
    }

    @PostMapping("/filtros")
    public String procesarFiltros(FiltrosAnimalesAdminDto animalesFiltradosDto, Model model) {

        List<FichaAnimal> animalesFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltradosDto);

        return renderizarListado(model, animalesFiltrados, animalesFiltradosDto);
    }

    @GetMapping("/{id}")
    public String showFichaAnimal(@PathVariable Long id, Model model) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);

        Long animalId = null;
        if (ficha != null && ficha.getAnimal() != null) {
            animalId = ficha.getAnimal().getId();
        }

        List<ImagenAnimal> imagenes = animalService.obtenerImagenesPorAnimalId(animalId);
        List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
        List<CustodiaAnimal> custodias = custodiaAnimalService.obtenerHistorialCustodiasPorAnimalId(animalId);
        List<DocumentoAdopcion> documentosAdopcion = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
        List<DocumentoAcogida> documentosAcogida = documentoAcogidaService.obtenerDocumentosPorAnimalId(animalId);

        DetalleAnimalAdminDto detalleDto = animalMapper.toDetalleDto(ficha, situacionActual, imagenes, estancias, custodias, documentosAdopcion, documentosAcogida);

        LocalDate fechaLimiteEsterilizacion = null;

        if ("Adoptado".equals(situacionActual) && animalId != null) {
            Optional<LocalDate> fechaOptional = documentoAdopcionService.obtenerFechaLimiteEsterilizacionPorAnimalId(animalId);
            if (fechaOptional.isPresent()) {
                fechaLimiteEsterilizacion = fechaOptional.get();
            }
        }

        detalleDto.setFechaLimiteEsterilizacion(fechaLimiteEsterilizacion);
        model.addAttribute("ficha", detalleDto);

        return VISTA_DETALLE;
    }

    @GetMapping("/{animalId}/documentos/{tipo}/{documentoId}/descargar")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Long animalId, @PathVariable String tipo, @PathVariable Long documentoId) {

        String nombreArchivo = resolverNombreDocumento(animalId, tipo, documentoId);

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new RecursoNoEncontradoException("El documento solicitado no existe.");
        }

        Resource recurso = archivosService.cargarDocumento(nombreArchivo);
        ResponseEntity<Resource> response = descargaRespuestaHelper.crearRespuestaDescarga(nombreArchivo, recurso);

        return response;
    }

    @GetMapping("/nuevo")
    public String agregarFichaAnimal(Model model) {

        model.addAttribute("animalCompletoDto", new AnimalCompletoNuevoDTO());

        return prepararVistaFormularioNuevo(model);
    }

    @PostMapping("/nuevo")
    public String guardarAnimalNuevo(@Valid @ModelAttribute("animalCompletoDto") AnimalCompletoNuevoDTO animalCompletoDto, BindingResult bindingResult, Model model) {

        String vista = "redirect:/animales/";

        if (bindingResult.hasErrors()) {
            vista = prepararVistaFormularioNuevo(model);
        } else {
            try {
                animalCompletoNuevoService.agregarAnimalCompleto(animalCompletoDto);
            } catch (ValidacionException e) {
                bindingResult.reject("animalCompletoDto", e.getMessage());
                vista = prepararVistaFormularioNuevo(model);
            } catch (IllegalArgumentException e) {
                bindingResult.reject("animalCompletoDto", e.getMessage());
                vista = prepararVistaFormularioNuevo(model);
            }
        }

        return vista;
    }

    private String renderizarListado(Model model, List<FichaAnimal> animalesConFicha, FiltrosAnimalesAdminDto filtrosDto) {

        cargarDatosFiltros(model);
        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFicha, filtrosDto);
        cargarEstadisticas(model);

        return VISTA_LISTADO;
    }

    private String prepararVistaFormularioNuevo(Model model) {

        cargarDatosFormularioNuevo(model);
        return VISTA_NUEVO;
    }

    private String resolverNombreDocumento(Long animalId, String tipo, Long documentoId) {

        String nombreArchivo = null;

        if ("adopcion".equals(tipo)) {

            Optional<DocumentoAdopcion> documento = documentoAdopcionService.obtenerPorIdYAnimalId(documentoId, animalId);
            if (documento.isPresent()) {
                nombreArchivo = documento.get().getUrlArchivo();
            }
        } else if ("acogida".equals(tipo)) {

            Optional<DocumentoAcogida> documento = documentoAcogidaService.obtenerPorIdYAnimalId(documentoId, animalId);
            if (documento.isPresent()) {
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
                if (ficha != null) {
                    Animal animal = ficha.getAnimal();
                    if (animal != null) {
                        Long animalId = animal.getId();
                        if (animalId != null) {
                            animalesIds.add(animalId);
                        }
                    }
                }
            }
        }

        return animalesIds;
    }

    private List<FichaAnimal> obtenerAnimalesConFichaFiltrados(FiltrosAnimalesAdminDto filtrosDto) {

        FiltrosAnimalesAdmin filtros = animalesFiltrosAdminMapper.toModel(filtrosDto);

        return fichaAnimalService.obtenerResultadoFiltros(filtros);
    }

    private void cargarEstadisticas(Model model) {

        EstadisticasAnimalesAdminDto estadisticas = new EstadisticasAnimalesAdminDto(fichaAnimalService.obtenerTotalAnimalesRegistrados(), fichaAnimalService.obtenerTotalUrgentes(), fichaAnimalService.obtenerTotalEnAdopcion(), fichaAnimalService.obtenerTotalAdoptados());

        model.addAttribute("estadisticas", estadisticas);
    }

}