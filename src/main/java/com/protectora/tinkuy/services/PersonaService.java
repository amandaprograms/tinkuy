package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.*;

import java.util.List;

public interface PersonaService {

    EstadisticasPersonasAdminDto obtenerEstadisticasAdmin();

    List<ListadoPersonasDto> obtenerResultadoFiltrosAdmin(FiltrosPersonaAdminDto filtrosDto);

    List<ListadoPersonasDto> listarPersonasParaTabla(FiltrosPersonaAdminDto filtro);

    DetallePersonaAdminDto obtenerDetalleAdmin(Long id);

    PersonaEdicionDto obtenerDtoEdicion(Long id);

    void editarPersona(Long id, PersonaEdicionDto dto);

    void darDeBaja(Long id);
}