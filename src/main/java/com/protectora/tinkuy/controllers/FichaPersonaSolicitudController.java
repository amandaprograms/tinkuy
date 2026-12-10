package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.FichaPersonaFormDto;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.services.FichaPersonaService;
import com.protectora.tinkuy.services.PaisService;
import com.protectora.tinkuy.services.SolicitudService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequiredArgsConstructor
@Controller
@RequestMapping(FichaPersonaSolicitudController.RUTA_BASE)
public class FichaPersonaSolicitudController {

    static final String RUTA_BASE = "/solicitudes/{solicitudId}/ficha-persona";
    private static final String VISTA_FICHA_PERSONA = "solicitudes/personaSolicitudView";
    private static final String SECCION_ADMIN = "solicitudes";

    private final SolicitudService solicitudService;
    private final FichaPersonaService fichaPersonaService;
    private final PaisService paisService;

    @GetMapping
    public String mostrarFormularioFichaPersona(@PathVariable Long solicitudId,
                                                Model model,
                                                RedirectAttributes redirectAttributes) {
        String destino = "redirect:/solicitudes/";
        try {
            Solicitud solicitud = solicitudService.obtenerPorId(solicitudId);
            Persona persona = solicitud.getPersona();
            FichaPersonaFormDto dto = fichaPersonaService.cargarFormulario(persona.getId());
            cargarModelo(model, solicitud, persona, dto);
            destino = VISTA_FICHA_PERSONA;
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return destino;
    }

    @PostMapping
    public String guardarFichaPersona(@PathVariable Long solicitudId,
                                      @Valid @ModelAttribute("fichaPersonaFormDto") FichaPersonaFormDto dto,
                                      BindingResult bindingResult,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        String destino = "redirect:/solicitudes/" + solicitudId;
        Solicitud solicitud = null;
        try {
            solicitud = solicitudService.obtenerPorId(solicitudId);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
            destino = "redirect:/solicitudes/";
        }
        if (solicitud != null) {
            Persona persona = solicitud.getPersona();
            if (bindingResult.hasErrors()) {
                cargarModelo(model, solicitud, persona, dto);
                destino = VISTA_FICHA_PERSONA;
            } else {
                try {
                    fichaPersonaService.guardarDesdeSolicitud(persona.getId(), dto);
                    redirectAttributes.addFlashAttribute(
                            "mensajeExito",
                            "Ficha de persona guardada. Ya puedes continuar con la aceptación de la solicitud."
                    );
                } catch (ValidacionException e) {
                    if (e.getCampo() != null) {
                        bindingResult.rejectValue(e.getCampo(), e.getCampo(), e.getMessage());
                    } else {
                        bindingResult.reject("fichaPersonaFormDto", e.getMessage());
                    }
                    cargarModelo(model, solicitud, persona, dto);
                    destino = VISTA_FICHA_PERSONA;
                } catch (IllegalArgumentException e) {
                    bindingResult.reject("fichaPersonaFormDto", e.getMessage());
                    cargarModelo(model, solicitud, persona, dto);
                    destino = VISTA_FICHA_PERSONA;
                }
            }
        }
        return destino;
    }

    private void cargarModelo(Model model, Solicitud solicitud, Persona persona, FichaPersonaFormDto dto) {
        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("solicitud", solicitud);
        model.addAttribute("persona", persona);
        model.addAttribute("fichaPersonaFormDto", dto);
        model.addAttribute("tiposDocumento", TipoDocumentoIdentidadEnum.values());
        model.addAttribute("paises", paisService.obtenerTodos());
    }
}