package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Raza;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.repositories.RazaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class RazaServiceImpl implements RazaService {

    private final RazaRepository razaRepository;

    @Override
    public List<Raza> obtenerTodos() {

        List<Raza> razas = razaRepository.findAllOrdenadas();
        return razas;
    }

    @Override
    public List<Raza> obtenerPorEspecieId(Long especieId) {

        List<Raza> razas = razaRepository.findByEspecieIdOrdenadas(especieId);
        return razas;
    }

    @Override
    public Raza obtenerPorId(Long id) {

        Optional<Raza> razaOpt = razaRepository.findById(id);
        if (razaOpt.isEmpty()) {
            throw new RecursoNoEncontradoException("No se ha encontrado la raza");
        }
        Raza raza = razaOpt.get();
        return raza;
    }

    @Override
    public Raza agregar(Raza raza) {

        Raza guardada = razaRepository.save(raza);
        return guardada;
    }

    @Override
    public Raza editar(Raza raza) {

        obtenerPorId(raza.getId());
        Raza editada = razaRepository.save(raza);
        return editada;
    }

    @Override
    public void borrar(Long id) {

        obtenerPorId(id);
        razaRepository.deleteById(id);
    }

}