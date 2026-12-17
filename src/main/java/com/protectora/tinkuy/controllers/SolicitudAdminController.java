package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.DetalleSolicitudAdminDto;
import com.protectora.tinkuy.dto.EstadisticasSolicitudesAdminDto;
import com.protectora.tinkuy.dto.FiltrosSolicitudesAdminDto;
import com.protectora.tinkuy.dto.ListadoSolicitudesAdminDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.CuestionarioDocumentoRepository;
import com.protectora.tinkuy.repositories.CustodiaAnimalRepository;
import com.protectora.tinkuy.repositories.DocumentoAdopcionRepository;
import com.protectora.tinkuy.repositories.FichaAnimalRepository;
import com.protectora.tinkuy.services.ArchivosService;
import com.protectora.tinkuy.services.GestionAdopcionService;
import com.protectora.tinkuy.services.SolicitudService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Controller
@RequestMapping("/solicitud")
public class SolicitudAdminController {

    private static final String VISTA_LISTADO = "solicitudes/solicitudListadoAdminView";
    private static final String VISTA_DETALLE = "solicitudes/solicitudDetalleAdminView";
    private static final String VISTA_GESTION_ADOPCION = "adopciones/gestionarAdopcionView";
    private static final String SECCION_ADMIN = "solicitudes";

    private final SolicitudService solicitudService;
    private final GestionAdopcionService gestionAdopcionService;
    private final CuestionarioDocumentoRepository cuestionarioDocumentoRepository;
    private final CustodiaAnimalRepository custodiaAnimalRepository;
    private final DocumentoAdopcionRepository documentoAdopcionRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final ArchivosService archivosService;

    @GetMapping({"", "/"})
    public String mostrarListadoAdmin(Model model) {
        FiltrosSolicitudesAdminDto filtrosVacios = new FiltrosSolicitudesAdminDto();
        List<ListadoSolicitudesAdminDto> solicitudes = solicitudService.obtenerTodasParaAdmin();
        String vista = renderizarListado(model, solicitudes, filtrosVacios);
        return vista;
    }

    @GetMapping("/filtros")
    public String procesarFiltros(@ModelAttribute("solicitudesFiltroDto") FiltrosSolicitudesAdminDto filtrosDto,
                                  Model model) {
        List<ListadoSolicitudesAdminDto> solicitudes = solicitudService.filtrarParaAdmin(filtrosDto);
        String vista = renderizarListado(model, solicitudes, filtrosDto);
        return vista;
    }

    @GetMapping("/{id}")
    public String mostrarDetalleAdmin(@PathVariable Long id, Model model) {
        DetalleSolicitudAdminDto detalle = solicitudService.obtenerDetalleParaAdmin(id);
        CuestionarioDocumento cuestionario = null;
        Optional<CuestionarioDocumento> cuestionarioOpt = cuestionarioDocumentoRepository
                .findFirstBySolicitud_IdOrderByFechaRegistroDescIdDesc(id);
        if (cuestionarioOpt.isPresent()) {
            cuestionario = cuestionarioOpt.get();
        }
        boolean documentoVinculanteFormalizado = tieneDocumentoVinculanteAdopcionActivo(id);
        boolean animalFallecido = esAnimalFallecido(detalle.getAnimal());
        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("solicitud", detalle.getSolicitud());
        model.addAttribute("nombrePersona", detalle.getNombrePersona());
        model.addAttribute("animal", detalle.getAnimal());
        model.addAttribute("vinculoEtiqueta", detalle.getVinculoEtiqueta());
        model.addAttribute("cuestionario", cuestionario);
        model.addAttribute("documentoVinculanteFormalizado", documentoVinculanteFormalizado);
        model.addAttribute("animalFallecido", animalFallecido);
        return VISTA_DETALLE;
    }

