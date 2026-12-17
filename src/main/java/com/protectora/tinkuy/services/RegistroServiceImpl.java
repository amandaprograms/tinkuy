package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.RegistroPersonaUsuarioDto;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Rol;
import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.entities.UsuarioRol;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.RegistroPersonaUsuarioMapper;
import com.protectora.tinkuy.repositories.PersonaRepository;
import com.protectora.tinkuy.repositories.RolRepository;
import com.protectora.tinkuy.repositories.UsuarioRepository;
import com.protectora.tinkuy.repositories.UsuarioRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistroServiceImpl implements RegistroService {

    private static final String ROL_POR_DEFECTO = "USUARIO";
    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final RegistroPersonaUsuarioMapper registroMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Usuario registrarPersonaYUsuario(RegistroPersonaUsuarioDto dto) {
        if (dto == null) {
            throw new ValidacionException("nombre", "Los datos de registro son obligatorios");
        }

        String nombre = limpiar(dto.getNombre());
        String apellido1 = limpiar(dto.getApellido1());
        String email = limpiar(dto.getEmail()).toLowerCase(Locale.ROOT);
        String nombreUsuario = limpiar(dto.getNombreUsuario());
        String password = dto.getPassword();
        String confirmarPassword = dto.getConfirmarPassword();

        if (nombre.isEmpty()) {
            throw new ValidacionException("nombre", "El nombre es obligatorio");
        }

        if (apellido1.isEmpty()) {
            throw new ValidacionException("apellido1", "El primer apellido es obligatorio");
        }

        if (email.isEmpty() || !email.contains("@")) {
            throw new ValidacionException("email", "Introduce un correo electrónico válido");
        }

        if (nombreUsuario.isEmpty() || nombreUsuario.length() < 3) {
            throw new ValidacionException("nombreUsuario", "El nombre de usuario debe tener al menos 3 caracteres");
        }

        if (password == null || password.length() < 8) {
            throw new ValidacionException("password", "La contraseña debe tener al menos 8 caracteres");
        }

        if (!password.equals(confirmarPassword)) {
            throw new ValidacionException("confirmarPassword", "Las contraseñas no coinciden");
        }

        if (!dto.isConsentimientoRgpd()) {
            throw new ValidacionException("consentimientoRgpd", "Debes aceptar la política de privacidad (RGPD)");
        }

        if (usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario).isPresent()) {
            throw new ValidacionException("nombreUsuario", "Ese nombre de usuario ya está en uso");
        }

        if (usuarioRepository.existsByPersona_EmailIgnoreCase(email) || personaRepository.existsByEmailIgnoreCase(email)) {
            throw new ValidacionException("email", "Ya existe una cuenta registrada con ese correo");
        }

        Optional<Rol> rolOpt = rolRepository.findByNombre(ROL_POR_DEFECTO);
        if (rolOpt.isEmpty() || !rolOpt.get().isActivo()) {
            throw new IllegalStateException(
                    "No se encontró el rol activo por defecto: " + ROL_POR_DEFECTO
            );
        }
        Rol rolPorDefecto = rolOpt.get();

        Persona persona = registroMapper.toPersona(dto);
        Persona personaGuardada = personaRepository.save(persona);

        Usuario usuario = registroMapper.toUsuario(dto);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setPersona(personaGuardada);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        UsuarioRol usuarioRol = new UsuarioRol();
        usuarioRol.setUsuario(usuarioGuardado);
        usuarioRol.setRol(rolPorDefecto);
        usuarioRolRepository.save(usuarioRol);

        return usuarioGuardado;
    }

    private String limpiar(String valor) {
        String resultado = "";
        if (valor != null) {
            resultado = valor.trim();
        }
        return resultado;
    }
}