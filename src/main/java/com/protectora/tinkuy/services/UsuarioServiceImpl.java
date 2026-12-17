package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.UsuarioMapper;
import com.protectora.tinkuy.repositories.PersonaRepository;
import com.protectora.tinkuy.repositories.RolRepository;
import com.protectora.tinkuy.repositories.UsuarioRepository;
import com.protectora.tinkuy.repositories.UsuarioRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    @Override
    public List<Usuario> obtenerTodos() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return usuarios;
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isEmpty()) {
            throw new RecursoNoEncontradoException("No se ha encontrado el usuario");
        }
        Usuario usuario = usuarioOptional.get();
        return usuario;
    }

    @Override
    public DetalleUsuarioAdminDto obtenerDetalleAdmin(Long id) {
        Usuario usuario = obtenerPorId(id);
        List<UsuarioRol> asignacionesRoles = usuarioRolRepository.findAllConRolByUsuarioId(id);
        DetalleUsuarioAdminDto detalle = usuarioMapper.toDetalleAdminDto(usuario);
        usuarioMapper.completarDetalleAdmin(usuario, asignacionesRoles, detalle);
        return detalle;
    }

    @Override
    public List<Usuario> obtenerResultadoFiltrosAdmin(FiltrosUsuariosAdminDto filtrosDto) {
        List<Usuario> todos = obtenerTodos();
        List<UsuarioRol> asignaciones = usuarioRolRepository.findAllConUsuarioYRol();
        List<Usuario> filtrados = new ArrayList<>();
        String rol = "";
        String vinculoPersona = "";
        String situacion = "";
        String estado = "";
        if (filtrosDto != null) {
            if (filtrosDto.getRol() != null) {
                rol = filtrosDto.getRol().trim();
            }
            if (filtrosDto.getVinculoPersona() != null) {
                vinculoPersona = filtrosDto.getVinculoPersona().trim();
            }
            if (filtrosDto.getSituacion() != null) {
                situacion = filtrosDto.getSituacion().trim();
            }
            if (filtrosDto.getEstado() != null) {
                estado = filtrosDto.getEstado().trim();
            }
        }
        if (todos != null) {
            for (Usuario usuario : todos) {
                if (usuario != null) {
                    if (cumpleFiltros(usuario, rol, vinculoPersona, situacion, estado, asignaciones)) {
                        filtrados.add(usuario);
                    }
                }
            }
        }
        return filtrados;
    }

    @Override
    public EstadisticasUsuariosAdminDto obtenerEstadisticasAdmin() {
        long total = usuarioRepository.count();
        long activos = usuarioRepository.countByActivoTrue();
        long vigentes = usuarioRepository.countByFechaBajaIsNull();
        long vinculados = usuarioRepository.countByPersonaIsNotNull();
        EstadisticasUsuariosAdminDto estadisticas = new EstadisticasUsuariosAdminDto(total, activos, vigentes, vinculados);
        return estadisticas;
    }

    @Override
    @Transactional
    public Usuario crearUsuario(String nombreUsuario, String passwordPlano, boolean activo, Long personaId) {
        String usernameNormalizado = normalizarUsername(nombreUsuario);
        validarUsernameUnico(usernameNormalizado, null);
        if (passwordPlano == null || passwordPlano.isBlank()) {
            throw new ValidacionException("password", "Debes indicar una contraseña");
        }
        LocalDateTime ahora = LocalDateTime.now();
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(usernameNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(passwordPlano));
        usuario.setActivo(activo);
        usuario.setFechaCreacion(ahora);
        usuario = usuarioRepository.save(usuario);
        if (personaId != null) {
            Persona persona = obtenerPersonaPorId(personaId);
            vincularPersona(usuario, persona);
            usuario = usuarioRepository.save(usuario);
        }
        return usuario;
    }

    @Override
    @Transactional
    public Usuario crearUsuarioDesdeFormulario(UsuarioNuevoDto dto) {
        if (dto == null) {
            throw new ValidacionException("usuario", "Los datos del usuario son obligatorios");
        }
        String usernameNormalizado = normalizarUsername(dto.getNombreUsuario());
        validarUsernameUnico(usernameNormalizado, null);
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new ValidacionException("password", "Debes indicar una contraseña");
        }
        if (dto.getRolIds() == null || dto.getRolIds().isEmpty()) {
            throw new ValidacionException("rolIds", "Selecciona al menos un rol");
        }
        String emailNormalizado = null;
        if (dto.isCrearPersona()) {
            validarDatosMinimosPersona(dto);
            emailNormalizado = dto.getEmail().trim().toLowerCase(Locale.ROOT);
            if (personaRepository.existsByEmailIgnoreCase(emailNormalizado)) {
                throw new ValidacionException("email", "Ya existe una persona registrada con este correo electrónico");
            }
        }
        LocalDateTime ahora = LocalDateTime.now();
        Usuario usuario = usuarioMapper.toEntidadUsuario(dto);
        usuario.setNombreUsuario(usernameNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        usuario.setActivo(dto.isActivo());
        usuario.setFechaCreacion(ahora);
        if (dto.isCrearPersona()) {
            Persona persona = usuarioMapper.toEntidadPersona(dto);
            persona.setNombre(dto.getNombre().trim());
            persona.setApellido1(dto.getApellido1().trim());
            String apellido2Limpio = limpiarOpcional(dto.getApellido2());
            persona.setApellido2(apellido2Limpio);
            String prefijoLimpio = limpiarOpcional(dto.getPrefijoPais());
            persona.setPrefijoPais(prefijoLimpio);
            String telefonoLimpio = limpiarOpcional(dto.getTelefono());
            persona.setTelefono(telefonoLimpio);
            persona.setEmail(emailNormalizado);
            Persona personaGuardada = personaRepository.save(persona);
            vincularPersona(usuario, personaGuardada);
        }
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        List<Rol> roles = rolRepository.findAllById(dto.getRolIds());
        if (roles.size() != dto.getRolIds().size()) {
            throw new ValidacionException("rolIds", "Uno o más roles seleccionados no son válidos");
        }
        for (Rol rol : roles) {
            UsuarioRol usuarioRol = new UsuarioRol();
            usuarioRol.setUsuario(usuarioGuardado);
            usuarioRol.setRol(rol);
            UsuarioRolId idCompuesto = new UsuarioRolId(usuarioGuardado.getId(), rol.getId());
            usuarioRol.setId(idCompuesto);
            usuarioRolRepository.save(usuarioRol);
        }
        return usuarioGuardado;
    }

    @Override
    @Transactional
    public Usuario editarUsuario(UsuarioEdicionDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new ValidacionException("usuario", "Los datos de edición del usuario son obligatorios");
        }
        Usuario usuario = obtenerPorId(dto.getId());
        String usernameNormalizado = normalizarUsername(dto.getNombreUsuario());
        validarUsernameUnico(usernameNormalizado, usuario.getId());
        Usuario resultado = null;
        if (usuario.getFechaBaja() != null) {
            usuario.setNombreUsuario(usernameNormalizado);
            usuario.setActivo(false);
            usuario.setFechaActualizacion(LocalDateTime.now());
            resultado = usuarioRepository.save(usuario);
        } else {
            if (dto.getRolIds() == null || dto.getRolIds().isEmpty()) {
                throw new ValidacionException("rolIds", "Selecciona al menos un rol");
            }
            if (!dto.isActivo()) {
                validarNoEsUnicoAdministradorActivo(usuario.getId(), "No se puede desactivar al único usuario administrador activo");
            }
            List<Rol> rolesSeleccionados = rolRepository.findAllById(dto.getRolIds());
            if (rolesSeleccionados.size() != dto.getRolIds().size()) {
                throw new ValidacionException("rolIds", "Uno o más roles seleccionados no son válidos");
            }
            validarNoQuitarUnicoAdministrador(usuario.getId(), rolesSeleccionados);
            usuarioMapper.actualizarUsuarioDesdeEdicion(dto, usuario);
            usuario.setNombreUsuario(usernameNormalizado);
            usuario.setFechaActualizacion(LocalDateTime.now());
            sincronizarRolesUsuario(usuario, rolesSeleccionados);
            resultado = usuarioRepository.save(usuario);
        }
        return resultado;
    }

    @Override
    @Transactional
    public Usuario darDeBaja(Long id) {
        Usuario usuario = obtenerPorId(id);
        if (usuario.getFechaBaja() != null) {
            throw new ValidacionException("usuario", "El usuario ya está dado de baja y la operación es irreversible");
        }
        validarNoEsUnicoAdministradorActivo(id, "No se puede dar de baja al único usuario administrador activo");
        LocalDateTime ahora = LocalDateTime.now();
        usuario.setActivo(false);
        usuario.setFechaBaja(ahora);
        usuario.setFechaActualizacion(ahora);
        Usuario guardado = usuarioRepository.save(usuario);
        return guardado;
    }

    private void validarNoEsUnicoAdministradorActivo(Long usuarioId, String mensajeError) {
        if (usuarioId != null) {
            List<UsuarioRol> todasAsignaciones = usuarioRolRepository.findAllConUsuarioYRol();
            if (todasAsignaciones != null) {
                boolean usuarioTieneRolAdmin = false;
                Set<Long> administradoresActivosIds = new HashSet<>();
                for (UsuarioRol asignacion : todasAsignaciones) {
                    if (asignacion != null && asignacion.getRol() != null && asignacion.getUsuario() != null) {
                        if (esRolAdministrador(asignacion.getRol())) {
                            Long idAsignado = asignacion.getUsuario().getId();
                            if (idAsignado != null) {
                                if (usuarioId.equals(idAsignado)) {
                                    usuarioTieneRolAdmin = true;
                                }
                                if (asignacion.getUsuario().isActivo()) {
                                    administradoresActivosIds.add(idAsignado);
                                }
                            }
                        }
                    }
                }
                if (usuarioTieneRolAdmin) {
                    if (administradoresActivosIds.size() <= 1) {
                        throw new ValidacionException("activo", mensajeError);
                    }
                }
            }
        }
    }

    private void validarNoQuitarUnicoAdministrador(Long usuarioId, List<Rol> rolesSeleccionados) {
        if (usuarioId != null) {
            List<UsuarioRol> todasAsignaciones = usuarioRolRepository.findAllConUsuarioYRol();
            if (todasAsignaciones != null) {
                boolean usuarioEraAdmin = false;
                Set<Long> administradoresActivosIds = new HashSet<>();
                for (UsuarioRol asignacion : todasAsignaciones) {
                    if (asignacion != null && asignacion.getRol() != null && asignacion.getUsuario() != null) {
                        if (esRolAdministrador(asignacion.getRol())) {
                            Long idAsignado = asignacion.getUsuario().getId();
                            if (idAsignado != null) {
                                if (usuarioId.equals(idAsignado)) {
                                    usuarioEraAdmin = true;
                                }
                                if (asignacion.getUsuario().isActivo()) {
                                    administradoresActivosIds.add(idAsignado);
                                }
                            }
                        }
                    }
                }
                boolean sigueTeniendoRolAdmin = false;
                if (rolesSeleccionados != null) {
                    for (Rol rolNuevo : rolesSeleccionados) {
                        if (esRolAdministrador(rolNuevo)) {
                            sigueTeniendoRolAdmin = true;
                        }
                    }
                }
                if (usuarioEraAdmin && !sigueTeniendoRolAdmin) {
                    if (administradoresActivosIds.size() <= 1) {
                        throw new ValidacionException(
                                "rolIds",
                                "No se puede eliminar el rol de administrador porque es el único usuario activo con este rol en el sistema"
                        );
                    }
                }
            }
        }
    }

    private boolean esRolAdministrador(Rol rol) {
        boolean esAdmin = false;
        if (rol != null && rol.getNombre() != null) {
            String nombreMayusculas = rol.getNombre().trim().toUpperCase();
            boolean coincideExacto = false;
            if ("ADMIN".equals(nombreMayusculas) || "ROLE_ADMIN".equals(nombreMayusculas)) {
                coincideExacto = true;
            }
            boolean contieneAdmin = false;
            if (nombreMayusculas.indexOf("ADMIN") != -1) {
                contieneAdmin = true;
            }
            if (coincideExacto || contieneAdmin) {
                esAdmin = true;
            }
        }
        return esAdmin;
    }

    @Override
    @Transactional
    public void cambiarPassword(PasswordDto dto, boolean exigirPasswordActual) {
        if (dto == null) {
            throw new ValidacionException("password", "Los datos para cambiar la contraseña son obligatorios");
        }
        Usuario usuario = obtenerPorId(dto.getUsuarioId());
        if (usuario.getFechaBaja() != null) {
            throw new ValidacionException("usuario", "No se puede cambiar la contraseña de un usuario dado de baja");
        }
        if (exigirPasswordActual) {
            if (dto.getPasswordActual() == null || dto.getPasswordActual().isBlank()) {
                throw new ValidacionException("passwordActual", "La contraseña actual no es correcta");
            }
            if (!passwordEncoder.matches(dto.getPasswordActual(), usuario.getPasswordHash())) {
                throw new ValidacionException("passwordActual", "La contraseña actual no es correcta");
            }
        }
        if (dto.getNuevaPassword() == null || dto.getNuevaPassword().isBlank()) {
            throw new ValidacionException("nuevaPassword", "La nueva contraseña es obligatoria");
        }
        if (!dto.getNuevaPassword().equals(dto.getConfirmarPassword())) {
            throw new ValidacionException("confirmarPassword", "Las contraseñas no coinciden");
        }
        usuario.setPasswordHash(passwordEncoder.encode(dto.getNuevaPassword()));
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void vincularPersona(Usuario usuario, Persona persona) {
        if (usuario == null || persona == null) {
            throw new ValidacionException("persona", "Es necesario una persona y un usuario para crear una vinculación entre ambos");
        }
        Persona personaActual = usuario.getPersona();
        if (personaActual != null) {
            if (!personaActual.getId().equals(persona.getId())) {
                throw new ValidacionException("personaId", "La relación entre el usuario y la persona no se puede modificar una vez establecida");
            }
        }
        if (personaActual == null) {
            validarPersonaLibre(persona.getId(), usuario.getId());
            usuario.setPersona(persona);
        }
    }

    private void sincronizarRolesUsuario(Usuario usuario, List<Rol> rolesObjetivo) {
        List<UsuarioRol> actuales = usuarioRolRepository.findAllConRolByUsuarioId(usuario.getId());
        if (actuales != null) {
            for (UsuarioRol asignacion : actuales) {
                if (asignacion != null && asignacion.getRol() != null && asignacion.getRol().getId() != null) {
                    Long rolActualId = asignacion.getRol().getId();
                    if (!contieneRolConId(rolesObjetivo, rolActualId)) {
                        usuarioRolRepository.delete(asignacion);
                    }
                }
            }
        }
        if (rolesObjetivo != null) {
            for (Rol rol : rolesObjetivo) {
                if (rol != null && rol.getId() != null) {
                    if (!asignacionesContienenRolConId(actuales, rol.getId())) {
                        UsuarioRol nuevaAsignacion = new UsuarioRol();
                        nuevaAsignacion.setUsuario(usuario);
                        nuevaAsignacion.setRol(rol);
                        UsuarioRolId nuevoId = new UsuarioRolId(usuario.getId(), rol.getId());
                        nuevaAsignacion.setId(nuevoId);
                        usuarioRolRepository.save(nuevaAsignacion);
                    }
                }
            }
        }
        usuarioRolRepository.flush();
    }

    private boolean contieneRolConId(List<Rol> roles, Long rolId) {
        boolean encontrado = false;
        if (roles != null && rolId != null) {
            for (Rol rol : roles) {
                if (rol != null && rol.getId() != null && rol.getId().equals(rolId)) {
                    encontrado = true;
                }
            }
        }
        return encontrado;
    }

    private boolean asignacionesContienenRolConId(List<UsuarioRol> asignaciones, Long rolId) {
        boolean encontrado = false;
        if (asignaciones != null && rolId != null) {
            for (UsuarioRol asignacion : asignaciones) {
                if (asignacion != null && asignacion.getRol() != null && rolId.equals(asignacion.getRol().getId())) {
                    encontrado = true;
                }
            }
        }
        return encontrado;
    }

    private void validarDatosMinimosPersona(UsuarioNuevoDto dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank()) {
            throw new ValidacionException("nombre", "El nombre es obligatorio");
        }
        if (dto.getApellido1() == null || dto.getApellido1().isBlank()) {
            throw new ValidacionException("apellido1", "El primer apellido es obligatorio");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new ValidacionException("email", "El correo electrónico es obligatorio");
        }
    }

    private String limpiarOpcional(String valor) {
        String resultado = "";
        if (valor != null && !valor.isBlank()) {
            resultado = valor.trim();
        }
        return resultado;
    }

    private Persona obtenerPersonaPorId(Long personaId) {
        Optional<Persona> personaOptional = personaRepository.findById(personaId);
        if (personaOptional.isEmpty()) {
            throw new RecursoNoEncontradoException("No se ha encontrado la persona");
        }
        Persona persona = personaOptional.get();
        return persona;
    }

    private void validarPersonaLibre(Long personaId, Long usuarioActualId) {
        Optional<Usuario> usuarioConPersonaOptional = usuarioRepository.findByPersona_Id(personaId);
        if (usuarioConPersonaOptional.isPresent()) {
            Usuario otroUsuario = usuarioConPersonaOptional.get();
            if (usuarioActualId == null || !otroUsuario.getId().equals(usuarioActualId)) {
                throw new ValidacionException("personaId", "Esa persona ya está vinculada a otro usuario");
            }
        }
    }

    private boolean cumpleFiltros(
            Usuario usuario,
            String rol,
            String vinculoPersona,
            String situacion,
            String estado,
            List<UsuarioRol> asignaciones
    ) {
        boolean cumple = true;
        if (rol != null && !rol.isBlank()) {
            boolean rolCoincide = false;
            if (asignaciones != null) {
                for (UsuarioRol asignacion : asignaciones) {
                    if (asignacion != null && asignacion.getUsuario() != null && asignacion.getRol() != null) {
                        Long idAsignado = asignacion.getUsuario().getId();
                        Long idUsuario = usuario.getId();
                        if (idAsignado != null && idAsignado.equals(idUsuario)) {
                            String nombreRol = asignacion.getRol().getNombre();
                            if (rol.equalsIgnoreCase(nombreRol)) {
                                rolCoincide = true;
                            }
                        }
                    }
                }
            }
            if (!rolCoincide) {
                cumple = false;
            }
        }
        if (vinculoPersona != null && !vinculoPersona.isBlank()) {
            if ("VINCULADO".equalsIgnoreCase(vinculoPersona) && usuario.getPersona() == null) {
                cumple = false;
            }
            if ("SIN_VINCULAR".equalsIgnoreCase(vinculoPersona) && usuario.getPersona() != null) {
                cumple = false;
            }
        }
        if (situacion != null && !situacion.isBlank()) {
            if ("ACTIVO".equalsIgnoreCase(situacion) && !usuario.isActivo()) {
                cumple = false;
            }
            if ("INACTIVO".equalsIgnoreCase(situacion) && usuario.isActivo()) {
                cumple = false;
            }
            if ("DESACTIVADO".equalsIgnoreCase(situacion) && usuario.isActivo()) {
                cumple = false;
            }
        }
        if (estado != null && !estado.isBlank()) {
            if ("VIGENTE".equalsIgnoreCase(estado) && usuario.getFechaBaja() != null) {
                cumple = false;
            }
            if ("VIGENTES".equalsIgnoreCase(estado) && usuario.getFechaBaja() != null) {
                cumple = false;
            }
            if ("DADO_DE_BAJA".equalsIgnoreCase(estado) && usuario.getFechaBaja() == null) {
                cumple = false;
            }
            if ("DADOS_DE_BAJA".equalsIgnoreCase(estado) && usuario.getFechaBaja() == null) {
                cumple = false;
            }
        }
        return cumple;
    }

    private String normalizarUsername(String usernameCrudo) {
        if (usernameCrudo == null || usernameCrudo.isBlank()) {
            throw new ValidacionException("nombreUsuario", "El nombre de usuario es obligatorio");
        }
        String usernameNormalizado = usernameCrudo.trim();
        return usernameNormalizado;
    }

    private void validarUsernameUnico(String nombreUsuario, Long usuarioActualId) {
        Optional<Usuario> usuarioExistenteOptional = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if (usuarioExistenteOptional.isPresent()) {
            Usuario existente = usuarioExistenteOptional.get();
            if (usuarioActualId == null || !usuarioActualId.equals(existente.getId())) {
                throw new ValidacionException("nombreUsuario", "Ya existe un usuario con ese nombre de usuario");
            }
        }
    }
}