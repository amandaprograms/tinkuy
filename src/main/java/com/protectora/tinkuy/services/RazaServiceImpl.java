package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Raza;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.repositories.RazaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RazaServiceImpl implements RazaService {

    private final RazaRepository razaRepository;

    @Override
    public List<Raza> obtenerTodos() {

        return razaRepository.findAllOrdenadas();
    }

    @Override
    public List<Raza> obtenerPorEspecieId(Long especieId) {

        return razaRepository.findByEspecieIdOrdenadas(especieId);
    }

    @Override
    public Raza obtenerPorId(Long id) {

        return razaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la raza"));
    }

    @Override
    public Raza agregar(Raza raza) {

        return razaRepository.save(raza);
    }

    @Override
    public Raza editar(Raza raza) {

        obtenerPorId(raza.getId());
        return razaRepository.save(raza);
    }

    @Override
    public void borrar(Long id) {

        obtenerPorId(id);
        razaRepository.deleteById(id);
    }

}