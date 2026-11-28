package com.protectora.tinkuy.web;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class DescargaRespuestaHelper {

    public ResponseEntity<Resource> crearRespuestaDescarga(String nombreArchivo, Resource recurso) {

        HttpHeaders headers = new HttpHeaders();
        ContentDisposition disposicion = ContentDisposition.attachment()
                .filename(nombreArchivo, StandardCharsets.UTF_8)
                .build();
        headers.setContentDisposition(disposicion);

        ResponseEntity<Resource> response = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .headers(headers)
                .body(recurso);

        return response;
    }
}