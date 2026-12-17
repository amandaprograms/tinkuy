package com.protectora.tinkuy.controllers;

import com.protectora.tinkuy.dto.FichaPersonaFormDto;
import com.protectora.tinkuy.dto.SolicitudAdopcionFormDto;
import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.CuestionarioDocumento;
import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import com.protectora.tinkuy.exceptions.LimiteSolicitudes24hException;
import com.protectora.tinkuy.exceptions.SolicitudPendienteExistenteException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.services.AdopcionService;
import com.protectora.tinkuy.services.FichaPersonaService;
import com.protectora.tinkuy.services.ImagenAnimalService;
import com.protectora.tinkuy.services.PaisService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/adoptar")
@RequiredArgsConstructor
public class AdopcionController {

    private static final String ATRIBUTO_ANIMAL_PENDIENTE = "adopcionAnimalIdPendiente";
    private static final String VISTA_SOLICITUD_ADOPCION = "adopciones/solicitarAdopcionView";
    private static final String VISTA_SOLICITUD_ENVIADA = "adopciones/solicitudAdopcionEnviadaView";
    private static final String VISTA_LIMITE_SOLICITUDES = "adopciones/limiteSolicitudesView";
    private static final String VISTA_SOLICITUD_PENDIENTE = "adopciones/solicitudPendienteView";
    private static final String RUTA_PLANTILLA_CUESTIONARIO = "plantillas/cuestionario-adopcion.pdf";
    private static final String NOMBRE_DESCARGA_CUESTIONARIO = "cuestionario-adopcion.pdf";
    private static final String REDIRECT_LOGIN = "redirect:/login";
    private static final String REDIRECT_ANIMALES = "redirect:/animales";
    private static final String REDIRECT_SOLICITUD_ENVIADA = "redirect:/adoptar/enviada";
    private static final String REDIRECT_LIMITE_SOLICITUDES = "redirect:/adoptar/limite";
    private static final String REDIRECT_SOLICITUD_PENDIENTE = "redirect:/adoptar/pendiente";

    private final AdopcionService adopcionService;
    private final FichaPersonaService fichaPersonaService;
    private final PaisService paisService;
    private final ImagenAnimalService imagenAnimalService;

    private Set<String> obtenerCamposFichaPersona() {
        Set<String> campos = new HashSet<>();
        campos.add("tipoDocumentoIdentidad");
        campos.add("numeroDocumentoIdentidad");
        campos.add("fechaNacimiento");
        campos.add("direccionBasica");
        campos.add("detallesDireccion");
        campos.add("codigoPostal");
        campos.add("ciudad");
        campos.add("provinciaEstado");
        campos.add("paisId");
        return campos;
    }

    @GetMapping
    public String mostrarFormularioAdopcion(@RequestParam(value = "animalId", required = false) Long animalId,
                                            Principal principal,
                                            HttpSession session,
                                            Model model,
                                            RedirectAttributes redirectAttributes) {
        String destino = VISTA_SOLICITUD_ADOPCION;
        if (principal == null) {
            destino = REDIRECT_LOGIN;
        } else {
            Long idAnimalObjetivo = resolverIdAnimalObjetivo(animalId, session);
            if (idAnimalObjetivo == null) {
                redirectAttributes.addFlashAttribute("mensajeError", "Debes seleccionar un animal para solicitar adopción.");
                destino = REDIRECT_ANIMALES;
            } else {
                session.setAttribute(ATRIBUTO_ANIMAL_PENDIENTE, idAnimalObjetivo);
                Persona persona = adopcionService.obtenerPersonaDeUsuario(principal.getName());
                if (persona == null) {
                    redirectAttributes.addFlashAttribute("mensajeError", "No se encontró un perfil de persona asociado al usuario.");
                    destino = REDIRECT_ANIMALES;
                } else {
                    session.removeAttribute(ATRIBUTO_ANIMAL_PENDIENTE);
                    SolicitudAdopcionFormDto formDto = new SolicitudAdopcionFormDto();
                    formDto.setAnimalId(idAnimalObjetivo);
                    FichaPersonaFormDto fichaDto = fichaPersonaService.cargarFormulario(persona.getId());
                    formDto.setFichaPersona(fichaDto);
                    cargarVistaSolicitud(model, persona, idAnimalObjetivo, formDto);
                }
            }
        }
        return destino;
    }

