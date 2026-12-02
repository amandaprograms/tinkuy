package com.protectora.tinkuy.services;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImagenAnimalGestionService {

    List<Long> agregarImagenes(Long fichaId, List<MultipartFile> imagenes);

    void eliminarImagen(Long fichaId, Long imagenId);

//    void establecerPrincipal(Long fichaId, Long imagenId);

    void reordenarImagenes(Long fichaId, List<Long> imagenesIds);
}


