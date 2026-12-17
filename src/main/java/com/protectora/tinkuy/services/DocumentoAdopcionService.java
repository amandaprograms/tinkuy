package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.enumerations.MotivoAnulacionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoExtincionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoResolucionDocumentoVinculanteEnum;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface DocumentoAdopcionService {

    Optional<LocalDate> obtenerFechaLimiteEsterilizacionPorAnimalId(Long animalId);

    List<DocumentoAdopcion> obtenerDocumentosPorAnimalId(Long animalId);

    Optional<DocumentoAdopcion> obtenerPorIdYAnimalId(Long id, Long animalId);

    Optional<DocumentoAdopcion> obtenerPorIdYPersonaId(Long id, Long personaId);

    void confirmarEntregaAnimal(Long animalId);

    void confirmarEntregaAnimal(Long animalId, LocalDate fechaEntrega, LocalTime horaEntrega);

    void aplicarAccionDocumentoVinculante(Long animalId,
                                          String accionDocumentoVinculante,
                                          String motivo,
                                          LocalDate fechaAccion);

    void aplicarAccionDocumentoVinculante(Long animalId,
                                          String accionDocumentoVinculante,
                                          String motivo,
                                          LocalDate fechaAccion,
                                          String ubicacionActual);

    void aplicarAccionDocumentoVinculante(Long animalId,
                                          String accionDocumentoVinculante,
                                          String motivo,
                                          LocalDate fechaAccion,
                                          String ubicacionActual,
                                          Long personaId);

    void aplicarAccionDocumentoVinculante(Long animalId,
                                          String accionDocumentoVinculante,
                                          MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion,
                                          MotivoResolucionDocumentoVinculanteEnum motivoResolucion,
                                          MotivoExtincionDocumentoVinculanteEnum motivoExtincion,
                                          String detalleObservaciones,
                                          LocalDate fechaAccion,
                                          String ubicacionActual,
                                          Long personaId);

    void aplicarAccionDocumentoVinculante(Long animalId,
                                          String accionDocumentoVinculante,
                                          MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion,
                                          MotivoResolucionDocumentoVinculanteEnum motivoResolucion,
                                          MotivoExtincionDocumentoVinculanteEnum motivoExtincion,
                                          String detalleObservaciones,
                                          LocalDate fechaAccion,
                                          String ubicacionActual,
                                          Long personaId,
                                          LocalDate fechaFallecimiento,
                                          Boolean fechaFallecimientoEstimada);
}