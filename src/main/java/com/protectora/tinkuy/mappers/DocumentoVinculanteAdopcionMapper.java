package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.DetalleDocumentoVinculanteAdopcionDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.CustodiaAnimal;
import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.enumerations.AccionDocumentoVinculanteEnum;
import org.mapstruct.*;

import java.util.Locale;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class DocumentoVinculanteAdopcionMapper {

    public AccionDocumentoVinculanteEnum parsearAccion(String valor) {
        AccionDocumentoVinculanteEnum encontrada = null;
        if (valor != null) {
            if (!valor.isBlank()) {
                String normalizado = valor.trim().toUpperCase(Locale.ROOT);
                for (AccionDocumentoVinculanteEnum accion : AccionDocumentoVinculanteEnum.values()) {
                    if (accion.name().equals(normalizado)) {
                        encontrada = accion;
                    }
                }
            }
        }
        return encontrada;
    }

    @Mapping(source = "doc.id", target = "documentoId")
    @Mapping(source = "custodia.solicitud.id", target = "solicitudId")
    @Mapping(source = "custodia.id", target = "custodiaId")
    @Mapping(source = "animal.id", target = "animalId")
    @Mapping(source = "animal.id", target = "fichaId")
    @Mapping(source = "persona.id", target = "personaId")
    @Mapping(source = "animal.nombre", target = "nombreAnimal")
    @Mapping(source = "doc.fechaFirma", target = "fechaFirma")
    @Mapping(source = "doc.fechaLimiteEsterilizacion", target = "fechaLimiteEsterilizacion")
    @Mapping(source = "doc.fechaEsterilizacionAcreditada", target = "fechaEsterilizacionAcreditada")
    @Mapping(source = "doc.fechaAnulacion", target = "fechaAnulacion")
    @Mapping(source = "doc.motivoAnulacion", target = "motivoAnulacion")
    @Mapping(source = "doc.fechaResolucion", target = "fechaResolucion")
    @Mapping(source = "doc.motivoResolucion", target = "motivoResolucion")
    @Mapping(source = "doc.fechaExtincion", target = "fechaExtincion")
    @Mapping(source = "doc.observaciones", target = "observaciones")
    @Mapping(source = "returnUrl", target = "returnUrl")
    public abstract DetalleDocumentoVinculanteAdopcionDto toDetalleDto(DocumentoAdopcion doc,
                                                                       CustodiaAnimal custodia,
                                                                       Animal animal,
                                                                       Persona persona,
                                                                       String returnUrl);

    @AfterMapping
    protected void completarCamposDerivados(DocumentoAdopcion doc,
                                            CustodiaAnimal custodia,
                                            Animal animal,
                                            Persona persona,
                                            String returnUrl,
                                            @MappingTarget DetalleDocumentoVinculanteAdopcionDto dto) {
        dto.setNombrePersona(formatearNombrePersona(persona));

        boolean esterilizado = false;
        if (animal != null && Boolean.TRUE.equals(animal.getEsterilizado())) {
            esterilizado = true;
        }
        dto.setAnimalEsterilizado(esterilizado);

        boolean vigente = false;
        if (doc != null
                && doc.getFechaAnulacion() == null
                && doc.getFechaResolucion() == null
                && doc.getFechaExtincion() == null) {
            vigente = true;
        }
        dto.setVigente(vigente);

        String estadoEtiqueta = "-";
        if (doc != null) {
            if (doc.getFechaAnulacion() != null) {
                estadoEtiqueta = "Anulado";
            } else if (doc.getFechaResolucion() != null) {
                estadoEtiqueta = "Resuelto";
            } else if (doc.getFechaExtincion() != null) {
                estadoEtiqueta = "Extinguido";
            } else {
                estadoEtiqueta = "Vigente";
            }
        }
        dto.setEstadoEtiqueta(estadoEtiqueta);
    }

    private String formatearNombrePersona(Persona persona) {
        String nombreCompleto = null;
        if (persona != null) {
            String nombre = "";
            if (persona.getNombre() != null) {
                nombre = persona.getNombre().trim();
            }
            String apellido1 = "";
            if (persona.getApellido1() != null) {
                apellido1 = persona.getApellido1().trim();
            }
            String apellido2 = "";
            if (persona.getApellido2() != null) {
                apellido2 = persona.getApellido2().trim();
            }
            StringBuilder sb = new StringBuilder();
            if (!nombre.isBlank()) {
                sb.append(nombre);
            }
            if (!apellido1.isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(apellido1);
            }
            if (!apellido2.isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(apellido2);
            }
            if (sb.length() > 0) {
                nombreCompleto = sb.toString();
            }
        }
        return nombreCompleto;
    }
}