    @GetMapping("/{id}/cuestionario/archivo")
    public ResponseEntity<Resource> servirCuestionario(@PathVariable Long id) {
        Optional<CuestionarioDocumento> cuestionarioOpt = cuestionarioDocumentoRepository
                .findFirstBySolicitud_IdOrderByFechaRegistroDescIdDesc(id);
        if (cuestionarioOpt.isEmpty()) {
            throw new RecursoNoEncontradoException("Cuestionario no encontrado");
        }
        CuestionarioDocumento cuestionario = cuestionarioOpt.get();
        String urlArchivo = cuestionario.getUrlArchivo();
        if (urlArchivo == null) {
            throw new RecursoNoEncontradoException("Archivo de cuestionario no disponible");
        }
        if (urlArchivo.isBlank()) {
            throw new RecursoNoEncontradoException("Archivo de cuestionario no disponible");
        }
        Path rutaArchivo = Path.of(urlArchivo);
        String nombreArchivo = rutaArchivo.getFileName().toString();
        Resource recurso = archivosService.cargarDocumento(nombreArchivo);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(nombreArchivo)
                .build();
        headers.setContentDisposition(disposition);
        ResponseEntity<Resource> respuesta = ResponseEntity.ok()
                .headers(headers)
                .body(recurso);
        return respuesta;
    }

