package com.protectora.tinkuy.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InformacionController {

    @GetMapping("/nosotros")
    public String mostrarNosotros(Model model) {

        model.addAttribute("seccionActiva", "nosotros");
        return "informacion/nosotrosView";
    }

    @GetMapping("/contacto")
    public String mostrarContacto(Model model) {
        model.addAttribute("seccionActiva", "contacto");
        return "informacion/contactoView";
    }

    @GetMapping("/creditosImagenes")
    public String mostrarCreditosImagenes() {
        return "informacion/creditosImagenesView";
    }
}