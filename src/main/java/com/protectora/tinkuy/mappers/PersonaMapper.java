package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.FichaPersona;
import com.protectora.tinkuy.entities.Pais;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Usuario;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class PersonaMapper {

    public ListadoPersonasDto toDto(Persona persona, FichaPersona ficha) {
        ListadoPersonasDto dto = toDto(persona, ficha, false, false, false, false);
        return dto;
    }

    public ListadoPersonasDto toDto(
            Persona persona,
            FichaPersona ficha,
            boolean adoptante,
            boolean personaAcogida
    ) {
        ListadoPersonasDto dto = toDto(persona, ficha, adoptante, false, personaAcogida, false);
        return dto;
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
        if (ficha != null) {
            dto.setTipoDocumentoIdentidad(ficha.getTipoDocumentoIdentidad());
            dto.setNumeroDocumentoIdentidad(normalizarTexto(ficha.getNumeroDocumentoIdentidad()));
        } else {
            dto.setNumeroDocumentoIdentidad("");
        }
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

    public PersonaEdicionDto toEdicionDto(Persona persona, FichaPersona ficha) {
        PersonaEdicionDto dto = new PersonaEdicionDto();
        if (persona != null) {
            dto.setNombre(normalizarTexto(persona.getNombre()));
            dto.setApellido1(normalizarTexto(persona.getApellido1()));
            dto.setApellido2(normalizarTextoOpcional(persona.getApellido2()));
            dto.setEmail(normalizarTexto(persona.getEmail()));
            dto.setPrefijoPais(normalizarTextoOpcional(persona.getPrefijoPais()));
            dto.setTelefono(normalizarTextoOpcional(persona.getTelefono()));
        }
        if (ficha != null) {
            dto.setTipoDocumentoIdentidad(ficha.getTipoDocumentoIdentidad());
            dto.setNumeroDocumentoIdentidad(normalizarTexto(ficha.getNumeroDocumentoIdentidad()));
            dto.setFechaNacimiento(ficha.getFechaNacimiento());
            dto.setDireccionBasica(normalizarTexto(ficha.getDireccionBasica()));
            dto.setDetallesDireccion(normalizarTextoOpcional(ficha.getDetallesDireccion()));
            dto.setCodigoPostal(normalizarTexto(ficha.getCodigoPostal()));
            dto.setCiudad(normalizarTexto(ficha.getCiudad()));
            dto.setProvinciaEstado(normalizarTexto(ficha.getProvinciaEstado()));
            if (ficha.getPais() != null) {
                dto.setPaisId(ficha.getPais().getId());
            }
        }
        return dto;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombre", ignore = true)
    @Mapping(target = "apellido1", ignore = true)
    @Mapping(target = "apellido2", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "prefijoPais", ignore = true)
    @Mapping(target = "telefono", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaBaja", ignore = true)
    @Mapping(target = "fechaConsentimientoRgpd", ignore = true)
    public abstract void actualizarPersonaDesdeEdicion(PersonaEdicionDto dto, @MappingTarget Persona persona);

    @AfterMapping
    protected void normalizarCamposPersonaEdicion(PersonaEdicionDto dto, @MappingTarget Persona persona) {
        if (dto != null && persona != null) {
            persona.setNombre(normalizarTexto(dto.getNombre()));
            persona.setApellido1(normalizarTexto(dto.getApellido1()));
            persona.setApellido2(normalizarTextoOpcional(dto.getApellido2()));
            persona.setEmail(normalizarTexto(dto.getEmail()));
            persona.setPrefijoPais(normalizarTextoOpcional(dto.getPrefijoPais()));
            persona.setTelefono(normalizarTextoOpcional(dto.getTelefono()));
        }
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "persona", ignore = true)
    @Mapping(target = "pais", ignore = true)
    @Mapping(target = "numeroDocumentoIdentidad", ignore = true)
    @Mapping(target = "direccionBasica", ignore = true)
    @Mapping(target = "detallesDireccion", ignore = true)
    @Mapping(target = "codigoPostal", ignore = true)
    @Mapping(target = "ciudad", ignore = true)
    @Mapping(target = "provinciaEstado", ignore = true)
    @Mapping(target = "fechaSupresionLegal", ignore = true)
    public abstract void actualizarFichaDesdeEdicion(PersonaEdicionDto dto, @MappingTarget FichaPersona ficha);

    @AfterMapping
    protected void normalizarCamposFichaEdicion(PersonaEdicionDto dto, @MappingTarget FichaPersona ficha) {
        if (dto != null && ficha != null) {
            ficha.setNumeroDocumentoIdentidad(normalizarTexto(dto.getNumeroDocumentoIdentidad()));
            ficha.setDireccionBasica(normalizarTexto(dto.getDireccionBasica()));
            ficha.setDetallesDireccion(normalizarTextoOpcional(dto.getDetallesDireccion()));
            ficha.setCodigoPostal(normalizarTexto(dto.getCodigoPostal()));
            ficha.setCiudad(normalizarTexto(dto.getCiudad()));
            ficha.setProvinciaEstado(normalizarTexto(dto.getProvinciaEstado()));
        }
    }

    @AfterMapping
    protected void completarDetalleDto(
            Persona persona,
            FichaPersona ficha,
            Usuario usuario,
            @MappingTarget DetallePersonaAdminDto dto
    ) {
        if (dto != null && persona != null) {
            dto.setNombre(normalizarTexto(persona.getNombre()));
            dto.setApellido1(normalizarTexto(persona.getApellido1()));
            dto.setApellido2(normalizarTexto(persona.getApellido2()));
            dto.setTelefono(formatearTelefono(persona));
            dto.setDireccion(formatearDireccion(ficha));
            dto.setLocalidad(formatearLocalidad(ficha));
            if (persona.getFechaBaja() != null) {
                dto.setDadoDeBaja(true);
            } else {
                dto.setDadoDeBaja(false);
            }
            if (persona.getFechaConsentimientoRgpd() != null) {
                dto.setTieneConsentimientoRgpd(true);
            } else {
                dto.setTieneConsentimientoRgpd(false);
            }
            if (ficha != null) {
                String nombreTipoDoc = "";
                if (ficha.getTipoDocumentoIdentidad() != null) {
                    nombreTipoDoc = ficha.getTipoDocumentoIdentidad().name();
                }
                dto.setTipoDocumentoIdentidad(nombreTipoDoc);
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
            if (usuario != null) {
                dto.setUsuarioId(usuario.getId());
                dto.setNombreUsuario(normalizarTexto(usuario.getNombreUsuario()));
            } else {
                dto.setUsuarioId(null);
                dto.setNombreUsuario("");
            }
        }
    }

    @Named("normalizarTexto")
    protected String normalizarTexto(String valor) {
        String resultado = "";
        if (valor != null && !valor.isBlank()) {
            resultado = valor.trim();
        }
        return resultado;
    }

    @Named("normalizarTextoOpcional")
    protected String normalizarTextoOpcional(String valor) {
        String resultado = null;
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
}