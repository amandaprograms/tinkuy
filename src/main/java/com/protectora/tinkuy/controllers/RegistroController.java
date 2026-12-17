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
            RegistroPersonaUsuarioDto dtoInicial = new RegistroPersonaUsuarioDto();
            model.addAttribute("registroDto", dtoInicial);
        }
        return "registro/registroView";
    }

    @PostMapping
    public String procesarRegistro(@ModelAttribute("registroDto") RegistroPersonaUsuarioDto registroDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        String destino = "registro/registroView";
        try {
            registroService.registrarPersonaYUsuario(registroDto);
            redirectAttributes.addFlashAttribute("mensajeExito", "Registro completado. Ya puedes iniciar sesión.");
            destino = "redirect:/login";
        } catch (ValidacionException e) {
            String mensaje = "";
            if (e.getMessage() != null) {
                mensaje = e.getMessage();
            }
            String campo = e.getCampo();
            if (campo != null && !campo.isBlank()) {
                bindingResult.rejectValue(campo, "error." + campo, mensaje);
            } else {
                String mensajeMinusculas = mensaje.toLowerCase();
                if (mensajeMinusculas.contains("correo") || mensajeMinusculas.contains("email")) {
                    bindingResult.rejectValue("email", "error.email", mensaje);
                } else if (mensajeMinusculas.contains("nombre de usuario") || mensajeMinusculas.contains("usuario")) {
                    bindingResult.rejectValue("nombreUsuario", "error.nombreUsuario", mensaje);
                } else {
                    model.addAttribute("errorValidacion", mensaje);
                }
            }
            model.addAttribute("registroDto", registroDto);
        }
        return destino;
    }
}