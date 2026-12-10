package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Usuario;

import java.util.List;

public interface UsuarioService {

    List<Usuario> obtenerTodos();

    Usuario obtenerPorId(Long id);

    DetalleUsuarioAdminDto obtenerDetalleAdmin(Long id);

    List<Usuario> obtenerResultadoFiltrosAdmin(FiltrosUsuariosAdminDto filtrosDto);

    EstadisticasUsuariosAdminDto obtenerEstadisticasAdmin();

    Usuario crearUsuario(String nombreUsuario, String passwordPlano, boolean activo, Long personaId);

    Usuario crearUsuarioDesdeFormulario(UsuarioNuevoDto dto);

    Usuario editarUsuario(UsuarioEdicionDto dto);

    Usuario darDeBaja(Long id);

    void cambiarPassword(PasswordDto dto, boolean exigirPasswordActual);

    void vincularPersona(Usuario usuario, Persona persona);
}