package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.DetalleSolicitudAdminDto;
import com.protectora.tinkuy.dto.ListadoSolicitudesAdminDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Solicitud;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public abstract class SolicitudAdminMapper {

    @Mapping(target = "id", source = "solicitud.id")
    @Mapping(target = "tipo", source = "solicitud.tipoSolicitud")
    @Mapping(target = "nombreAnimal", source = "solicitud", qualifiedByName = "resolverNombreAnimal")
    @Mapping(target = "nombrePersona", source = "solicitud.persona", qualifiedByName = "formatearNombrePersona")
    @Mapping(target = "fechaSolicitud", source = "solicitud.fechaSolicitud")
    @Mapping(target = "fechaResolucion", source = "solicitud.fechaResolucion")
    @Mapping(target = "estado", source = "solicitud.estadoSolicitud")
    @Mapping(target = "documentoVinculanteFormalizado", ignore = true)
    @Mapping(target = "animalFallecido", ignore = true)
    public abstract ListadoSolicitudesAdminDto toListadoAdminDto(Solicitud solicitud,
                                                                 @Context Map<Long, String> nombresAnimalPorSolicitud,
                                                                 @Context Map<Long, Boolean> fallecidosPorSolicitud);

    public ListadoSolicitudesAdminDto toListadoAdminDto(Solicitud solicitud,
                                                        Map<Long, String> nombresAnimalPorSolicitud) {
        ListadoSolicitudesAdminDto dto = toListadoAdminDto(solicitud, nombresAnimalPorSolicitud, null);
        return dto;
    }

    public ListadoSolicitudesAdminDto toListadoAdminDtoSinMapa(Solicitud solicitud,
                                                               String nombreAnimal) {
        ListadoSolicitudesAdminDto dto = null;
        if (solicitud != null) {
            dto = new ListadoSolicitudesAdminDto();
            dto.setId(solicitud.getId());
            dto.setTipo(solicitud.getTipoSolicitud());
            String animalLimpio = "-";
            if (nombreAnimal != null) {
                if (!nombreAnimal.isBlank()) {
                    animalLimpio = nombreAnimal.trim();
                }
            }
            dto.setNombreAnimal(animalLimpio);
            dto.setNombrePersona(formatearNombrePersona(solicitud.getPersona()));
            dto.setFechaSolicitud(solicitud.getFechaSolicitud());
            dto.setFechaResolucion(solicitud.getFechaResolucion());
            dto.setEstado(solicitud.getEstadoSolicitud());
            dto.setDocumentoVinculanteFormalizado(false);
            dto.setAnimalFallecido(false);
        }
        return dto;
    }

    public List<ListadoSolicitudesAdminDto> toListadoAdminDtoList(List<Solicitud> solicitudes,
                                                                  Map<Long, String> nombresAnimalPorSolicitud) {
        List<ListadoSolicitudesAdminDto> resultado = toListadoAdminDtoList(solicitudes, nombresAnimalPorSolicitud, null);
        return resultado;
    }

    public List<ListadoSolicitudesAdminDto> toListadoAdminDtoList(List<Solicitud> solicitudes,
                                                                  Map<Long, String> nombresAnimalPorSolicitud,
                                                                  Map<Long, Boolean> fallecidosPorSolicitud) {
        List<ListadoSolicitudesAdminDto> resultado = new ArrayList<>();
        boolean tieneSolicitudes = false;
        if (solicitudes != null) {
            if (!solicitudes.isEmpty()) {
                tieneSolicitudes = true;
            }
        }
        if (tieneSolicitudes) {
            for (Solicitud solicitud : solicitudes) {
                ListadoSolicitudesAdminDto dto = toListadoAdminDto(solicitud, nombresAnimalPorSolicitud, fallecidosPorSolicitud);
                resultado.add(dto);
            }
        }
        return resultado;
    }

    @AfterMapping
    protected void completarEstadoAnimalFallecido(Solicitud solicitud,
                                                  @Context Map<Long, Boolean> fallecidosPorSolicitud,
                                                  @MappingTarget ListadoSolicitudesAdminDto dto) {
        boolean fallecido = false;
        if (solicitud != null && solicitud.getId() != null && fallecidosPorSolicitud != null && dto != null) {
            Boolean marcado = fallecidosPorSolicitud.get(solicitud.getId());
            if (Boolean.TRUE.equals(marcado)) {
                fallecido = true;
            }
        }
        if (dto != null) {
            dto.setAnimalFallecido(fallecido);
        }
    }

    @Mapping(target = "solicitud", source = "solicitud")
    @Mapping(target = "nombrePersona", source = "solicitud.persona", qualifiedByName = "formatearNombrePersona")
    @Mapping(target = "animal", source = "animal")
    @Mapping(target = "vinculoEtiqueta", source = "vinculoEtiqueta")
    public abstract DetalleSolicitudAdminDto toDetalleAdminDto(Solicitud solicitud,
                                                               Animal animal,
                                                               String vinculoEtiqueta);

    @Named("resolverNombreAnimal")
    protected String resolverNombreAnimal(Solicitud solicitud,
                                          @Context Map<Long, String> nombresAnimalPorSolicitud) {
        String valor = "-";
        boolean puedeResolver = false;
        if (solicitud != null) {
            if (solicitud.getId() != null) {
                if (nombresAnimalPorSolicitud != null) {
                    puedeResolver = true;
                }
            }
        }
        if (puedeResolver) {
            String nombre = nombresAnimalPorSolicitud.get(solicitud.getId());
            if (nombre != null) {
                if (!nombre.isBlank()) {
                    valor = nombre.trim();
                }
            }
        }
        return valor;
    }

    @Named("formatearNombrePersona")
    protected String formatearNombrePersona(Persona persona) {
        String resultado = "-";
        if (persona != null) {
            String nombre = "";
            if (persona.getNombre() != null) {
                nombre = persona.getNombre().trim();
            }
            String apellido1 = "";
            if (persona.getApellido1() != null) {
                apellido1 = persona.getApellido1().trim();
            }
            String apellido2 = "";
            if (persona.getApellido2() != null) {
                apellido2 = persona.getApellido2().trim();
            }
            String combinado = nombre + " " + apellido1 + " " + apellido2;
            String sinEspaciosDobles = combinado.replaceAll("\\s+", " ");
            String completo = sinEspaciosDobles.trim();
            if (!completo.isEmpty()) {
                resultado = completo;
            }
        }
        return resultado;
    }
}
