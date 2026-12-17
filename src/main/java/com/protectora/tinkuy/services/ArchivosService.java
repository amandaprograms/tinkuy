package com.protectora.tinkuy.services;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

public interface ArchivosService {

    String almacenarImagen(MultipartFile file);

    void eliminarImagen(String nombreImagen);

    void comprobarArchivoExiste(MultipartFile file);

    String comprobarNombreArchivoCorrecto(MultipartFile file);

    Resource cargarImagen(String nombreImagen);

    Resource cargarDocumento(String nombreDocumento);

    List<String> obtenerImagenesAntiguas(Instant fechaLimite);

    Path guardarPdfDocumentoVinculante(MultipartFile archivo);

    String obtenerUrlRelativa(Path rutaArchivo);

    String calcularSha256(Path rutaArchivo);

    void eliminarSilenciosamente(Path rutaArchivo);
}