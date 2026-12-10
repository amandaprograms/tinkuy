package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Pais;
import com.protectora.tinkuy.repositories.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PaisServiceImpl implements PaisService {

    private final PaisRepository paisRepository;

    @Override
    public List<Pais> obtenerTodos() {
        List<Pais> paises = paisRepository.findAll();
        List<Pais> resultado = new ArrayList<>();
        if (paises != null) {
            for (Pais pais : paises) {
                if (pais != null) {
                    resultado.add(pais);
                }
            }
        }
        return resultado;
    }

    @Override
    public Pais obtenerPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador del país es obligatorio");
        }
        Optional<Pais> optional = paisRepository.findById(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("País no encontrado");
        }
        Pais pais = optional.get();
        return pais;
    }
}