package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Rol;
import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.entities.UsuarioRol;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.UsuarioMapper;
import com.protectora.tinkuy.repositories.RolRepository;
import com.protectora.tinkuy.repositories.UsuarioRolRepository;
import com.protectora.tinkuy.services.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RequestMapping("/usuario")
@Controller
public class UsuarioController {

    private static final String RUTA_VISTA = "usuarios/";
    private static final String VISTA_LISTADO = RUTA_VISTA + "usuarioListadoAdminView";
    private static final String VISTA_DETALLE = RUTA_VISTA + "usuarioDetalleAdminView";
    private static final String VISTA_NUEVO_EDITAR = RUTA_VISTA + "usuarioNuevoAdminView";
    private static final String VISTA_EDITAR = RUTA_VISTA + "usuarioEditarAdminView";
    private static final String VISTA_CAMBIAR_PASSWORD = RUTA_VISTA + "usuarioEditarPasswordAdminView";
    private static final String REDIRECT_LISTADO = "redirect:/usuario/";

    private final UsuarioService usuarioService;
    private final UsuarioRolRepository usuarioRolRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;

    @ModelAttribute
    public void cargarDatosComunes(Model model) {
        model.addAttribute("seccionActiva", "usuarios");
    }

    @GetMapping("/")
    public String showListadoUsuarioAdmin(Model model) {
        FiltrosUsuariosAdminDto filtrosInicialesDto = new FiltrosUsuariosAdminDto();
        List<Usuario> usuariosFiltrados = usuarioService.obtenerResultadoFiltrosAdmin(filtrosInicialesDto);
        String vista = renderizarListado(model, usuariosFiltrados, filtrosInicialesDto);
        return vista;
    }

    @GetMapping("/filtros")
    public String procesarFiltros(@ModelAttribute("usuarioFiltroDto") FiltrosUsuariosAdminDto filtrosDto, Model model) {
        List<Usuario> usuariosFiltrados = usuarioService.obtenerResultadoFiltrosAdmin(filtrosDto);
        String vista = renderizarListado(model, usuariosFiltrados, filtrosDto);
        return vista;
    }

    @GetMapping("/nuevo")
    public String showNuevoUsuarioAdmin(Model model) {
        UsuarioNuevoDto formularioDto = new UsuarioNuevoDto();
        formularioDto.setActivo(true);
        model.addAttribute("usuarioDto", formularioDto);
        List<Rol> roles = rolRepository.findAll();
        model.addAttribute("rolesDisponibles", roles);
        return VISTA_NUEVO_EDITAR;
    }

    @PostMapping("/nuevo")
    public String procesarNuevoUsuarioAdmin(
            @Valid @ModelAttribute("usuarioDto") UsuarioNuevoDto formularioDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String destino = VISTA_NUEVO_EDITAR;
        if (formularioDto.getPassword() == null || formularioDto.getPassword().isBlank()) {
            bindingResult.rejectValue("password", "NotBlank.password", "La contraseña es obligatoria");
        }
        if (formularioDto.isCrearPersona()) {
            if (formularioDto.getNombre() == null || formularioDto.getNombre().isBlank()) {
                bindingResult.rejectValue("nombre", "NotBlank.nombre", "El nombre es obligatorio");
            }
            if (formularioDto.getApellido1() == null || formularioDto.getApellido1().isBlank()) {
                bindingResult.rejectValue("apellido1", "NotBlank.apellido1", "El primer apellido es obligatorio ");
            }
            if (formularioDto.getEmail() == null || formularioDto.getEmail().isBlank()) {
                bindingResult.rejectValue("email", "NotBlank.email", "El correo electrónico es obligatorio");
            }
        }
        if (bindingResult.hasErrors()) {
            List<Rol> roles = rolRepository.findAll();
            model.addAttribute("rolesDisponibles", roles);
        } else {
            try {
                Usuario creado = usuarioService.crearUsuarioDesdeFormulario(formularioDto);
                redirectAttributes.addFlashAttribute("mensajeExito", "Usuario creado correctamente");
                Persona personaVinculada = creado.getPersona();
                if (personaVinculada != null && personaVinculada.getId() != null) {
                    String nombreCompleto = personaVinculada.getNombre() + " " + personaVinculada.getApellido1();
                    redirectAttributes.addFlashAttribute("personaCreadaId", personaVinculada.getId());
                    redirectAttributes.addFlashAttribute("personaCreadaNombre", nombreCompleto);
                    destino = "redirect:/usuario/" + creado.getId();
                } else {
                    destino = REDIRECT_LISTADO;
                }
            } catch (ValidacionException ex) {
                aplicarErrorValidacion(bindingResult, ex);
                List<Rol> roles = rolRepository.findAll();
                model.addAttribute("rolesDisponibles", roles);
            }
        }
        return destino;
    }

