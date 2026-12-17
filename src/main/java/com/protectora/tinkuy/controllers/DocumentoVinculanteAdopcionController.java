package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.DetalleDocumentoVinculanteAdopcionDto;
import com.protectora.tinkuy.dto.FiltrosPersonaAdminDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.*;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.DocumentoVinculanteAdopcionMapper;
import com.protectora.tinkuy.repositories.CustodiaAnimalRepository;
import com.protectora.tinkuy.repositories.DocumentoAdopcionRepository;
import com.protectora.tinkuy.repositories.FichaAnimalRepository;
import com.protectora.tinkuy.services.AnimalService;
import com.protectora.tinkuy.services.DocumentoAdopcionService;
import com.protectora.tinkuy.services.EstanciaAnimalService;
import com.protectora.tinkuy.services.PersonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@RequiredArgsConstructor
@Controller
@RequestMapping("/documentosVinculantes/adopcion")
public class DocumentoVinculanteAdopcionController {

    private static final String VISTA_DETALLE = "documentos-vinculantes/documentoVinculanteAdopcionDetalleView";
    private static final String SECCION_SOLICITUDES = "solicitudes";
    private static final String SECCION_ANIMALES = "animales";

    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final DocumentoAdopcionService documentoAdopcionService;
    private final EstanciaAnimalService estanciaAnimalService;
    private final AnimalService animalService;
    private final PersonaService personaService;
    private final DocumentoVinculanteAdopcionMapper documentoVinculanteAdopcionMapper;

    @GetMapping("/{documentoId}")
    public String mostrarDetallePorDocumento(@PathVariable Long documentoId,
                                             @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                             Model model) {
        DocumentoAdopcion doc = documentoAdopcionRepository.findById(documentoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Contrato de adopción no encontrado"));
        DetalleDocumentoVinculanteAdopcionDto dto = mapearDetalle(doc, returnUrl);
        String seccionActiva = resolverSeccionDesdeReturnUrl(returnUrl, SECCION_SOLICITUDES);
        cargarModeloDetalle(model, dto, doc, seccionActiva);
        return VISTA_DETALLE;
    }

    @GetMapping("/solicitud/{solicitudId}")
    public String mostrarDetallePorSolicitud(@PathVariable Long solicitudId,
                                             @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                             Model model) {
        Optional<CustodiaAnimal> custodiaOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitudId);
        if (custodiaOpt.isEmpty() || custodiaOpt.get().getId() == null) {
            throw new RecursoNoEncontradoException("No se encontró custodia asociada a la solicitud");
        }
        DocumentoAdopcion doc = resolverDocumentoDeCustodia(custodiaOpt.get().getId());
        if (doc == null) {
            throw new RecursoNoEncontradoException("No se encontró contrato de adopción para la solicitud");
        }
        DetalleDocumentoVinculanteAdopcionDto dto = mapearDetalle(doc, returnUrl);
        cargarModeloDetalle(model, dto, doc, SECCION_SOLICITUDES);
        return VISTA_DETALLE;
    }

    @GetMapping("/animal/{animalId}")
    public String mostrarDetalleVigentePorAnimal(@PathVariable Long animalId,
                                                 @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                                 Model model) {
        List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        DocumentoAdopcion docSeleccionado = null;
        if (custodiasActivas != null) {
            for (CustodiaAnimal custodia : custodiasActivas) {
                if (custodia != null && custodia.getId() != null && docSeleccionado == null) {
                    docSeleccionado = resolverDocumentoDeCustodia(custodia.getId());
                }
            }
        }
        if (docSeleccionado == null) {
            List<DocumentoAdopcion> docs = documentoAdopcionService.obtenerDocumentosPorAnimalId(animalId);
            if (docs != null && !docs.isEmpty()) {
                docSeleccionado = docs.get(0);
            }
        }
        if (docSeleccionado == null) {
            throw new RecursoNoEncontradoException("No existe contrato de adopción para el animal indicado");
        }
        DetalleDocumentoVinculanteAdopcionDto dto = mapearDetalle(docSeleccionado, returnUrl);
        cargarModeloDetalle(model, dto, docSeleccionado, SECCION_ANIMALES);
        return VISTA_DETALLE;
    }

