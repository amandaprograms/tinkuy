package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.SolicitudAdopcionFormDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AdopcionMapper {

    public Solicitud toSolicitudAdopcion(Persona persona, SolicitudAdopcionFormDto dto, LocalDateTime ahora) {
        Solicitud solicitud = new Solicitud();
        solicitud.setPersona(persona);
        solicitud.setTipoSolicitud(TipoSolicitudEnum.ADOPCION);
        solicitud.setPrioridadSolicitud(PrioridadSolicitudEnum.NORMAL);
        solicitud.setEstadoSolicitud(EstadoSolicitudEnum.PENDIENTE);
        solicitud.setFechaSolicitud(ahora);
        if (dto != null && dto.getComentariosSolicitud() != null && !dto.getComentariosSolicitud().isBlank()) {
            String comentariosLimpios = dto.getComentariosSolicitud().trim();
            solicitud.setComentariosSolicitud(comentariosLimpios);
        }
        return solicitud;
    }

    public CandidaturaAdopcion toCandidaturaAdopcion(Solicitud solicitud, Animal animal, LocalDateTime ahora) {
        CandidaturaAdopcion candidatura = new CandidaturaAdopcion();
        candidatura.setSolicitud(solicitud);
        candidatura.setAnimal(animal);
        candidatura.setEstadoCandidatura(EstadoCandidaturaAdopcionEnum.PROPUESTO);
        candidatura.setFechaInicio(ahora);
        return candidatura;
    }

    public CuestionarioDocumento toCuestionarioDocumento(Solicitud solicitud,
                                                         String urlArchivo,
                                                         String hashIntegridad,
                                                         LocalDateTime ahora) {
        CuestionarioDocumento documento = new CuestionarioDocumento();
        documento.setSolicitud(solicitud);
        documento.setUrlArchivo(urlArchivo);
        documento.setHashIntegridad(hashIntegridad);
        documento.setTipoCuestionario(TipoCuestionarioDocumentoEnum.GENERAL);
        documento.setFechaRegistro(ahora);
        return documento;
    }
}