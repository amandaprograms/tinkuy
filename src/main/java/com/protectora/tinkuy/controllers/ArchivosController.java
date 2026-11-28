package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.services.ArchivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RequiredArgsConstructor
@Controller
public class ArchivosController {

    private final ArchivosService archivosService;

    @GetMapping("/archivos/{filename:.+}")
    public ResponseEntity<Resource> servirArchivo(@PathVariable String filename) {

        Resource file = archivosService.cargarImagen(filename);
        return ResponseEntity.ok().body(file);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Void> manejarArchivoNoEncontrado() {

        return ResponseEntity.notFound().build();
    }
}