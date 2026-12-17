package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.RegistroPersonaUsuarioDto;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Usuario;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.util.Locale;

@Mapper(componentModel = "spring")
public interface RegistroPersonaUsuarioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    @Mapping(target = "fechaConsentimientoRgpd", ignore = true)
    Persona toPersona(RegistroPersonaUsuarioDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "persona", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaUltimoAcceso", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    @Mapping(target = "activo", constant = "true")
    Usuario toUsuario(RegistroPersonaUsuarioDto dto);

    @AfterMapping
    default void completarPersona(RegistroPersonaUsuarioDto dto, @MappingTarget Persona persona) {
        if (dto != null && persona != null) {
            if (dto.getNombre() != null) {
                persona.setNombre(dto.getNombre().trim());
            }
            if (dto.getApellido1() != null) {
                persona.setApellido1(dto.getApellido1().trim());
            }
            if (dto.getApellido2() != null) {
                String ap2 = dto.getApellido2().trim();
                if (ap2.isEmpty()) {
                    persona.setApellido2(null);
                } else {
                    persona.setApellido2(ap2);
                }
            }
            String prefijo = soloDigitos(dto.getPrefijoPais());
            String telefono = limpiarTelefonoNacional(prefijo, dto.getTelefono());
            if (telefono.isEmpty()) {
                persona.setPrefijoPais(null);
                persona.setTelefono(null);
            } else {
                if (prefijo.isEmpty()) {
                    persona.setPrefijoPais(null);
                } else {
                    persona.setPrefijoPais(prefijo);
                }
                persona.setTelefono(telefono);
            }
            if (dto.getEmail() != null) {
                persona.setEmail(dto.getEmail().trim().toLowerCase(Locale.ROOT));
            }
            LocalDateTime ahora = LocalDateTime.now();
            persona.setFechaRegistro(ahora);
            persona.setFechaActualizacion(ahora);
            if (dto.isConsentimientoRgpd()) {
                persona.setFechaConsentimientoRgpd(ahora);
            }
        }
    }

    @AfterMapping
    default void completarUsuario(RegistroPersonaUsuarioDto dto, @MappingTarget Usuario usuario) {
        if (dto != null && usuario != null) {
            if (dto.getNombreUsuario() != null) {
                usuario.setNombreUsuario(dto.getNombreUsuario().trim());
            }
            LocalDateTime ahora = LocalDateTime.now();
            usuario.setFechaCreacion(ahora);
            usuario.setFechaActualizacion(ahora);
        }
    }

    default String limpiarTelefonoNacional(String prefijo, String telefono) {
        String tel = "";
        if (telefono != null) {
            tel = telefono.replaceAll("[\\s\\-().]", "");
        }
        if (!prefijo.isEmpty()) {
            if (tel.startsWith("+" + prefijo)) {
                tel = tel.substring(prefijo.length() + 1);
            } else if (tel.startsWith("00" + prefijo)) {
                tel = tel.substring(prefijo.length() + 2);
            }
        }
        String resultado = soloDigitos(tel);
        return resultado;
    }

    default String soloDigitos(String valor) {
        String resultado = "";
        if (valor != null) {
            resultado = valor.replaceAll("\\D", "");
        }
        return resultado;
    }
}