package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.SolicitudAdopcionFormDto;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.exceptions.LimiteSolicitudes24hException;
import com.protectora.tinkuy.exceptions.SolicitudPendienteExistenteException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.AdopcionMapper;
import com.protectora.tinkuy.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdopcionServiceImpl implements AdopcionService {

    private static final int MAX_SOLICITUDES_24H = 3;

    private final UsuarioRepository usuarioRepository;
    private final FichaPersonaRepository fichaPersonaRepository;
    private final AnimalRepository animalRepository;
    private final SolicitudRepository solicitudRepository;
    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;
    private final CuestionarioDocumentoRepository cuestionarioDocumentoRepository;
    private final ArchivosService archivosService;
    private final AdopcionMapper adopcionMapper;

    @Override
    @Transactional(readOnly = true)
    public Persona obtenerPersonaDeUsuario(String nombreUsuario) {
        Persona personaEncontrada = null;
        if (nombreUsuario != null) {
            if (!nombreUsuario.isBlank()) {
                Optional<Usuario> usuarioOpt = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
                if (usuarioOpt.isPresent()) {
                    Usuario usuario = usuarioOpt.get();
                    personaEncontrada = usuario.getPersona();
                }
            }
        }
        return personaEncontrada;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneFichaPersonaCompleta(Persona persona) {
        boolean completa = false;
        if (persona != null) {
            if (persona.getId() != null) {
                Optional<FichaPersona> fichaOpt = fichaPersonaRepository.findById(persona.getId());
                if (fichaOpt.isPresent()) {
                    FichaPersona ficha = fichaOpt.get();
                    boolean sinSupresion = false;
                    if (ficha.getFechaSupresionLegal() == null) {
                        sinSupresion = true;
                    }
                    boolean tieneTipoDoc = false;
                    if (ficha.getTipoDocumentoIdentidad() != null) {
                        tieneTipoDoc = true;
                    }
                    boolean tieneNumDoc = false;
                    if (ficha.getNumeroDocumentoIdentidad() != null) {
                        if (!ficha.getNumeroDocumentoIdentidad().isBlank()) {
                            tieneNumDoc = true;
                        }
                    }
                    boolean tieneFechaNac = false;
                    if (ficha.getFechaNacimiento() != null) {
                        tieneFechaNac = true;
                    }
                    boolean tieneDireccion = false;
                    if (ficha.getDireccionBasica() != null) {
                        if (!ficha.getDireccionBasica().isBlank()) {
                            tieneDireccion = true;
                        }
                    }
                    boolean tieneCp = false;
                    if (ficha.getCodigoPostal() != null) {
                        if (!ficha.getCodigoPostal().isBlank()) {
                            tieneCp = true;
                        }
                    }
                    boolean tieneCiudad = false;
                    if (ficha.getCiudad() != null) {
                        if (!ficha.getCiudad().isBlank()) {
                            tieneCiudad = true;
                        }
                    }
                    boolean tieneProvincia = false;
                    if (ficha.getProvinciaEstado() != null) {
                        if (!ficha.getProvinciaEstado().isBlank()) {
                            tieneProvincia = true;
                        }
                    }
                    boolean tienePais = false;
                    if (ficha.getPais() != null) {
                        tienePais = true;
                    }
                    boolean datosBasicosOk = false;
                    if (sinSupresion) {
                        if (tieneTipoDoc) {
                            if (tieneNumDoc) {
                                if (tieneFechaNac) {
                                    datosBasicosOk = true;
                                }
                            }
                        }
                    }
                    boolean direccionOk = false;
                    if (tieneDireccion) {
                        if (tieneCp) {
                            if (tieneCiudad) {
                                if (tieneProvincia) {
                                    if (tienePais) {
                                        direccionOk = true;
                                    }
                                }
                            }
                        }
                    }
                    if (datosBasicosOk) {
                        if (direccionOk) {
                            completa = true;
                        }
                    }
                }
            }
        }
        return completa;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CuestionarioDocumento> buscarCuestionarioPrevio(Persona persona) {
        Optional<CuestionarioDocumento> resultado = Optional.empty();
        if (persona != null) {
            if (persona.getId() != null) {
                resultado = cuestionarioDocumentoRepository.findFirstBySolicitud_Persona_IdOrderByFechaRegistroDescIdDesc(persona.getId());
            }
        }
        return resultado;
    }

    @Override
    @Transactional(readOnly = true)
    public Animal obtenerAnimalPorId(Long animalId) {
        if (animalId == null) {
            throw new ValidacionException("animalId", "Debe indicarse un animal válido.");
        }
        Optional<Animal> animalOpt = animalRepository.findById(animalId);
        if (animalOpt.isEmpty()) {
            throw new ValidacionException("animalId", "No se ha encontrado el animal indicado.");
        }
        Animal animal = animalOpt.get();
        return animal;
    }

    @Override
    @Transactional
    public Solicitud enviarSolicitudAdopcion(String nombreUsuario, SolicitudAdopcionFormDto dto) {
        if (dto == null) {
            throw new ValidacionException("animalId", "No se ha indicado el animal para la solicitud.");
        }
        if (dto.getAnimalId() == null) {
            throw new ValidacionException("animalId", "No se ha indicado el animal para la solicitud.");
        }
        Persona persona = obtenerPersonaDeUsuario(nombreUsuario);
        if (persona == null) {
            throw new ValidacionException("No se encontró una persona vinculada al usuario actual.");
        }
        LocalDateTime haceVeinticuatroHoras = LocalDateTime.now().minusHours(24);
        long solicitudesUltimas24h = solicitudRepository
                .countByPersona_IdAndFechaSolicitudGreaterThanEqual(persona.getId(), haceVeinticuatroHoras);
        if (solicitudesUltimas24h >= MAX_SOLICITUDES_24H) {
            throw new LimiteSolicitudes24hException(
                    "Has alcanzado el límite de solicitudes en las últimas 24 horas."
            );
        }
        boolean yaTienePendiente = false;
        if (solicitudRepository.existsSolicitudPendienteParaAnimal(
                persona.getId(),
                dto.getAnimalId(),
                EstadoSolicitudEnum.PENDIENTE
        )) {
            yaTienePendiente = true;
        }
        if (yaTienePendiente) {
            throw new SolicitudPendienteExistenteException(
                    "Ya existe una solicitud pendiente asociada a tu perfil para este animal. Debes esperar a que se resuelva"
            );
        }
        boolean fichaCompleta = false;
        if (tieneFichaPersonaCompleta(persona)) {
            fichaCompleta = true;
        }
        if (!fichaCompleta) {
            throw new ValidacionException("Debes completar la ficha de persona antes de enviar la solicitud.");
        }
        Optional<CuestionarioDocumento> cuestionarioPrevio = buscarCuestionarioPrevio(persona);
        MultipartFile archivoSubido = dto.getArchivoCuestionario();
        boolean hayArchivoNuevo = false;
        if (archivoSubido != null) {
            if (!archivoSubido.isEmpty()) {
                hayArchivoNuevo = true;
            }
        }
        boolean tieneCuestionarioValido = false;
        if (hayArchivoNuevo) {
            tieneCuestionarioValido = true;
        }
        if (cuestionarioPrevio.isPresent()) {
            tieneCuestionarioValido = true;
        }
        if (!tieneCuestionarioValido) {
            throw new ValidacionException(
                    "archivoCuestionario",
                    "Debes descargar, rellenar y subir el cuestionario de adopción para enviar la solicitud."
            );
        }
        Animal animal = obtenerAnimalPorId(dto.getAnimalId());
        LocalDateTime ahora = LocalDateTime.now();
        Path rutaGuardada = null;
        String urlArchivo = "";
        String hashSha256 = "";
        Solicitud solicitudGuardada = null;
        try {
            if (hayArchivoNuevo) {
                rutaGuardada = archivosService.guardarPdfDocumentoVinculante(archivoSubido);
                urlArchivo = archivosService.obtenerUrlRelativa(rutaGuardada);
                hashSha256 = archivosService.calcularSha256(rutaGuardada);
            } else {
                CuestionarioDocumento previo = cuestionarioPrevio.get();
                urlArchivo = previo.getUrlArchivo();
                hashSha256 = previo.getHashIntegridad();
            }
            Solicitud nuevaSolicitud = adopcionMapper.toSolicitudAdopcion(persona, dto, ahora);
            solicitudGuardada = solicitudRepository.save(nuevaSolicitud);
            CandidaturaAdopcion nuevaCandidatura = adopcionMapper.toCandidaturaAdopcion(solicitudGuardada, animal, ahora);
            candidaturaAdopcionRepository.save(nuevaCandidatura);
            CuestionarioDocumento nuevoDocumento = adopcionMapper.toCuestionarioDocumento(
                    solicitudGuardada,
                    urlArchivo,
                    hashSha256,
                    ahora
            );
            cuestionarioDocumentoRepository.save(nuevoDocumento);
        } catch (RuntimeException e) {
            archivosService.eliminarSilenciosamente(rutaGuardada);
            throw e;
        }
        return solicitudGuardada;
    }
}