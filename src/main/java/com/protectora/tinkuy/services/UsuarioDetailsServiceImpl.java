package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Rol;
import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.entities.UsuarioRol;
import com.protectora.tinkuy.repositories.UsuarioRepository;
import com.protectora.tinkuy.repositories.UsuarioRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String usernameLimpio = normalizar(username);
        Optional<Usuario> usuarioOptional = usuarioRepository.findByNombreUsuarioIgnoreCase(usernameLimpio);

        if (usuarioOptional.isEmpty()) {
            throw new UsernameNotFoundException("Usuario no encontrado");
        }

        Usuario usuario = usuarioOptional.get();
        List<GrantedAuthority> autoridades = obtenerAutoridades(usuario.getId());

        boolean deshabilitado = false;
        if (!usuario.isActivo() || usuario.getFechaBaja() != null) {
            deshabilitado = true;
        }

        UserDetails detalles = User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getPasswordHash())
                .authorities(autoridades)
                .disabled(deshabilitado)
                .build();
        return detalles;
    }

    private String normalizar(String username) {
        String resultado = "";
        if (username != null) {
            resultado = username.trim();
        }
        return resultado;
    }

    private List<GrantedAuthority> obtenerAutoridades(Long usuarioId) {
        List<GrantedAuthority> autoridades = new ArrayList<>();

        if (usuarioId != null) {
            List<UsuarioRol> asignaciones = usuarioRolRepository.findAllConRolByUsuarioId(usuarioId);

            if (asignaciones != null) {
                for (UsuarioRol asignacion : asignaciones) {
                    if (asignacion != null && asignacion.getRol() != null) {
                        Rol rol = asignacion.getRol();
                        String nombreRol = rol.getNombre();

                        if (rol.isActivo() && nombreRol != null && !nombreRol.isBlank()) {
                            String autoridadNombre = asegurarPrefijoRol(nombreRol.trim());
                            SimpleGrantedAuthority autoridad = new SimpleGrantedAuthority(autoridadNombre);

                            if (!autoridades.contains(autoridad)) {
                                autoridades.add(autoridad);
                            }
                        }
                    }
                }
            }
        }

        return autoridades;
    }

    private String asegurarPrefijoRol(String nombreRol) {
        String resultado = nombreRol;
        if (!nombreRol.startsWith("ROLE_")) {
            resultado = "ROLE_" + nombreRol;
        }
        return resultado;
    }
}