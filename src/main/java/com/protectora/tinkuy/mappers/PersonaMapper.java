package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.FichaPersona;
import com.protectora.tinkuy.entities.Pais;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Usuario;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class PersonaMapper {

    public ListadoPersonasDto toDto(Persona persona, FichaPersona ficha) {
        return toDto(persona, ficha, false, false, false, false);
    }

    public ListadoPersonasDto toDto(
            Persona persona,
            FichaPersona ficha,
            boolean adoptante,
            boolean personaAcogida
    ) {
        return toDto(persona, ficha, adoptante, false, personaAcogida, false);
    }

    public ListadoPersonasDto toDto(
            Persona persona,
            FichaPersona ficha,
            boolean adoptante,
            boolean adoptanteActivo,
            boolean personaAcogida,
            boolean personaAcogidaActiva
    ) {
        ListadoPersonasDto dto = new ListadoPersonasDto();
        if (persona != null) {
            dto.setId(persona.getId());
            dto.setNombre(normalizarTexto(persona.getNombre()));
            dto.setApellidos(formatearApellidos(persona));
            dto.setNombreCompleto(formatearNombreCompleto(persona));
            dto.setEmail(persona.getEmail());
            dto.setTelefonoFormateado(formatearTelefono(persona));
            dto.setFechaRegistro(persona.getFechaRegistro());
            dto.setAdoptante(adoptante);
            dto.setAdoptanteActivo(adoptanteActivo);
            dto.setPersonaAcogida(personaAcogida);
            dto.setPersonaAcogidaActiva(personaAcogidaActiva);
            if (persona.getFechaConsentimientoRgpd() != null) {
                dto.setTieneConsentimientoRgpd(true);
            }
            if (persona.getFechaBaja() != null) {
                dto.setDadoDeBaja(true);
            }
        }
        dto.setDocumentoIdentidad(formatearDocumento(ficha));
        return dto;
    }

    @Mapping(source = "persona.id", target = "id")
    @Mapping(source = "persona.email", target = "email")
    @Mapping(source = "persona.fechaBaja", target = "fechaBaja")
    @Mapping(source = "persona.fechaRegistro", target = "fechaRegistro")
    @Mapping(source = "persona.fechaConsentimientoRgpd", target = "fechaConsentimientoRgpd")
    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "adoptante", target = "adoptante")
    @Mapping(source = "adoptanteActivo", target = "adoptanteActivo")
    @Mapping(source = "personaAcogida", target = "personaAcogida")
    @Mapping(source = "personaAcogidaActiva", target = "personaAcogidaActiva")
    @Mapping(source = "historialCustodias", target = "historialCustodias")
    @Mapping(source = "historialAcogidas", target = "historialAcogidas")
    @Mapping(source = "documentosAdopcion", target = "documentosAdopcion")
    @Mapping(source = "documentosAcogida", target = "documentosAcogida")
    public abstract DetallePersonaAdminDto toDetalleDto(
            Persona persona,
            FichaPersona ficha,
            Usuario usuario,
            boolean adoptante,
            boolean adoptanteActivo,
            boolean personaAcogida,
            boolean personaAcogidaActiva,
            List<HistorialCustodiaDto> historialCustodias,
            List<HistorialEstanciaDto> historialAcogidas,
            List<DocumentoAdopcionDto> documentosAdopcion,
            List<DocumentoAcogidaDto> documentosAcogida
    );

    @AfterMapping
    protected void completarDetalleDto(
            Persona persona,
            FichaPersona ficha,
            Usuario usuario,
            @MappingTarget DetallePersonaAdminDto dto
    ) {
        if (dto == null || persona == null) {
            return;
        }
        dto.setNombre(normalizarTexto(persona.getNombre()));
        dto.setApellido1(normalizarTexto(persona.getApellido1()));
        dto.setApellido2(normalizarTexto(persona.getApellido2()));
        dto.setTelefono(formatearTelefono(persona));
        dto.setDireccion(formatearDireccion(ficha));
        dto.setLocalidad(formatearLocalidad(ficha));
        dto.setDadoDeBaja(persona.getFechaBaja() != null);
        dto.setTieneConsentimientoRgpd(persona.getFechaConsentimientoRgpd() != null);
        dto.setFechaSupresionLegal(obtenerFechaSupresionLegal(persona, ficha));

        if (ficha != null) {
            dto.setTipoDocumentoIdentidad(
                    ficha.getTipoDocumentoIdentidad() != null
                            ? ficha.getTipoDocumentoIdentidad().name()
                            : ""
            );
            dto.setDocumentoIdentidad(normalizarTexto(ficha.getNumeroDocumentoIdentidad()));
            dto.setFechaNacimiento(ficha.getFechaNacimiento());
            dto.setCodigoPostal(normalizarTexto(ficha.getCodigoPostal()));
            dto.setCiudad(normalizarTexto(ficha.getCiudad()));
            dto.setProvincia(normalizarTexto(ficha.getProvinciaEstado()));
            dto.setPais(normalizarTexto(ficha.getPais()));
        } else {
            dto.setTipoDocumentoIdentidad("");
            dto.setDocumentoIdentidad("");
            dto.setFechaNacimiento(null);
            dto.setCodigoPostal("");
            dto.setCiudad("");
            dto.setProvincia("");
            dto.setPais("");
        }

        dto.setUsuarioId(usuario != null ? usuario.getId() : null);
        dto.setNombreUsuario(usuario != null ? normalizarTexto(usuario.getNombreUsuario()) : "");
    }

    protected java.time.LocalDateTime obtenerFechaSupresionLegal(Persona persona, FichaPersona ficha) {
        return null;
    }

    protected String normalizarTexto(String valor) {
        String resultado = "";
        if (valor != null && !valor.isBlank()) {
            resultado = valor.trim();
        }
        return resultado;
    }

    protected String normalizarTexto(Pais pais) {
        String resultado = "";
        if (pais != null) {
            resultado = normalizarTexto(pais.getNombre());
        }
        return resultado;
    }

    protected String formatearApellidos(Persona persona) {
        String resultado = "";
        if (persona != null) {
            StringBuilder sb = new StringBuilder();
            if (persona.getApellido1() != null && !persona.getApellido1().isBlank()) {
                sb.append(persona.getApellido1().trim());
            }
            if (persona.getApellido2() != null && !persona.getApellido2().isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(persona.getApellido2().trim());
            }
            resultado = sb.toString();
        }
        return resultado;
    }

    protected String formatearNombreCompleto(Persona persona) {
        String resultado = "";
        if (persona != null) {
            StringBuilder sb = new StringBuilder();
            if (persona.getNombre() != null && !persona.getNombre().isBlank()) {
                sb.append(persona.getNombre().trim());
            }
            String apellidos = formatearApellidos(persona);
            if (!apellidos.isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(apellidos);
            }
            resultado = sb.toString();
        }
        return resultado;
    }

    protected String formatearTelefono(Persona persona) {
        String resultado = "";
        if (persona != null && persona.getTelefono() != null && !persona.getTelefono().isBlank()) {
            String telefono = persona.getTelefono().trim();
            if (persona.getPrefijoPais() != null && !persona.getPrefijoPais().isBlank()) {
                String prefijo = persona.getPrefijoPais().trim();
                if (!prefijo.startsWith("+")) {
                    prefijo = "+" + prefijo;
                }
                resultado = prefijo + " " + telefono;
            } else {
                resultado = telefono;
            }
        }
        return resultado;
    }

    protected String formatearDireccion(FichaPersona ficha) {
        String resultado = "";
        if (ficha != null) {
            StringBuilder sb = new StringBuilder();
            if (ficha.getDireccionBasica() != null && !ficha.getDireccionBasica().isBlank()) {
                sb.append(ficha.getDireccionBasica().trim());
            }
            if (ficha.getDetallesDireccion() != null && !ficha.getDetallesDireccion().isBlank()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(ficha.getDetallesDireccion().trim());
            }
            resultado = sb.toString();
        }
        return resultado;
    }

    protected String formatearLocalidad(FichaPersona ficha) {
        String resultado = "";
        if (ficha != null) {
            StringBuilder sb = new StringBuilder();
            if (ficha.getCiudad() != null && !ficha.getCiudad().isBlank()) {
                sb.append(ficha.getCiudad().trim());
            }
            if (ficha.getProvinciaEstado() != null && !ficha.getProvinciaEstado().isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" (");
                    sb.append(ficha.getProvinciaEstado().trim());
                    sb.append(")");
                } else {
                    sb.append(ficha.getProvinciaEstado().trim());
                }
            }
            resultado = sb.toString();
        }
        return resultado;
    }

    protected String formatearDocumento(FichaPersona ficha) {
        String resultado = "";
        if (ficha != null && ficha.getNumeroDocumentoIdentidad() != null && !ficha.getNumeroDocumentoIdentidad().isBlank()) {
            String numero = ficha.getNumeroDocumentoIdentidad().trim();
            if (ficha.getTipoDocumentoIdentidad() != null) {
                resultado = ficha.getTipoDocumentoIdentidad().name() + " " + numero;
            } else {
                resultado = numero;
            }
        }
        return resultado;
    }
}