    private Long resolverIdAnimalObjetivo(Long animalId, HttpSession session) {
        Long resultado = null;
        if (animalId != null) {
            resultado = animalId;
        } else {
            Object pendiente = session.getAttribute(ATRIBUTO_ANIMAL_PENDIENTE);
            if (pendiente instanceof Long) {
                resultado = (Long) pendiente;
            }
        }
        return resultado;
    }

    @GetMapping("/cuestionario/descargar")
    public ResponseEntity<Resource> descargarPlantillaCuestionario() {
        ClassPathResource recurso = new ClassPathResource(RUTA_PLANTILLA_CUESTIONARIO);
        ResponseEntity<Resource> respuesta = ResponseEntity.notFound().build();
        if (recurso.exists() && recurso.isReadable()) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(
                    ContentDisposition.attachment()
                            .filename(NOMBRE_DESCARGA_CUESTIONARIO)
                            .build()
            );
            respuesta = ResponseEntity.ok()
                    .headers(headers)
                    .body(recurso);
        }
        return respuesta;
    }

    @PostMapping
    public String enviarSolicitud(@Valid @ModelAttribute("solicitudAdopcionDto") SolicitudAdopcionFormDto dto,
                                  BindingResult bindingResult,
                                  Principal principal,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        String destino = VISTA_SOLICITUD_ADOPCION;
        if (principal == null) {
            destino = REDIRECT_LOGIN;
        } else {
            Persona persona = adopcionService.obtenerPersonaDeUsuario(principal.getName());
            if (persona == null) {
                redirectAttributes.addFlashAttribute("mensajeError", "No se encontró un perfil de persona asociado al usuario.");
                destino = REDIRECT_ANIMALES;
            } else {
                if (dto.getFichaPersona() == null) {
                    FichaPersonaFormDto fichaDto = fichaPersonaService.cargarFormulario(persona.getId());
                    dto.setFichaPersona(fichaDto);
                }
                if (bindingResult.hasErrors()) {
                    cargarVistaSolicitud(model, persona, dto.getAnimalId(), dto);
                } else {
                    try {
                        fichaPersonaService.guardarDesdeSolicitud(persona.getId(), dto.getFichaPersona());
                        adopcionService.enviarSolicitudAdopcion(principal.getName(), dto);
                        redirectAttributes.addFlashAttribute("animalId", dto.getAnimalId());
                        destino = REDIRECT_SOLICITUD_ENVIADA;
                    } catch (LimiteSolicitudes24hException e) {
                        redirectAttributes.addFlashAttribute("animalId", dto.getAnimalId());
                        destino = REDIRECT_LIMITE_SOLICITUDES;
                    } catch (SolicitudPendienteExistenteException e) {
                        redirectAttributes.addFlashAttribute("animalId", dto.getAnimalId());
                        redirectAttributes.addFlashAttribute("mensajeSolicitudPendiente", e.getMessage());
                        destino = REDIRECT_SOLICITUD_PENDIENTE;
                    } catch (ValidacionException e) {
                        registrarErrorValidacion(bindingResult, e);
                        cargarVistaSolicitud(model, persona, dto.getAnimalId(), dto);
                    }
                }
            }
        }
        return destino;
    }

    @GetMapping("/enviada")
    public String mostrarConfirmacionSolicitud(@RequestParam(value = "animalId", required = false) Long animalId,
                                               Model model,
                                               Principal principal) {
        String destino = VISTA_SOLICITUD_ENVIADA;
        Long idEfectivo = resolverAnimalIdModelo(animalId, model);
        if (principal == null) {
            destino = REDIRECT_LOGIN;
        } else if (idEfectivo == null) {
            destino = REDIRECT_ANIMALES;
        }
        return destino;
    }

    @GetMapping("/limite")
    public String mostrarLimiteSolicitudes(@RequestParam(value = "animalId", required = false) Long animalId,
                                           Model model,
                                           Principal principal) {
        String destino = VISTA_LIMITE_SOLICITUDES;
        Long idEfectivo = resolverAnimalIdModelo(animalId, model);
        if (principal == null) {
            destino = REDIRECT_LOGIN;
        } else if (idEfectivo == null) {
            destino = REDIRECT_ANIMALES;
        }
        return destino;
    }

    @GetMapping("/pendiente")
    public String mostrarSolicitudPendiente(@RequestParam(value = "animalId", required = false) Long animalId,
                                            Model model,
                                            Principal principal) {
        String destino = VISTA_SOLICITUD_PENDIENTE;
        Long idEfectivo = resolverAnimalIdModelo(animalId, model);
        if (principal == null) {
            destino = REDIRECT_LOGIN;
        } else if (idEfectivo == null) {
            destino = REDIRECT_ANIMALES;
        }
        return destino;
    }

    @ModelAttribute("animal")
    public Animal cargarAnimalConfirmacion(@RequestParam(value = "animalId", required = false) Long animalId,
                                           Model model) {
        Long idEfectivo = resolverAnimalIdModelo(animalId, model);
        Animal animal = null;
        if (idEfectivo != null) {
            animal = adopcionService.obtenerAnimalPorId(idEfectivo);
        }
        return animal;
    }

    private Long resolverAnimalIdModelo(Long paramAnimalId, Model model) {
        Long resultado = null;
        if (paramAnimalId != null) {
            resultado = paramAnimalId;
        } else {
            Object attr = model.getAttribute("animalId");
            if (attr instanceof Long) {
                resultado = (Long) attr;
            }
        }
        return resultado;
    }

    private void registrarErrorValidacion(BindingResult bindingResult, ValidacionException e) {
        String campo = e.getCampo();
        if (campo != null && !campo.isBlank()) {
            String rutaCampo = resolverRutaCampo(campo);
            bindingResult.rejectValue(rutaCampo, "error." + rutaCampo, e.getMessage());
        } else {
            bindingResult.reject("solicitudAdopcionDto", e.getMessage());
        }
    }

    private String resolverRutaCampo(String campo) {
        String ruta = campo;
        if (!campo.startsWith("fichaPersona.")) {
            Set<String> camposFicha = obtenerCamposFichaPersona();
            if (camposFicha.contains(campo)) {
                ruta = "fichaPersona." + campo;
            }
        }
        return ruta;
    }

    private String obtenerFotoAnimalUrl(Long animalId) {
        String fotoUrl = "";
        List<ImagenAnimal> imagenesAnimal = imagenAnimalService.obtenerPorAnimalId(animalId);
        if (imagenesAnimal != null) {
            for (ImagenAnimal imagen : imagenesAnimal) {
                if (imagen != null && imagen.getUrlArchivo() != null && !imagen.getUrlArchivo().isBlank()) {
                    if (fotoUrl.isEmpty()) {
                        fotoUrl = "/archivos/" + imagen.getUrlArchivo();
                    }
                }
            }
        }
        return fotoUrl;
    }

    private void cargarVistaSolicitud(Model model,
                                      Persona persona,
                                      Long animalId,
                                      SolicitudAdopcionFormDto formDto) {
        Optional<CuestionarioDocumento> cuestionarioPrevio = adopcionService.buscarCuestionarioPrevio(persona);
        Animal animal = adopcionService.obtenerAnimalPorId(animalId);
        String fotoAnimalUrl = obtenerFotoAnimalUrl(animalId);
        CuestionarioDocumento cuestionarioRegistrado = null;
        if (cuestionarioPrevio.isPresent()) {
            cuestionarioRegistrado = cuestionarioPrevio.get();
        }
        model.addAttribute("persona", persona);
        model.addAttribute("animal", animal);
        model.addAttribute("fotoAnimalUrl", fotoAnimalUrl);
        model.addAttribute("solicitudAdopcionDto", formDto);
        model.addAttribute("tiposDocumento", TipoDocumentoIdentidadEnum.values());
        model.addAttribute("paises", paisService.obtenerTodos());
        model.addAttribute("tieneCuestionario", cuestionarioPrevio.isPresent());
        model.addAttribute("cuestionarioPrevio", cuestionarioRegistrado);
        model.addAttribute("urlDescargaCuestionario", "/adoptar/cuestionario/descargar");
    }
}

