package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.DetalleUsuarioAdminDto;
import com.protectora.tinkuy.dto.ListadoUsuariosAdminDto;
import com.protectora.tinkuy.dto.UsuarioEdicionDto;
import com.protectora.tinkuy.dto.UsuarioNuevoDto;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Rol;
import com.protectora.tinkuy.entities.Usuario;
import com.protectora.tinkuy.entities.UsuarioRol;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(source = "fechaCreacion", target = "fechaAlta")
    @Mapping(target = "personaNombreCompleto", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "dadoDeBaja", ignore = true)
    ListadoUsuariosAdminDto toListadoAdminDto(Usuario usuario);

    List<ListadoUsuariosAdminDto> toListaListadoAdminDto(List<Usuario> usuarios);

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "dadoDeBaja", ignore = true)
    @Mapping(target = "vinculadaPersona", ignore = true)
    @Mapping(target = "personaId", source = "persona.id")
    @Mapping(target = "nombreCompletoPersona", ignore = true)
    @Mapping(target = "emailPersona", source = "persona.email")
    DetalleUsuarioAdminDto toDetalleAdminDto(Usuario usuario);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "persona", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaUltimoAcceso", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    Usuario toEntidadUsuario(UsuarioNuevoDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "persona", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaUltimoAcceso", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    void actualizarUsuarioDesdeEdicion(UsuarioEdicionDto dto, @MappingTarget Usuario usuario);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    @Mapping(target = "fechaConsentimientoRgpd", ignore = true)
    Persona toEntidadPersona(UsuarioNuevoDto dto);

    @AfterMapping
    default void aplicarReglasEdicionUsuario(UsuarioEdicionDto dto, @MappingTarget Usuario usuario) {
        if (dto != null) {
            if (usuario != null) {
                if (dto.getNombreUsuario() != null) {
                    String nombreLimpio = dto.getNombreUsuario().trim();
                    usuario.setNombreUsuario(nombreLimpio);
                }
                usuario.setActivo(dto.isActivo());
            }
        }
    }

    @AfterMapping
    default void completarCamposDerivados(Usuario usuario, @MappingTarget ListadoUsuariosAdminDto dto) {
        if (usuario != null) {
            if (dto != null) {
                String nombreCompleto = construirNombreCompletoPersona(usuario.getPersona());
                dto.setPersonaNombreCompleto(nombreCompleto);
                if (dto.getRoles() == null) {
                    List<String> rolesIniciales = new ArrayList<>();
                    dto.setRoles(rolesIniciales);
                }
                if (usuario.getFechaBaja() != null) {
                    dto.setDadoDeBaja(true);
                } else {
                    dto.setDadoDeBaja(false);
                }
            }
        }
    }

    @AfterMapping
    default void configurarAuditoriaPersona(UsuarioNuevoDto dto, @MappingTarget Persona persona) {
        if (dto != null) {
            if (persona != null) {
                LocalDateTime ahora = LocalDateTime.now();
                persona.setFechaRegistro(ahora);
                persona.setFechaActualizacion(ahora);
                if (dto.isConsentimientoRgpd()) {
                    persona.setFechaConsentimientoRgpd(ahora);
                }
            }
        }
    }

    default void completarDetalleAdmin(
            Usuario usuario,
            List<UsuarioRol> asignacionesRoles,
            @MappingTarget DetalleUsuarioAdminDto dto
    ) {
        if (dto != null) {
            if (dto.getRoles() == null) {
                List<String> rolesIniciales = new ArrayList<>();
                dto.setRoles(rolesIniciales);
            }
            if (asignacionesRoles != null) {
                int indice = 0;
                while (indice < asignacionesRoles.size()) {
                    UsuarioRol asignacion = asignacionesRoles.get(indice);
                    if (asignacion != null) {
                        Rol rol = asignacion.getRol();
                        if (rol != null) {
                            String nombreRol = rol.getNombre();
                            if (nombreRol != null) {
                                if (!nombreRol.isBlank()) {
                                    dto.getRoles().add(nombreRol);
                                }
                            }
                        }
                    }
                    indice = indice + 1;
                }
            }
            Persona persona = null;
            if (usuario != null) {
                persona = usuario.getPersona();
            }
            actualizarVinculoPersona(dto, persona);
            actualizarEstadoBaja(dto, usuario);
        }
    }

    private void actualizarVinculoPersona(DetalleUsuarioAdminDto dto, Persona persona) {
        if (persona != null) {
            dto.setVinculadaPersona(true);
            String nombreCompleto = construirNombreCompletoPersona(persona);
            dto.setNombreCompletoPersona(nombreCompleto);
        } else {
            dto.setVinculadaPersona(false);
            dto.setNombreCompletoPersona("");
        }
    }

    private void actualizarEstadoBaja(DetalleUsuarioAdminDto dto, Usuario usuario) {
        if (usuario != null && usuario.getFechaBaja() != null) {
            dto.setDadoDeBaja(true);
        } else {
            dto.setDadoDeBaja(false);
        }
    }

    default String construirNombreCompletoPersona(Persona persona) {
        String resultado = "";
        if (persona != null) {
            List<String> partes = new ArrayList<>();
            if (persona.getNombre() != null) {
                if (!persona.getNombre().isBlank()) {
                    partes.add(persona.getNombre().trim());
                }
            }
            if (persona.getApellido1() != null) {
                if (!persona.getApellido1().isBlank()) {
                    partes.add(persona.getApellido1().trim());
                }
            }
            if (persona.getApellido2() != null) {
                if (!persona.getApellido2().isBlank()) {
                    partes.add(persona.getApellido2().trim());
                }
            }
            StringBuilder constructor = new StringBuilder();
            int indice = 0;
            while (indice < partes.size()) {
                if (indice > 0) {
                    constructor.append(" ");
                }
                constructor.append(partes.get(indice));
                indice = indice + 1;
            }
            resultado = constructor.toString();
        }
        return resultado;
    }
}