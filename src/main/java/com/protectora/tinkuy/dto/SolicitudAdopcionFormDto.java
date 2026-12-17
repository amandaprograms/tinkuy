package com.protectora.tinkuy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudAdopcionFormDto {

    @NotNull(message = "Debe indicarse un animal válido")
    @Positive(message = "Debe indicarse un animal válido")
    private Long animalId;

    @Valid
    private FichaPersonaFormDto fichaPersona = new FichaPersonaFormDto();

    @Size(max = 2000, message = "Los comentarios no pueden superar los 2000 caracteres")
    private String comentariosSolicitud;

    private MultipartFile archivoCuestionario;
}