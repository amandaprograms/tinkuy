package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Especie;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.repositories.EspecieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class EspecieServiceImpl implements EspecieService {

    private final EspecieRepository especieRepository;

    @Override
    public List<Especie> obtenerTodos() {

        List<Especie> especies = especieRepository.findAllOrdenadas();
        return especies;
    }

    @Override
    public Especie obtenerPorId(Long id) {

        Optional<Especie> especieOpt = especieRepository.findById(id);
        if (especieOpt.isEmpty()) {
            throw new RecursoNoEncontradoException("No se ha encontrado la especie");
        }
        Especie especie = especieOpt.get();
        return especie;
    }

    @Override
    public Especie agregar(Especie especie) {

        Especie guardada = especieRepository.save(especie);
        return guardada;
    }

    @Override
    public Especie editar(Especie especie) {

        obtenerPorId(especie.getId());
        Especie editada = especieRepository.save(especie);
        return editada;
    }

    @Override
    public void borrar(Long id) {

        obtenerPorId(id);
        especieRepository.deleteById(id);
    }

}