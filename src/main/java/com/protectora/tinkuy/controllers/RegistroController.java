package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.RegistroPersonaUsuarioDto;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.services.RegistroService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
@RequiredArgsConstructor
public class RegistroController {

    private final RegistroService registroService;

    @GetMapping
    public String mostrarFormularioRegistro(Model model) {
        if (!model.containsAttribute("registroDto")) {
            model.addAttribute("registroDto", new RegistroPersonaUsuarioDto());
        }
        return "registro/registroView";
    }

    @PostMapping
    public String procesarRegistro(@ModelAttribute("registroDto") RegistroPersonaUsuarioDto registroDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            registroService.registrarPersonaYUsuario(registroDto);
            redirectAttributes.addFlashAttribute("mensajeExito", "Registro completado. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (ValidacionException e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : "";
            String mensajeMinusculas = mensaje.toLowerCase();
            if (mensajeMinusculas.contains("nombre de usuario") || mensajeMinusculas.contains("usuario")) {
                bindingResult.rejectValue("nombreUsuario", "error.nombreUsuario", mensaje);
            } else {
                model.addAttribute("errorValidacion", mensaje);
            }
            model.addAttribute("registroDto", registroDto);
            return "registro/registroView";
        }
    }
}