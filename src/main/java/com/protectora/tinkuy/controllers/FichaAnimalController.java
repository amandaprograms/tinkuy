package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.DetalleAnimalAdminDto;
import com.protectora.tinkuy.dto.EstadisticasAnimalesAdminDto;
import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.dto.ListadoAnimalesAdminDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.mappers.AnimalesFiltrosAdminMapper;
import com.protectora.tinkuy.models.FiltrosAnimalesAdmin;
import com.protectora.tinkuy.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@RequiredArgsConstructor
@RequestMapping("/animales")
@Controller
public class FichaAnimalController {

    private final FichaAnimalService fichaAnimalService;
    private final AnimalService animalService;
    private final EspecieService especieService;
    private final EstanciaAnimalService estanciaAnimalService;
    private final CustodiaAnimalService custodiaAnimalService;
    private final DocumentoAdopcionService documentoAdopcionService;
    private final DocumentoAcogidaService documentoAcogidaService;

    private final AnimalMapper animalMapper;
    private final AnimalesFiltrosAdminMapper animalesFiltrosAdminMapper;

    private final ArchivosService archivosService;

    private final String rutaVista = "animales/";

    @ModelAttribute
    public void cargarDatosComunes(Model model) {
        model.addAttribute("seccionActiva", "animales");
    }

    private void cargarDatosFiltros(Model model) {
        model.addAttribute("situaciones", SituacionAnimalEnum.values());
        model.addAttribute("sexos", SexoAnimalEnum.values());
        model.addAttribute("tamanos", TamanoAnimalEnum.values());
        model.addAttribute("edades", CategoriaEdadEnum.values());
        model.addAttribute("especies", especieService.obtenerTodos());
        model.addAttribute("estados", EstadoAnimalEnum.values());
    }

    @GetMapping("/")
    public String showListadoAnimalAdminConFiltros(Model model) {

        FiltrosAnimalesAdminDto animalesFiltrosInicialesDto = new FiltrosAnimalesAdminDto();

        animalesFiltrosInicialesDto.setEstado("Activo");

        List<FichaAnimal> animalesConFichaFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltrosInicialesDto);

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFichaFiltrados, animalesFiltrosInicialesDto);

        cargarEstadisticas(model);

        return rutaVista + "animalListadoAdminView";
    }

    @GetMapping("/sinfiltros")
    public String showLIstadoAnimalAdminSinFiltros(Model model) {

        List<FichaAnimal> animalesConFicha = fichaAnimalService.obtenerAnimalesConFicha();

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(
                model,
                animalesConFicha,
                new FiltrosAnimalesAdminDto()
        );

        cargarEstadisticas(model);

        return rutaVista + "animalListadoAdminView";
    }

    @PostMapping("/filtros")
    public String procesarFiltros(FiltrosAnimalesAdminDto animalesFiltradosDto, Model model) {

        List<FichaAnimal> animalesConFichaFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltradosDto);

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFichaFiltrados, animalesFiltradosDto);

        cargarEstadisticas(model);

        return rutaVista + "animalListadoAdminView";
    }


    @GetMapping("/{id}")
    public String showFichaAnimal(@PathVariable Long id, Model model) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);
        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);

        Long animalId = ficha.getAnimal().getId();

        List<ImagenAnimal> imagenes = animalService.obtenerImagenesPorAnimalId(animalId);
        List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
        List<CustodiaAnimal> custodias = custodiaAnimalService.obtenerHistorialCustodiasPorAnimalId(animalId);
        List<DocumentoAdopcion> documentosAdopcion = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
        List<DocumentoAcogida> documentosAcogida = documentoAcogidaService.obtenerDocumentosPorAnimalId(animalId);

        DetalleAnimalAdminDto detalleDto = animalMapper.toDetalleDto(ficha, situacionActual, imagenes, estancias, custodias, documentosAdopcion, documentosAcogida);

        Optional<LocalDate> fechaLimiteEsterilizacion = Optional.empty();

        if ("Adoptado".equals(situacionActual)) {

            fechaLimiteEsterilizacion =
                    documentoAdopcionService.obtenerFechaLimiteEsterilizacionPorAnimalId(animalId);
        }

        detalleDto.setFechaLimiteEsterilizacion(fechaLimiteEsterilizacion.orElse(null));
        model.addAttribute("ficha", detalleDto);

        return rutaVista + "animalDetalleAdminView";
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

        EstadisticasAnimalesAdminDto estadisticas = new EstadisticasAnimalesAdminDto(
                fichaAnimalService.obtenerTotalAnimalesRegistrados(),
                fichaAnimalService.obtenerTotalUrgentes(),
                fichaAnimalService.obtenerTotalEnAdopcion(),
                fichaAnimalService.obtenerTotalAdoptados()
        );

        model.addAttribute("estadisticas", estadisticas);
    }

    @GetMapping("/{animalId}/documentos/{tipo}/{documentoId}/descargar")
    public ResponseEntity<Resource> descargarDocumento(
            @PathVariable Long animalId,
            @PathVariable String tipo,
            @PathVariable Long documentoId) {

        String nombreArchivo = null;
        ResponseEntity<Resource> response;

        if ("adopcion".equals(tipo)) {

            Optional<DocumentoAdopcion> documento =
                    documentoAdopcionService.obtenerPorIdYAnimalId(
                            documentoId, animalId);

            if (documento.isPresent()) {
                nombreArchivo = documento.get().getUrlArchivo();
            }

        } else if ("acogida".equals(tipo)) {

            Optional<DocumentoAcogida> documento =
                    documentoAcogidaService.obtenerPorIdYAnimalId(
                            documentoId, animalId);

            if (documento.isPresent()) {
                nombreArchivo = documento.get().getUrlArchivo();
            }
        }

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new RecursoNoEncontradoException(
                    "El documento solicitado no existe.");
        }

        Resource recurso = archivosService.cargarDocumento(nombreArchivo);

        response = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(nombreArchivo, StandardCharsets.UTF_8)
                                .build().toString())
                .body(recurso);

        return response;
    }

    
}
