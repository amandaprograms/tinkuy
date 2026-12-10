package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.repositories.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class SolicitudServiceImpl implements SolicitudService {

    private final SolicitudRepository solicitudRepository;

    @Override
    public Solicitud obtenerPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador de la solicitud es obligatorio");
        }
        Optional<Solicitud> optional = solicitudRepository.findById(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Solicitud no encontrada");
        }
        Solicitud solicitud = optional.get();
        return solicitud;
    }
}