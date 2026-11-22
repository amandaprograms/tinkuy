package com.protectora.tinkuy.services;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ArchivosService {

    String almacenarImagen(MultipartFile file, Long id);

    void comprobarArchivoExiste(MultipartFile file);

    String comprobarNombreArchivoCorrecto(MultipartFile file);

    Resource cargarImagen(String nombreImagen);

    Resource cargarDocumento(String nombreDocumento);

}