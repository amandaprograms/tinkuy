package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Pais;

import java.util.List;

public interface PaisService {

    List<Pais> obtenerTodos();

    Pais obtenerPorId(Long id);
}