    @PostMapping("/{id}/comentario-interno")
    public String guardarComentarioInterno(@PathVariable Long id,
                                           @RequestParam(value = "comentarioInterno", required = false) String comentarioInterno,
                                           RedirectAttributes redirectAttributes) {
        try {
            solicitudService.actualizarComentarioInterno(id, comentarioInterno);
            redirectAttributes.addFlashAttribute("mensajeExito", "Comentario interno guardado correctamente.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String redireccion = "redirect:/solicitud/" + id;
        return redireccion;
    }

    @PostMapping("/{id}/aceptar")
    public String aceptarSolicitud(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        try {
            solicitudService.aceptarSolicitud(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Solicitud aprobada correctamente.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String redireccion = "redirect:/solicitud/" + id;
        return redireccion;
    }

    @PostMapping("/{id}/rechazar")
    public String rechazarSolicitud(@PathVariable Long id,
                                    @RequestParam(value = "motivo", required = false) String motivo,
                                    RedirectAttributes redirectAttributes) {
        try {
            solicitudService.rechazarSolicitud(id, motivo);
            redirectAttributes.addFlashAttribute("mensajeExito", "La solicitud ha sido rechazada.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String redireccion = "redirect:/solicitud/" + id;
        return redireccion;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarSolicitud(@PathVariable Long id,
                                    @RequestParam(value = "motivo", required = false) String motivo,
                                    RedirectAttributes redirectAttributes) {
        try {
            solicitudService.cancelarSolicitud(id, motivo);
            redirectAttributes.addFlashAttribute("mensajeExito", "La solicitud ha sido cancelada.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String redireccion = "redirect:/solicitud/" + id;
        return redireccion;
    }

    @GetMapping("/{id}/gestionAdopcion")
    public String mostrarGestionAdopcion(@PathVariable Long id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        String destino = VISTA_GESTION_ADOPCION;
        boolean yaFormalizada = tieneDocumentoVinculanteAdopcionActivo(id);
        if (yaFormalizada) {
            redirectAttributes.addFlashAttribute(
                    "mensajeAlertaDocumentoVinculante",
                    "Esta solicitud ya tiene el contrato de adopción formalizado."
            );
            destino = "redirect:/documentosVinculantes/adopcion/solicitud/" + id;
        } else {
            DetalleSolicitudAdminDto detalle = solicitudService.obtenerDetalleParaAdmin(id);
            boolean animalFallecido = esAnimalFallecido(detalle.getAnimal());
            model.addAttribute("seccionActiva", SECCION_ADMIN);
            model.addAttribute("solicitud", detalle.getSolicitud());
            model.addAttribute("nombrePersona", detalle.getNombrePersona());
            model.addAttribute("animal", detalle.getAnimal());
            model.addAttribute("vinculoEtiqueta", detalle.getVinculoEtiqueta());
            model.addAttribute("yaFormalizada", yaFormalizada);
            model.addAttribute("animalFallecido", animalFallecido);
        }
        return destino;
    }

    @PostMapping("/{id}/gestionAdopcion/formalizar")
    public String formalizarAdopcion(@PathVariable Long id,
                                     @RequestParam(value = "archivoDocumentoVinculante", required = false) MultipartFile archivoDocumentoVinculante,
                                     @RequestParam(value = "fechaFirma", required = false) LocalDate fechaFirma,
                                     @RequestParam(value = "fechaLimiteEsterilizacion", required = false) LocalDate fechaLimiteEsterilizacion,
                                     @RequestParam(value = "observaciones", required = false) String observaciones,
                                     RedirectAttributes redirectAttributes) {
        String destino = "redirect:/solicitud/" + id + "/gestionAdopcion";
        try {
            gestionAdopcionService.formalizarAdopcion(
                    id,
                    archivoDocumentoVinculante,
                    fechaFirma,
                    fechaLimiteEsterilizacion,
                    observaciones
            );
            redirectAttributes.addFlashAttribute("mensajeExito", "Adopción formalizada correctamente.");
            destino = "redirect:/documentosVinculantes/adopcion/solicitud/" + id;
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return destino;
    }

    @PostMapping("/{id}/gestionAdopcion/confirmar-esterilizacion")
    public String confirmarEsterilizacion(@PathVariable Long id,
                                          @RequestParam(value = "fechaEsterilizacionAcreditada", required = false) LocalDate fechaEsterilizacionAcreditada,
                                          RedirectAttributes redirectAttributes) {
        try {
            gestionAdopcionService.confirmarEsterilizacion(id, fechaEsterilizacionAcreditada);
            redirectAttributes.addFlashAttribute("mensajeExito", "Esterilización confirmada correctamente.");
        } catch (ValidacionException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        String redireccion = "redirect:/solicitud/" + id + "/gestionAdopcion";
        return redireccion;
    }

    private boolean esAnimalFallecido(Animal animal) {
        boolean fallecido = false;
        if (animal != null && animal.getId() != null) {
            Optional<FichaAnimal> fichaOpt = fichaAnimalRepository.findById(animal.getId());
            if (fichaOpt.isPresent()) {
                FichaAnimal ficha = fichaOpt.get();
                if (ficha.getFechaFallecimiento() != null) {
                    fallecido = true;
                }
            }
        }
        return fallecido;
    }

    private boolean tieneDocumentoVinculanteAdopcionActivo(Long solicitudId) {
        boolean formalizada = false;
        Optional<CustodiaAnimal> custodiaOpt = custodiaAnimalRepository.findFirstBySolicitud_IdOrderByIdDesc(solicitudId);
        if (custodiaOpt.isPresent()) {
            Long custodiaId = custodiaOpt.get().getId();
            List<DocumentoAdopcion> documentosVigentes = documentoAdopcionRepository
                    .findVigentesByCustodiaAnimalId(custodiaId);
            if (documentosVigentes != null && !documentosVigentes.isEmpty()) {
                formalizada = true;
            } else if (custodiaId != null) {
                List<DocumentoAdopcion> todos = documentoAdopcionRepository.findAll();
                if (todos != null) {
                    for (DocumentoAdopcion d : todos) {
                        if (d != null && d.getCustodiaAnimal() != null && custodiaId.equals(d.getCustodiaAnimal().getId())) {
                            formalizada = true;
                        }
                    }
                }
            }
        }
        return formalizada;
    }

    private String renderizarListado(Model model,
                                     List<ListadoSolicitudesAdminDto> solicitudes,
                                     FiltrosSolicitudesAdminDto filtrosDto) {
        EstadisticasSolicitudesAdminDto estadisticas = solicitudService.obtenerEstadisticasAdmin();
        model.addAttribute("seccionActiva", SECCION_ADMIN);
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("solicitudesFiltroDto", filtrosDto);
        model.addAttribute("solicitudesTablaDto", solicitudes);
        model.addAttribute("tiposSolicitud", TipoSolicitudEnum.values());
        model.addAttribute("estadosSolicitud", EstadoSolicitudEnum.values());
        return VISTA_LISTADO;
    }
}