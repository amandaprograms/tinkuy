package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.FichaPersonaFormDto;
import com.protectora.tinkuy.entities.FichaPersona;
import com.protectora.tinkuy.entities.Pais;
import com.protectora.tinkuy.entities.Persona;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.repositories.FichaPersonaRepository;
import com.protectora.tinkuy.repositories.PaisRepository;
import com.protectora.tinkuy.repositories.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class FichaPersonaServiceImpl implements FichaPersonaService {

    private final FichaPersonaRepository fichaPersonaRepository;
    private final PersonaRepository personaRepository;
    private final PaisRepository paisRepository;

    @Override
    public FichaPersonaFormDto cargarFormulario(Long personaId) {
        FichaPersonaFormDto dto = new FichaPersonaFormDto();
        Optional<FichaPersona> optional = fichaPersonaRepository.findById(personaId);
        if (optional.isPresent()) {
            FichaPersona ficha = optional.get();
            dto.setTipoDocumentoIdentidad(ficha.getTipoDocumentoIdentidad());
            dto.setNumeroDocumentoIdentidad(ficha.getNumeroDocumentoIdentidad());
            dto.setFechaNacimiento(ficha.getFechaNacimiento());
            dto.setDireccionBasica(ficha.getDireccionBasica());
            dto.setDetallesDireccion(ficha.getDetallesDireccion());
            dto.setCodigoPostal(ficha.getCodigoPostal());
            dto.setCiudad(ficha.getCiudad());
            dto.setProvinciaEstado(ficha.getProvinciaEstado());
            if (ficha.getPais() != null) {
                dto.setPaisId(ficha.getPais().getId());
            }
        }
        return dto;
    }

    @Override
    public boolean estaCompleta(Long personaId) {
        boolean completa = false;
        Optional<FichaPersona> optional = fichaPersonaRepository.findById(personaId);
        if (optional.isPresent()) {
            FichaPersona ficha = optional.get();
            boolean datosValidos = true;
            if (ficha.getTipoDocumentoIdentidad() == null) {
                datosValidos = false;
            }
            if (!hasText(ficha.getNumeroDocumentoIdentidad())) {
                datosValidos = false;
            }
            if (ficha.getFechaNacimiento() == null) {
                datosValidos = false;
            }
            if (!hasText(ficha.getDireccionBasica())) {
                datosValidos = false;
            }
            if (!hasText(ficha.getCodigoPostal())) {
                datosValidos = false;
            }
            if (!hasText(ficha.getCiudad())) {
                datosValidos = false;
            }
            if (!hasText(ficha.getProvinciaEstado())) {
                datosValidos = false;
            }
            if (ficha.getPais() == null) {
                datosValidos = false;
            }
            if (datosValidos) {
                completa = true;
            }
        }
        return completa;
    }

    @Override
    @Transactional
    public FichaPersona guardarDesdeSolicitud(Long personaId, FichaPersonaFormDto dto) {
        Optional<Persona> personaOptional = personaRepository.findById(personaId);
        if (personaOptional.isEmpty()) {
            throw new IllegalArgumentException("Persona no encontrada");
        }
        Persona persona = personaOptional.get();

        Optional<Pais> paisOptional = paisRepository.findById(dto.getPaisId());
        if (paisOptional.isEmpty()) {
            throw new ValidacionException("paisId", "El país seleccionado no existe");
        }
        Pais pais = paisOptional.get();

        String documentoNormalizado = dto.getNumeroDocumentoIdentidad().trim().toUpperCase();
        Optional<FichaPersona> existenteOptional = fichaPersonaRepository.findByTipoDocumentoIdentidadAndNumeroDocumentoIdentidad(dto.getTipoDocumentoIdentidad(), documentoNormalizado);
        if (existenteOptional.isPresent()) {
            FichaPersona existente = existenteOptional.get();
            if (!existente.getId().equals(persona.getId())) {
                throw new ValidacionException(
                        "numeroDocumentoIdentidad",
                        "Ya existe otra ficha registrada con ese tipo y número de documento"
                );
            }
        }

        FichaPersona ficha = obtenerOCrearFicha(persona);
        ficha.setTipoDocumentoIdentidad(dto.getTipoDocumentoIdentidad());
        ficha.setNumeroDocumentoIdentidad(documentoNormalizado);
        ficha.setFechaNacimiento(dto.getFechaNacimiento());
        ficha.setDireccionBasica(dto.getDireccionBasica().trim());
        ficha.setDetallesDireccion(trimOrEmpty(dto.getDetallesDireccion()));
        ficha.setCodigoPostal(dto.getCodigoPostal().trim());
        ficha.setCiudad(dto.getCiudad().trim());
        ficha.setProvinciaEstado(dto.getProvinciaEstado().trim());
        ficha.setPais(pais);

        persona.setFechaActualizacion(LocalDateTime.now());
        personaRepository.save(persona);

        FichaPersona fichaGuardada = fichaPersonaRepository.save(ficha);
        return fichaGuardada;
    }

    private FichaPersona obtenerOCrearFicha(Persona persona) {
        FichaPersona resultado = new FichaPersona();
        resultado.setId(persona.getId());
        resultado.setPersona(persona);
        Optional<FichaPersona> optional = fichaPersonaRepository.findById(persona.getId());
        if (optional.isPresent()) {
            resultado = optional.get();
        }
        return resultado;
    }

    private String trimOrEmpty(String valor) {
        String limpio = "";
        if (valor != null) {
            limpio = valor.trim();
        }
        return limpio;
    }

    private boolean hasText(String valor) {
        boolean tieneTexto = false;
        if (valor != null) {
            String limpio = valor.trim();
            if (!limpio.isEmpty()) {
                tieneTexto = true;
            }
        }
        return tieneTexto;
    }
}