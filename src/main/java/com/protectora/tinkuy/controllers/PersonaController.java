package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.DocumentoAcogida;
import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.PaisRepository;
import com.protectora.tinkuy.services.ArchivosService;
import com.protectora.tinkuy.services.DocumentoAcogidaService;
import com.protectora.tinkuy.services.DocumentoAdopcionService;
import com.protectora.tinkuy.services.PersonaService;
import com.protectora.tinkuy.web.DescargaRespuestaHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@RequestMapping("/persona")
@Controller
public class PersonaController {

    private static final String RUTA_VISTA = "personas/";
    private static final String VISTA_LISTADO = RUTA_VISTA + "personaListadoAdminView";
    private static final String VISTA_DETALLE = RUTA_VISTA + "personaDetalleAdminView";
    private static final String VISTA_EDITAR = RUTA_VISTA + "personaEditarAdminView";

    private final PersonaService personaService;
    private final PaisRepository paisRepository;
    private final DocumentoAdopcionService documentoAdopcionService;
    private final DocumentoAcogidaService documentoAcogidaService;
    private final ArchivosService archivosService;
    private final DescargaRespuestaHelper descargaRespuestaHelper;

    @ModelAttribute
    public void cargarDatosComunes(Model model) {
        model.addAttribute("seccionActiva", "personas");
    }

    @GetMapping("/")
    public String showListadoPersonaAdmin(Model model) {
        FiltrosPersonaAdminDto filtrosInicialesDto = new FiltrosPersonaAdminDto();
        List<ListadoPersonasDto> personasFiltradas = personaService.obtenerResultadoFiltrosAdmin(filtrosInicialesDto);
        String vista = renderizarListado(model, personasFiltradas, filtrosInicialesDto);
        return vista;
    }

    @GetMapping("/filtros")
    public String procesarFiltros(@ModelAttribute("personaFiltroDto") FiltrosPersonaAdminDto filtrosDto, Model model) {
        FiltrosPersonaAdminDto filtroAplicado = filtrosDto;
        if (filtroAplicado == null) {
            filtroAplicado = new FiltrosPersonaAdminDto();
        }
        List<ListadoPersonasDto> personasFiltradas = personaService.obtenerResultadoFiltrosAdmin(filtroAplicado);
        String vista = renderizarListado(model, personasFiltradas, filtroAplicado);
        return vista;
    }

    @GetMapping("/{id}")
    public String showDetallePersonaAdmin(@PathVariable Long id, Model model) {
        DetallePersonaAdminDto detallePersona = personaService.obtenerDetalleAdmin(id);
        model.addAttribute("persona", detallePersona);
        return VISTA_DETALLE;
    }

    @GetMapping("/{id}/editar")
    public String showEditarPersonaAdmin(
            @PathVariable Long id,
            @RequestParam(name = "returnUrl", required = false) String returnUrl,
            Model model
    ) {
        PersonaEdicionDto dto = personaService.obtenerDtoEdicion(id);
        model.addAttribute("personaId", id);
        model.addAttribute("personaEdicionDto", dto);
        model.addAttribute("tiposDocumentoIdentidad", TipoDocumentoIdentidadEnum.values());
        model.addAttribute("paises", paisRepository.findAll());
        model.addAttribute("returnUrl", returnUrl);
        return VISTA_EDITAR;
    }

