package com.protectora.tinkuy.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {

        return "session/login";
    }

    @GetMapping("/accessError")
    public String accessError(Model model) {

        model.addAttribute("error", "No tienes permisos para acceder a este recurso.");

        return "error/403";
    }

}