    @GetMapping("/{id}")
    public String showDetalleUsuarioAdmin(@PathVariable Long id, Model model) {
        DetalleUsuarioAdminDto usuario = usuarioService.obtenerDetalleAdmin(id);
        model.addAttribute("usuario", usuario);
        return VISTA_DETALLE;
    }

    @GetMapping("/{id}/editar")
    public String showEditarUsuarioAdmin(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        List<UsuarioRol> asignaciones = usuarioRolRepository.findAllConRolByUsuarioId(id);
        List<Long> rolIdsActuales = new ArrayList<>();
        if (asignaciones != null) {
            for (UsuarioRol asignacion : asignaciones) {
                if (asignacion != null && asignacion.getRol() != null && asignacion.getRol().getId() != null) {
                    rolIdsActuales.add(asignacion.getRol().getId());
                }
            }
        }
        UsuarioEdicionDto edicionDto = new UsuarioEdicionDto();
        edicionDto.setId(usuario.getId());
        edicionDto.setNombreUsuario(usuario.getNombreUsuario());
        edicionDto.setActivo(usuario.isActivo());
        edicionDto.setRolIds(rolIdsActuales);
        model.addAttribute("usuarioEdicionDto", edicionDto);
        List<Rol> roles = rolRepository.findAll();
        model.addAttribute("rolesDisponibles", roles);
        model.addAttribute("usuarioId", id);
        boolean dadoDeBaja = false;
        if (usuario.getFechaBaja() != null) {
            dadoDeBaja = true;
        }
        model.addAttribute("usuarioDadoDeBaja", dadoDeBaja);
        return VISTA_EDITAR;
    }

    @PostMapping("/{id}/editar")
    public String procesarEditarUsuarioAdmin(
            @PathVariable Long id,
            @Valid @ModelAttribute("usuarioEdicionDto") UsuarioEdicionDto edicionDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String destino = VISTA_EDITAR;
        Usuario usuarioActual = usuarioService.obtenerPorId(id);
        boolean dadoDeBaja = false;
        if (usuarioActual.getFechaBaja() != null) {
            dadoDeBaja = true;
        }
        edicionDto.setId(id);
        if (dadoDeBaja) {
            edicionDto.setActivo(false);
        }
        if (bindingResult.hasErrors()) {
            List<Rol> roles = rolRepository.findAll();
            model.addAttribute("rolesDisponibles", roles);
            model.addAttribute("usuarioId", id);
            model.addAttribute("usuarioDadoDeBaja", dadoDeBaja);
        } else {
            try {
                usuarioService.editarUsuario(edicionDto);
                redirectAttributes.addFlashAttribute("mensajeExito", "Usuario actualizado correctamente");
                destino = REDIRECT_LISTADO;
            } catch (ValidacionException ex) {
                aplicarErrorValidacion(bindingResult, ex);
                List<Rol> roles = rolRepository.findAll();
                model.addAttribute("rolesDisponibles", roles);
                model.addAttribute("usuarioId", id);
                model.addAttribute("usuarioDadoDeBaja", dadoDeBaja);
            }
        }
        return destino;
    }

    @PostMapping("/{id}/baja")
    public String procesarDarDeBajaUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        String destino = "redirect:/usuario/" + id;
        try {
            usuarioService.darDeBaja(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Usuario dado de baja correctamente");
        } catch (ValidacionException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return destino;
    }

    @GetMapping("/{id}/password")
    public String showCambiarPasswordAdmin(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        boolean dadoDeBaja = false;
        if (usuario.getFechaBaja() != null) {
            dadoDeBaja = true;
        }
        PasswordDto passwordDto = new PasswordDto();
        passwordDto.setUsuarioId(usuario.getId());
        model.addAttribute("passwordDto", passwordDto);
        model.addAttribute("usuarioId", id);
        model.addAttribute("nombreUsuario", usuario.getNombreUsuario());
        model.addAttribute("usuarioDadoDeBaja", dadoDeBaja);
        return VISTA_CAMBIAR_PASSWORD;
    }

    @PostMapping("/{id}/password")
    public String procesarCambiarPasswordAdmin(
            @PathVariable Long id,
            @Valid @ModelAttribute("passwordDto") PasswordDto passwordDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String destino = VISTA_CAMBIAR_PASSWORD;
        Usuario usuario = usuarioService.obtenerPorId(id);
        boolean dadoDeBaja = false;
        if (usuario.getFechaBaja() != null) {
            dadoDeBaja = true;
        }
        passwordDto.setUsuarioId(id);
        if (dadoDeBaja) {
            bindingResult.reject("usuario.dadoDeBaja", "Este usuario está dado de baja. No se puede cambiar su contraseña.");
        }
        if (!bindingResult.hasErrors()) {
            try {
                usuarioService.cambiarPassword(passwordDto, false);
                redirectAttributes.addFlashAttribute("mensajeExito", "Contraseña actualizada correctamente");
                destino = "redirect:/usuario/" + id;
            } catch (ValidacionException ex) {
                aplicarErrorValidacion(bindingResult, ex);
            }
        }
        if (destino.equals(VISTA_CAMBIAR_PASSWORD)) {
            model.addAttribute("usuarioId", id);
            model.addAttribute("nombreUsuario", usuario.getNombreUsuario());
            model.addAttribute("usuarioDadoDeBaja", dadoDeBaja);
        }
        return destino;
    }

    private void aplicarErrorValidacion(BindingResult bindingResult, ValidacionException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            bindingResult.rejectValue(ex.getCampo(), "error.validacion", ex.getMessage());
        } else {
            bindingResult.reject("error.validacion", ex.getMessage());
        }
    }