    @PostMapping("/{documentoId}/confirmar-esterilizacion")
    public String confirmarEsterilizacion(@PathVariable Long documentoId,
                                          @RequestParam("animalId") Long animalId,
                                          @RequestParam("fechaEsterilizacionAcreditada")
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEsterilizacionAcreditada,
                                          @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                          RedirectAttributes redirectAttributes) {
        try {
            validarDocumentoVinculanteEditable(documentoId);
            if (fechaEsterilizacionAcreditada == null) {
                throw new ValidacionException("Debe indicar la fecha de esterilización.");
            }
            animalService.confirmarEsterilizacion(animalId, fechaEsterilizacionAcreditada);
            redirectAttributes.addFlashAttribute("mensajeExito", "Esterilización confirmada correctamente.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return construirRedireccionDetalle(documentoId, returnUrl);
    }

    @PostMapping("/{documentoId}/accion")
    public String aplicarAccion(@PathVariable Long documentoId,
                                @RequestParam("animalId") Long animalId,
                                @RequestParam("accionDocumentoVinculante") String accionDocumentoVinculante,
                                @RequestParam(value = "motivoAnulacion", required = false) String motivoAnulacion,
                                @RequestParam(value = "motivoResolucion", required = false) String motivoResolucion,
                                @RequestParam(value = "motivoExtincion", required = false) String motivoExtincion,
                                @RequestParam(value = "ubicacionActual", required = false) String ubicacionActual,
                                @RequestParam(value = "personaId", required = false) Long personaId,
                                @RequestParam(value = "motivo", required = false) String motivo,
                                @RequestParam(value = "fechaAccion", required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaAccion,
                                @RequestParam(value = "fechaFallecimiento", required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFallecimiento,
                                @RequestParam(value = "fechaFallecimientoEstimada", required = false) Boolean fechaFallecimientoEstimada,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                RedirectAttributes redirectAttributes) {
        try {
            validarDocumentoVinculanteEditable(documentoId);
            MotivoAnulacionDocumentoVinculanteEnum motivoAnulacionEnum = parsearMotivoAnulacion(motivoAnulacion);
            MotivoResolucionDocumentoVinculanteEnum motivoResolucionEnum = parsearMotivoResolucion(motivoResolucion);
            MotivoExtincionDocumentoVinculanteEnum motivoExtincionEnum = parsearMotivoExtincion(motivoExtincion);
            documentoAdopcionService.aplicarAccionDocumentoVinculante(
                    animalId,
                    accionDocumentoVinculante,
                    motivoAnulacionEnum,
                    motivoResolucionEnum,
                    motivoExtincionEnum,
                    motivo,
                    fechaAccion,
                    ubicacionActual,
                    personaId,
                    fechaFallecimiento,
                    fechaFallecimientoEstimada
            );
            redirectAttributes.addFlashAttribute("mensajeExito", "Acción aplicada sobre el contrato correctamente.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return construirRedireccionDetalle(documentoId, returnUrl);
    }

    private void validarDocumentoVinculanteEditable(Long documentoId) {
        DocumentoAdopcion doc = documentoAdopcionRepository.findById(documentoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Contrato de adopción no encontrado"));
        if (!esDocumentoVinculanteCerrado(null, doc) && calcularAnimalFallecido(null, doc)) {
            throw new ValidacionException("El animal ha fallecido: el contrato solo se puede consultar y no se puede modificar.");
        }
    }

    private DocumentoAdopcion resolverDocumentoDeCustodia(Long custodiaId) {
        DocumentoAdopcion resultado = null;
        List<DocumentoAdopcion> vigentes = documentoAdopcionRepository.findVigentesByCustodiaAnimalId(custodiaId);
        if (vigentes != null && !vigentes.isEmpty()) {
            resultado = vigentes.get(0);
        }
        if (resultado == null) {
            List<DocumentoAdopcion> todos = documentoAdopcionRepository.findAll();
            if (todos != null) {
                for (DocumentoAdopcion d : todos) {
                    if (d != null && d.getCustodiaAnimal() != null && custodiaId.equals(d.getCustodiaAnimal().getId()) && resultado == null) {
                        resultado = d;
                    }
                }
            }
        }
        return resultado;
    }

    private DetalleDocumentoVinculanteAdopcionDto mapearDetalle(DocumentoAdopcion doc, String returnUrl) {
        CustodiaAnimal custodia = doc.getCustodiaAnimal();
        Animal animal = null;
        if (custodia != null) {
            animal = custodia.getAnimal();
        }
        if (animal != null && animal.getId() != null) {
            animal = animalService.obtenerPorId(animal.getId());
        }
        Persona persona = null;
        if (custodia != null) {
            persona = custodia.getPersona();
        }
        return documentoVinculanteAdopcionMapper.toDetalleDto(doc, custodia, animal, persona, returnUrl);
    }

    private String resolverSeccionDesdeReturnUrl(String returnUrl, String seccionPorDefecto) {
        String seccion = seccionPorDefecto;
        if (returnUrl != null && !returnUrl.isBlank()) {
            if (returnUrl.contains("/solicitud/")) {
                seccion = SECCION_SOLICITUDES;
            } else if (returnUrl.contains("/animal/")) {
                seccion = SECCION_ANIMALES;
            }
        }
        return seccion;
    }

    private void cargarModeloDetalle(Model model,
                                     DetalleDocumentoVinculanteAdopcionDto dto,
                                     DocumentoAdopcion doc,
                                     String seccionActiva) {
        boolean documentoVinculanteCerrado = esDocumentoVinculanteCerrado(dto, doc);
        boolean puedeConfirmarEntrega = false;
        if (!documentoVinculanteCerrado) {
            puedeConfirmarEntrega = calcularPuedeConfirmarEntrega(dto, doc);
        }
        boolean animalFallecido = calcularAnimalFallecido(dto, doc);
        boolean documentoVinculanteEntregado = calcularDocumentoVinculanteEntregado(dto, doc);
        boolean documentoVinculanteExtinguidoPorFallecimiento = false;
        if (animalFallecido) {
            documentoVinculanteExtinguidoPorFallecimiento = esExtinguidoPorFallecimiento(doc);
        }

        model.addAttribute("seccionActiva", seccionActiva);
        model.addAttribute("documentoVinculante", dto);
        model.addAttribute("documentoVinculanteCerrado", documentoVinculanteCerrado);
        model.addAttribute("puedeConfirmarEntrega", puedeConfirmarEntrega);
        model.addAttribute("animalFallecido", animalFallecido);
        model.addAttribute("documentoVinculanteEntregado", documentoVinculanteEntregado);
        model.addAttribute("documentoVinculanteExtinguidoPorFallecimiento", documentoVinculanteExtinguidoPorFallecimiento);
        model.addAttribute("accionesDocumentoVinculante", AccionDocumentoVinculanteEnum.values());
        model.addAttribute("motivosAnulacionDocumentoVinculante", MotivoAnulacionDocumentoVinculanteEnum.values());
        model.addAttribute("motivosResolucionDocumentoVinculante", MotivoResolucionDocumentoVinculanteEnum.values());
        model.addAttribute("motivosExtincionDocumentoVinculante", MotivoExtincionDocumentoVinculanteEnum.values());
        model.addAttribute("personas", personaService.listarPersonasParaTabla(new FiltrosPersonaAdminDto()));
    }

    private boolean esDocumentoVinculanteCerrado(DetalleDocumentoVinculanteAdopcionDto dto, DocumentoAdopcion doc) {
        boolean cerrado = false;
        if (doc != null) {
            if (doc.getFechaResolucion() != null || doc.getFechaExtincion() != null || doc.getFechaAnulacion() != null) {
                cerrado = true;
            }
        }
        if (!cerrado && dto != null && dto.getEstadoEtiqueta() != null) {
            String estado = dto.getEstadoEtiqueta().trim().toUpperCase(Locale.ROOT);
            if (estado.contains("RESUELT") || estado.contains("EXTING") || estado.contains("ANUL")) {
                cerrado = true;
            }
        }
        return cerrado;
    }

    private boolean esExtinguidoPorFallecimiento(DocumentoAdopcion doc) {
        boolean extinguido = false;
        if (doc != null && doc.getFechaExtincion() != null) {
            if (doc.getMotivoExtincion() == MotivoExtincionDocumentoVinculanteEnum.FALLECIMIENTO_ANIMAL) {
                extinguido = true;
            }
        }
        return extinguido;
    }

    private boolean calcularAnimalFallecido(DetalleDocumentoVinculanteAdopcionDto dto, DocumentoAdopcion doc) {
        boolean fallecido = false;
        Long animalId = obtenerAnimalId(dto, doc);
        if (animalId != null) {
            Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findByAnimal_Id(animalId);
            if (fichaOpt.isPresent()) {
                FichaAnimal ficha = fichaOpt.get();
                if (ficha.getFechaFallecimiento() != null) {
                    fallecido = true;
                }
            }
        }
        return fallecido;
    }

    private boolean calcularDocumentoVinculanteEntregado(DetalleDocumentoVinculanteAdopcionDto dto, DocumentoAdopcion doc) {
        boolean entregado = false;
        Long animalId = obtenerAnimalId(dto, doc);
        if (animalId != null) {
            LocalDateTime inicioCustodia = null;
            if (doc != null && doc.getCustodiaAnimal() != null) {
                inicioCustodia = doc.getCustodiaAnimal().getFechaInicio();
            }
            List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
            if (estancias != null) {
                for (EstanciaAnimal estancia : estancias) {
                    if (!entregado && estancia != null && estancia.getTipoEstancia() == TipoEstanciaEnum.ADOPCION) {
                        boolean pertenece = false;
                        if (inicioCustodia == null || estancia.getFechaInicio() == null) {
                            pertenece = true;
                        } else if (!estancia.getFechaInicio().isBefore(inicioCustodia)) {
                            pertenece = true;
                        }
                        if (pertenece) {
                            entregado = true;
                        }
                    }
                }
            }
        }
        return entregado;
    }

    private Long obtenerAnimalId(DetalleDocumentoVinculanteAdopcionDto dto, DocumentoAdopcion doc) {
        Long animalId = null;
        if (dto != null && dto.getAnimalId() != null) {
            animalId = dto.getAnimalId();
        } else if (doc != null && doc.getCustodiaAnimal() != null && doc.getCustodiaAnimal().getAnimal() != null) {
            animalId = doc.getCustodiaAnimal().getAnimal().getId();
        }
        return animalId;
    }

    private CustodiaAnimal obtenerUltimaCustodia(Long animalId, DocumentoAdopcion doc) {
        CustodiaAnimal ultima = null;
        if (doc != null && doc.getCustodiaAnimal() != null) {
            ultima = doc.getCustodiaAnimal();
        } else if (animalId != null) {
            List<CustodiaAnimal> custodiasActivas = custodiaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
            if (custodiasActivas != null) {
                for (CustodiaAnimal custodia : custodiasActivas) {
                    if (custodia != null) {
                        if (ultima == null) {
                            ultima = custodia;
                        } else {
                            LocalDateTime fechaActual = custodia.getFechaInicio();
                            LocalDateTime fechaUltima = ultima.getFechaInicio();
                            if (fechaActual != null) {
                                if (fechaUltima == null || fechaActual.isAfter(fechaUltima)) {
                                    ultima = custodia;
                                }
                            }
                        }
                    }
                }
            }
        }
        return ultima;
    }

    private boolean existeEstanciaParaSolicitudYPersonaCustodia(Long animalId, CustodiaAnimal custodia) {
        boolean encontrada = false;

        if (animalId != null && custodia != null) {
            Long solicitudIdCustodia = null;
            if (custodia.getSolicitud() != null) {
                solicitudIdCustodia = custodia.getSolicitud().getId();
            }

            Long personaIdCustodia = null;
            if (custodia.getPersona() != null) {
                personaIdCustodia = custodia.getPersona().getId();
            }

            if (solicitudIdCustodia != null && personaIdCustodia != null) {
                List<EstanciaAnimal> estancias = estanciaAnimalService.obtenerHistorialEstanciasPorAnimalId(animalId);
                if (estancias != null) {
                    for (EstanciaAnimal estancia : estancias) {
                        if (!encontrada
                                && estancia != null
                                && estancia.getSolicitud() != null
                                && solicitudIdCustodia.equals(estancia.getSolicitud().getId())
                                && estancia.getPersona() != null
                                && personaIdCustodia.equals(estancia.getPersona().getId())) {
                            encontrada = true;
                        }
                    }
                }
            }
        }

        return encontrada;
    }

    private boolean calcularPuedeConfirmarEntrega(DetalleDocumentoVinculanteAdopcionDto dto, DocumentoAdopcion doc) {
        boolean puede = true;
        if (dto == null || !Boolean.TRUE.equals(dto.isVigente()) || dto.getAnimalId() == null) {
            puede = false;
        }
        if (puede && (doc == null || doc.getFechaAnulacion() != null || doc.getFechaResolucion() != null || doc.getFechaExtincion() != null)) {
            puede = false;
        }
        CustodiaAnimal custodia = null;
        if (puede) {
            custodia = obtenerUltimaCustodia(dto.getAnimalId(), doc);
            if (custodia == null || custodia.getFechaFin() != null) {
                puede = false;
            }
        }
        if (puede && existeEstanciaParaSolicitudYPersonaCustodia(dto.getAnimalId(), custodia)) {
            puede = false;
        }
        return puede;
    }

    private MotivoAnulacionDocumentoVinculanteEnum parsearMotivoAnulacion(String valor) {
        MotivoAnulacionDocumentoVinculanteEnum resultado = null;
        if (valor != null && !valor.isBlank()) {
            try {
                resultado = MotivoAnulacionDocumentoVinculanteEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                resultado = null;
            }
        }
        return resultado;
    }

    private MotivoResolucionDocumentoVinculanteEnum parsearMotivoResolucion(String valor) {
        MotivoResolucionDocumentoVinculanteEnum resultado = null;
        if (valor != null && !valor.isBlank()) {
            try {
                resultado = MotivoResolucionDocumentoVinculanteEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                resultado = null;
            }
        }
        return resultado;
    }

    private MotivoExtincionDocumentoVinculanteEnum parsearMotivoExtincion(String valor) {
        MotivoExtincionDocumentoVinculanteEnum resultado = null;
        if (valor != null && !valor.isBlank()) {
            try {
                resultado = MotivoExtincionDocumentoVinculanteEnum.valueOf(valor.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                resultado = null;
            }
        }
        return resultado;
    }

    private String construirRedireccionDetalle(Long documentoId, String returnUrl) {
        String redireccion = "redirect:/documentosVinculantes/adopcion/" + documentoId;
        if (returnUrl != null && !returnUrl.isBlank()) {
            String urlCodificada = UriUtils.encodeQueryParam(returnUrl, StandardCharsets.UTF_8);
            redireccion = "redirect:/documentosVinculantes/adopcion/" + documentoId + "?returnUrl=" + urlCodificada;
        }
        return redireccion;
    }
}