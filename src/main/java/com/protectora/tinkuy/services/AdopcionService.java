package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.SolicitudAdopcionFormDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.CuestionarioDocumento;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.entities.Solicitud;

import java.util.Optional;

public interface AdopcionService {

    Persona obtenerPersonaDeUsuario(String nombreUsuario);

    boolean tieneFichaPersonaCompleta(Persona persona);

    Optional<CuestionarioDocumento> buscarCuestionarioPrevio(Persona persona);

    Animal obtenerAnimalPorId(Long animalId);

    Solicitud enviarSolicitudAdopcion(String nombreUsuario, SolicitudAdopcionFormDto dto);
}