package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.DetallePersonaAdminDto;
import com.protectora.tinkuy.dto.EstadisticasPersonasAdminDto;
import com.protectora.tinkuy.dto.FiltrosPersonaAdminDto;
import com.protectora.tinkuy.dto.ListadoPersonasDto;

import java.util.List;

public interface PersonaService {

    EstadisticasPersonasAdminDto obtenerEstadisticasAdmin();

    List<ListadoPersonasDto> obtenerResultadoFiltrosAdmin(FiltrosPersonaAdminDto filtrosDto);

    List<ListadoPersonasDto> listarPersonasParaTabla(FiltrosPersonaAdminDto filtro);

    DetallePersonaAdminDto obtenerDetalleAdmin(Long id);
}