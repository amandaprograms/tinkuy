package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.DetallePersonaAdminDto;
import com.protectora.tinkuy.dto.EstadisticasPersonasAdminDto;
import com.protectora.tinkuy.dto.FiltrosPersonaAdminDto;
import com.protectora.tinkuy.dto.ListadoPersonasDto;
import com.protectora.tinkuy.entities.DocumentoAcogida;
import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.services.ArchivosService;
import com.protectora.tinkuy.services.DocumentoAcogidaService;
import com.protectora.tinkuy.services.DocumentoAdopcionService;
import com.protectora.tinkuy.services.PersonaService;
import com.protectora.tinkuy.web.DescargaRespuestaHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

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

    private final PersonaService personaService;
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

    @GetMapping("/{personaId}/documentos/{tipo}/{documentoId}/descargar")
    public ResponseEntity<Resource> descargarDocumento(
            @PathVariable Long personaId,
            @PathVariable String tipo,
            @PathVariable Long documentoId
    ) {
        String nombreArchivo = resolverNombreDocumentoPersona(personaId, tipo, documentoId);
        return descargaRespuestaHelper.responderDescargaDocumento(nombreArchivo, archivosService);
    }

    private String resolverNombreDocumentoPersona(Long personaId, String tipo, Long documentoId) {
        String nombreArchivo = "";

        if ("adopcion".equals(tipo)) {
            Optional<DocumentoAdopcion> documento = documentoAdopcionService.obtenerPorIdYPersonaId(documentoId, personaId);
            if (documento.isPresent() && documento.get().getUrlArchivo() != null) {
                nombreArchivo = documento.get().getUrlArchivo();
            }
        } else if ("acogida".equals(tipo)) {
            Optional<DocumentoAcogida> documento = documentoAcogidaService.obtenerPorIdYPersonaId(documentoId, personaId);
            if (documento.isPresent() && documento.get().getUrlArchivo() != null) {
                nombreArchivo = documento.get().getUrlArchivo();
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