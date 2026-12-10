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
                persona.setApellido2(ap2.isEmpty() ? null : ap2);
            }

            String prefijo = dto.getPrefijoPais() != null ? dto.getPrefijoPais().trim() : "";
            String tel = dto.getTelefono() != null ? dto.getTelefono().trim() : "";

            if (!tel.isEmpty()) {
                String prefijoSinMas = prefijo.startsWith("+") ? prefijo.substring(1).trim() : prefijo;
                if (!prefijoSinMas.isEmpty()) {
                    String prefijoConMas = "+" + prefijoSinMas;
                    if (tel.startsWith(prefijoConMas + " ")) {
                        persona.setTelefono(tel);
                    } else if (tel.startsWith(prefijoConMas)) {
                        persona.setTelefono(prefijoConMas + " " + tel.substring(prefijoConMas.length()).trim());
                    } else if (tel.startsWith(prefijoSinMas + " ")) {
                        persona.setTelefono(prefijoConMas + " " + tel.substring(prefijoSinMas.length()).trim());
                    } else {
                        String telSinMas = tel.startsWith("+") ? tel.substring(1).trim() : tel;
                        persona.setTelefono(prefijoConMas + " " + telSinMas);
                    }
                } else {
                    persona.setTelefono(tel);
                }
            } else {
                persona.setTelefono(null);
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
}
