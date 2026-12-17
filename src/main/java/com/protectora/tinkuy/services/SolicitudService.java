package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.DetalleSolicitudAdminDto;
import com.protectora.tinkuy.dto.EstadisticasSolicitudesAdminDto;
import com.protectora.tinkuy.dto.FiltrosSolicitudesAdminDto;
import com.protectora.tinkuy.dto.ListadoSolicitudesAdminDto;
import com.protectora.tinkuy.entities.Solicitud;

import java.util.List;

public interface SolicitudService {

    Solicitud obtenerPorId(Long id);

    DetalleSolicitudAdminDto obtenerDetalleParaAdmin(Long id);

    List<ListadoSolicitudesAdminDto> obtenerTodasParaAdmin();

    List<ListadoSolicitudesAdminDto> filtrarParaAdmin(FiltrosSolicitudesAdminDto filtros);

    EstadisticasSolicitudesAdminDto obtenerEstadisticasAdmin();

    void aceptarSolicitud(Long solicitudId);

    void rechazarSolicitud(Long solicitudId, String motivo);

    void cancelarSolicitud(Long solicitudId, String motivo);

    void actualizarComentarioInterno(Long solicitudId, String comentarioInterno);
}