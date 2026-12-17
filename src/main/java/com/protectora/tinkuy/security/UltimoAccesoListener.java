package com.protectora.tinkuy.security;

import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UltimoAccesoListener {

    private final UsuarioRepository usuarioRepository;

    @EventListener
    @Transactional
    public void alIniciarSesion(AuthenticationSuccessEvent event) {
        String nombreUsuario = event.getAuthentication().getName();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            LocalDateTime ahora = LocalDateTime.now();
            usuario.setFechaUltimoAcceso(ahora);
            usuarioRepository.save(usuario);
        }
    }
}