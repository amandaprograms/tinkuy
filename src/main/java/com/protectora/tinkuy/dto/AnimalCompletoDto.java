package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.MotivoUrgenciaEnum;
import com.protectora.tinkuy.enumerations.SexoAnimalEnum;
import com.protectora.tinkuy.enumerations.TamanoAnimalEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnimalCompletoDto {

    private String nombre;

    @NotNull(message = "Debes seleccionar una especie")
    private Long especieId;

    @NotNull(message = "Debes seleccionar una raza")
    private Long razaId;

    @NotNull(message = "Debes indicar el sexo del animal")
    private SexoAnimalEnum sexo;

    @NotNull(message = "Debes indicar el tamaño del animal")
    private TamanoAnimalEnum tamano;

    private TipoEstanciaEnum ubicacionInicial;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    private boolean fechaNacimientoEstimada;

    private boolean fallecido;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFallecimiento;

    private boolean fechaFallecimientoEstimada;

    @Size(max = 15, message = "El número de microchip no puede superar los 15 caracteres")
    private String numeroMicrochip;

    private Boolean ppp;

    private Boolean esterilizado;
    private Boolean desparasitadoInterno;
    private Boolean desparasitadoExterno;
    private Boolean vacunasAlDia;

    private Boolean compatibilidadPerros;
    private Boolean compatibilidadGatos;
    private Boolean compatibilidadNinos;

    private String historia;

    private boolean urgente;
    private MotivoUrgenciaEnum motivoUrgencia;
    private String detalleUrgencia;

    private boolean disponibleAdopcion;
    private boolean disponibleAcogida;

    private List<MultipartFile> imagenesAGuardar = new ArrayList<>();
    private Integer imagenPrincipal;
    private List<ImagenAnimalDto> imagenesExistentes = new ArrayList<>();
    private List<Long> imagenesAEliminar = new ArrayList<>();
    private String ordenImagenes;

}