    @PostMapping("/{id}/editar")
    public String procesarEditarPersonaAdmin(
            @PathVariable Long id,
            @Valid @ModelAttribute("personaEdicionDto") PersonaEdicionDto dto,
            BindingResult bindingResult,
            @RequestParam(name = "returnUrl", required = false) String returnUrl,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String destino = VISTA_EDITAR;
        if (bindingResult.hasErrors()) {
            model.addAttribute("personaId", id);
            model.addAttribute("tiposDocumentoIdentidad", TipoDocumentoIdentidadEnum.values());
            model.addAttribute("paises", paisRepository.findAll());
            model.addAttribute("returnUrl", returnUrl);
        } else {
            try {
                personaService.editarPersona(id, dto);
                destino = "redirect:/persona/";
            } catch (ValidacionException e) {
                if (e.getCampo() != null && !e.getCampo().isBlank()) {
                    bindingResult.rejectValue(e.getCampo(), "error.validacion", e.getMessage());
                } else {
                    bindingResult.reject("error.validacion", e.getMessage());
                }
                model.addAttribute("personaId", id);
                model.addAttribute("tiposDocumentoIdentidad", TipoDocumentoIdentidadEnum.values());
                model.addAttribute("paises", paisRepository.findAll());
                model.addAttribute("returnUrl", returnUrl);
            } catch (IllegalArgumentException e) {
                bindingResult.reject("error.validacion", e.getMessage());
                model.addAttribute("personaId", id);
                model.addAttribute("tiposDocumentoIdentidad", TipoDocumentoIdentidadEnum.values());
                model.addAttribute("paises", paisRepository.findAll());
                model.addAttribute("returnUrl", returnUrl);
            }
        }
        return destino;
    }

    @PostMapping("/{id}/dar-de-baja")
    public String darDeBajaPersona(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            personaService.darDeBaja(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Persona dada de baja correctamente.");
        } catch (ValidacionException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String destino = "redirect:/persona/" + id;
        return destino;
    }

    @GetMapping("/{personaId}/documentos/{tipo}/{documentoId}/descargar")
    public ResponseEntity<Resource> descargarDocumento(
            @PathVariable Long personaId,
            @PathVariable String tipo,
            @PathVariable Long documentoId
    ) {
        String nombreArchivo = resolverNombreDocumentoPersona(personaId, tipo, documentoId);
        ResponseEntity<Resource> respuesta = descargaRespuestaHelper.responderDescargaDocumento(nombreArchivo, archivosService);
        return respuesta;
    }

    private String resolverNombreDocumentoPersona(Long personaId, String tipo, Long documentoId) {
        String nombreArchivo = "";

        if ("adopcion".equals(tipo)) {
            Optional<DocumentoAdopcion> documentoOpt = documentoAdopcionService.obtenerPorIdYPersonaId(documentoId, personaId);
            if (documentoOpt.isPresent()) {
                DocumentoAdopcion doc = documentoOpt.get();
                if (doc.getUrlArchivo() != null && !doc.getUrlArchivo().isBlank()) {
                    nombreArchivo = doc.getUrlArchivo();
                }
            }
        } else if ("acogida".equals(tipo)) {
            Optional<DocumentoAcogida> documentoOpt = documentoAcogidaService.obtenerPorIdYPersonaId(documentoId, personaId);
            if (documentoOpt.isPresent()) {
                DocumentoAcogida doc = documentoOpt.get();
                if (doc.getUrlArchivo() != null && !doc.getUrlArchivo().isBlank()) {
                    nombreArchivo = doc.getUrlArchivo();
                }
            }
        }

        return nombreArchivo;
    }

    private String renderizarListado(Model model, List<ListadoPersonasDto> personas, FiltrosPersonaAdminDto filtrosDto) {
        List<ListadoPersonasDto> personasTablaDto = construirListadoDto(personas);
        EstadisticasPersonasAdminDto estadisticas = personaService.obtenerEstadisticasAdmin();
        model.addAttribute("personasTablaDto", personasTablaDto);
        model.addAttribute("personaFiltroDto", filtrosDto);
        model.addAttribute("estadisticas", estadisticas);
        return VISTA_LISTADO;
    }

    private List<ListadoPersonasDto> construirListadoDto(List<ListadoPersonasDto> personas) {
        List<ListadoPersonasDto> listaDto = new ArrayList<>();
        if (personas != null) {
            for (ListadoPersonasDto persona : personas) {
                if (persona != null) {
                    listaDto.add(persona);
                }
            }
        }
        return listaDto;
    }
}