    private String renderizarListado(Model model, List<Usuario> usuarios, FiltrosUsuariosAdminDto filtrosDto) {
        Map<Long, List<String>> rolesPorUsuario = obtenerRolesPorUsuario(usuarios);
        List<ListadoUsuariosAdminDto> usuariosTablaDto = construirListadoDto(usuarios, rolesPorUsuario);
        EstadisticasUsuariosAdminDto estadisticas = usuarioService.obtenerEstadisticasAdmin();
        List<Rol> rolesDisponibles = rolRepository.findAll();
        model.addAttribute("usuariosTablaDto", usuariosTablaDto);
        model.addAttribute("usuarioFiltroDto", filtrosDto);
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("rolesDisponibles", rolesDisponibles);
        return VISTA_LISTADO;
    }

    private Map<Long, List<String>> obtenerRolesPorUsuario(List<Usuario> usuarios) {
        Map<Long, List<String>> mapaRoles = new HashMap<>();
        List<Long> usuarioIds = extraerUsuarioIds(usuarios);
        if (!usuarioIds.isEmpty()) {
            List<UsuarioRol> asignaciones = usuarioRolRepository.findAllConUsuarioYRol();
            if (asignaciones != null) {
                for (UsuarioRol asignacion : asignaciones) {
                    if (asignacion != null && asignacion.getUsuario() != null && asignacion.getRol() != null) {
                        Long usuarioId = asignacion.getUsuario().getId();
                        Rol rol = asignacion.getRol();
                        String nombreRol = rol.getNombre();
                        if (usuarioId != null && usuarioIds.contains(usuarioId) && nombreRol != null && !nombreRol.isBlank()) {
                            List<String> rolesActuales = mapaRoles.get(usuarioId);
                            if (rolesActuales == null) {
                                rolesActuales = new ArrayList<>();
                                mapaRoles.put(usuarioId, rolesActuales);
                            }
                            if (!rolesActuales.contains(nombreRol)) {
                                rolesActuales.add(nombreRol);
                            }
                        }
                    }
                }
            }
        }
        return mapaRoles;
    }

    private List<Long> extraerUsuarioIds(List<Usuario> usuarios) {
        List<Long> ids = new ArrayList<>();
        if (usuarios != null) {
            for (Usuario usuario : usuarios) {
                if (usuario != null && usuario.getId() != null) {
                    if (!ids.contains(usuario.getId())) {
                        ids.add(usuario.getId());
                    }
                }
            }
        }
        return ids;
    }

    private List<ListadoUsuariosAdminDto> construirListadoDto(List<Usuario> usuarios, Map<Long, List<String>> rolesPorUsuario) {
        List<ListadoUsuariosAdminDto> listaDto = new ArrayList<>();
        if (usuarios != null) {
            for (Usuario usuario : usuarios) {
                if (usuario != null) {
                    ListadoUsuariosAdminDto filaDto = usuarioMapper.toListadoAdminDto(usuario);
                    List<String> roles = obtenerRolesDeUsuario(usuario.getId(), rolesPorUsuario);
                    filaDto.setRoles(roles);
                    listaDto.add(filaDto);
                }
            }
        }
        return listaDto;
    }

    private List<String> obtenerRolesDeUsuario(Long usuarioId, Map<Long, List<String>> rolesPorUsuario) {
        List<String> roles = new ArrayList<>();
        if (usuarioId != null && rolesPorUsuario != null) {
            List<String> encontrados = rolesPorUsuario.get(usuarioId);
            if (encontrados != null) {
                roles.addAll(encontrados);
            }
        }
        return roles;
    }
}