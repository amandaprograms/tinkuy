package com.protectora.tinkuy.services;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public interface GestionAdopcionService {

    void formalizarAdopcion(Long solicitudId,
                            MultipartFile archivoDocumentoVinculante,
                            LocalDate fechaFirma,
                            LocalDate fechaLimiteEsterilizacion,
                            String observaciones);

    void confirmarEsterilizacion(Long solicitudId,
                                 LocalDate fechaEsterilizacionAcreditada);
}