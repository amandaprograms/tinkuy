package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.EstadisticasAnimalesAdminDto;
import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.dto.ListadoAnimalesAdminDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.mappers.AnimalesFiltrosAdminMapper;
import com.protectora.tinkuy.models.FiltrosAnimalesAdmin;
import com.protectora.tinkuy.services.AnimalService;
import com.protectora.tinkuy.services.EspecieService;
import com.protectora.tinkuy.services.FichaAnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
@RequestMapping("/animales")
@Controller
public class FichaAnimalController {

    private final FichaAnimalService fichaAnimalService;
    private final AnimalService animalService;
    private final EspecieService especieService;

    private final AnimalMapper animalMapper;
    private final AnimalesFiltrosAdminMapper animalesFiltrosAdminMapper;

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
    public String showTablaAnimalAdminConFiltros(Model model) {

        FiltrosAnimalesAdminDto animalesFiltrosInicialesDto = new FiltrosAnimalesAdminDto();

        animalesFiltrosInicialesDto.setEstado("Activo");

        List<FichaAnimal> animalesConFichaFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltrosInicialesDto);

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFichaFiltrados, animalesFiltrosInicialesDto);

        cargarEstadisticas(model);

        return rutaVista + "animalListaAdminView";
    }

    @GetMapping("/sinfiltros")
    public String showTablaAnimalAdminSinFiltros(Model model) {

        List<FichaAnimal> animalesConFicha = fichaAnimalService.obtenerAnimalesConFicha();

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(
                model,
                animalesConFicha,
                new FiltrosAnimalesAdminDto()
        );

        cargarEstadisticas(model);

        return rutaVista + "animalListaAdminView";
    }

    @PostMapping("/filtros")
    public String procesarFiltros(FiltrosAnimalesAdminDto animalesFiltradosDto, Model model) {

        List<FichaAnimal> animalesConFichaFiltrados = obtenerAnimalesConFichaFiltrados(animalesFiltradosDto);

        cargarDatosFiltros(model);

        cargarAnimalesConFichaConImagenEnTabla(model, animalesConFichaFiltrados, animalesFiltradosDto);

        cargarEstadisticas(model);

        return rutaVista + "animalListaAdminView";
    }

    @GetMapping("/{id}")
    public String showFichaAnimal(@PathVariable Long id, Model model) {

        FichaAnimal ficha = fichaAnimalService.obtenerPorId(id);

        String situacionActual = fichaAnimalService.obtenerSituacionAnimal(ficha);

        List<ImagenAnimal> imagenes = animalService.obtenerImagenesPorAnimalId(ficha.getAnimal().getId());

        model.addAttribute("ficha", ficha);
        model.addAttribute("situacionActual", situacionActual);
        model.addAttribute("imagenes", imagenes);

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
}
