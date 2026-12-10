package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AceptacionSolicitudDto;

public interface ResolucionSolicitudService {

    void aceptarSolicitudAdopcion(Long solicitudId, AceptacionSolicitudDto dto);

}