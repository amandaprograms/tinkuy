package com.protectora.tinkuy.config;

import com.protectora.tinkuy.entities.Rol;
import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.entities.UsuarioRol;
import com.protectora.tinkuy.entities.UsuarioRolId;
import com.protectora.tinkuy.repositories.RolRepository;
import com.protectora.tinkuy.repositories.UsuarioRepository;
import com.protectora.tinkuy.repositories.UsuarioRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class AdminInitializerConfig {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.seed.secret:}")
    private String adminSeedSecret;

    @Bean
    @Transactional
    public CommandLineRunner initAdminUser() {
        CommandLineRunner runner = new CommandLineRunner() {
            @Override
            public void run(String... args) {
                inicializarAdministrador();
            }
        };
        return runner;
    }

    private void inicializarAdministrador() {
        Optional<Usuario> usuarioExistente = usuarioRepository.findByNombreUsuarioIgnoreCase(adminUsername);
        if (usuarioExistente.isEmpty()) {
            validarSecretoInicial();
            Rol rolAdmin = obtenerRolAdmin();
            LocalDateTime ahora = LocalDateTime.now();
            Usuario usuarioAdmin = new Usuario();
            usuarioAdmin.setNombreUsuario(adminUsername);
            usuarioAdmin.setPasswordHash(passwordEncoder.encode(adminSeedSecret));
            usuarioAdmin.setActivo(true);
            usuarioAdmin.setFechaCreacion(ahora);
            usuarioAdmin.setFechaActualizacion(null);
            usuarioAdmin.setFechaUltimoAcceso(null);
            usuarioAdmin.setFechaBaja(null);
            usuarioAdmin.setPersona(null);
            Usuario usuarioGuardado = usuarioRepository.save(usuarioAdmin);
            UsuarioRolId usuarioRolId = new UsuarioRolId(usuarioGuardado.getId(), rolAdmin.getId());
            UsuarioRol usuarioRol = new UsuarioRol(usuarioRolId, usuarioGuardado, rolAdmin);
            usuarioRolRepository.save(usuarioRol);
        }
    }

    private void validarSecretoInicial() {
        if (adminSeedSecret == null) {
            throw new IllegalStateException("Debe configurarse TINKUY_SEED_KEY");
        }
        if (adminSeedSecret.isBlank()) {
            throw new IllegalStateException("TINKUY_SEED_KEY no puede estar vacio");
        }
    }

    private Rol obtenerRolAdmin() {
        Optional<Rol> rolOptional = rolRepository.findByNombre("ADMIN");
        if (rolOptional.isEmpty()) {
            throw new IllegalStateException("No existe el rol ADMIN en base de datos");
        }
        Rol rolAdmin = rolOptional.get();
        return rolAdmin;
    }
}