package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.RegistroPersonaUsuarioDto;
import com.protectora.tinkuy.entities.Usuario;

public interface RegistroService {

    Usuario registrarPersonaYUsuario(RegistroPersonaUsuarioDto dto);
}