package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.CustodiaAnimal;
import com.protectora.tinkuy.repositories.CustodiaAnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class CustodiaAnimalServiceImpl implements CustodiaAnimalService {

    private final CustodiaAnimalRepository custodiaAnimalRepository;

//    @Override
//    public List<CustodiaAnimal> obtenerPorAnimalId(Long animalId) {
//
//        List<CustodiaAnimal> resultado = new ArrayList<>();
//
//        if (animalId != null) {
//            resultado = custodiaAnimalRepository.findByAnimalId(animalId);
//        }
//
//        return resultado;
//    }

    @Override
    public List<CustodiaAnimal> obtenerHistorialCustodiasPorAnimalId(Long animalId) {

        List<CustodiaAnimal> historialCustodias = new ArrayList<>();

        if (animalId != null) {
            historialCustodias = custodiaAnimalRepository.obtenerHistorialPorAnimalId(animalId);
        }

        return historialCustodias;
    }

}