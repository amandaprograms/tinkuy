package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.FiltrosAnimalesAdminDto;
import com.protectora.tinkuy.dto.FiltrosAnimalesUserDto;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.entities.Solicitud;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface FichaAnimalService {

    FichaAnimal obtenerPorId(Long id);

    List<FichaAnimal> obtenerAnimalesConFicha();

    List<FichaAnimal> obtenerResultadoFiltrosAdmin(FiltrosAnimalesAdminDto filtros);

    List<FichaAnimal> obtenerResultadoFiltrosUser(FiltrosAnimalesUserDto filtros);

    FichaAnimal agregar(FichaAnimal fichaAnimal);

    FichaAnimal editar(FichaAnimal fichaAnimal);

    String obtenerSituacionAnimal(FichaAnimal ficha);

    String obtenerSituacionAnimal(FichaAnimal ficha, Set<Long> animalesAdoptados, Set<Long> animalesEnAcogida, Map<Long, Solicitud> ultimasSolicitudesActivas);

    Map<Long, String> obtenerSituacionesAnimales(List<FichaAnimal> fichas);

    Long obtenerTotalAnimalesRegistrados();

    Long obtenerTotalUrgentes();

    Long obtenerTotalEnAdopcion();

    Long obtenerTotalAdoptados();

    List<FichaAnimal> obtenerAnimalesDisponiblesParaAdopcion();
}