package com.protectora.tinkuy.mappers;

import com.protectora.tinkuy.dto.*;
import com.protectora.tinkuy.entities.*;
import com.protectora.tinkuy.enumerations.MotivoAnulacionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoExtincionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoResolucionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import org.mapstruct.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class AnimalMapper {

    @Mapping(target = "id", ignore = true)
    public abstract EstanciaAnimal toEstanciaAnimal(Animal animal,
                                                    TipoEstanciaEnum tipoEstancia,
                                                    LocalDateTime fechaInicio,
                                                    String observaciones);

    public MotivoAnulacionDocumentoVinculanteEnum parsearMotivoAnulacion(String valor) {
        MotivoAnulacionDocumentoVinculanteEnum motivo = parsearEnumSeguro(MotivoAnulacionDocumentoVinculanteEnum.class, valor);
        return motivo;
    }

    public MotivoResolucionDocumentoVinculanteEnum parsearMotivoResolucion(String valor) {
        MotivoResolucionDocumentoVinculanteEnum motivo = parsearEnumSeguro(MotivoResolucionDocumentoVinculanteEnum.class, valor);
        return motivo;
    }

    public MotivoExtincionDocumentoVinculanteEnum parsearMotivoExtincion(String valor) {
        MotivoExtincionDocumentoVinculanteEnum motivo = parsearEnumSeguro(MotivoExtincionDocumentoVinculanteEnum.class, valor);
        return motivo;
    }

    private <E extends Enum<E>> E parsearEnumSeguro(Class<E> enumClass, String valor) {
        E resultado = null;
        if (valor != null && !valor.isBlank()) {
            String normalizado = valor.trim().toUpperCase(Locale.ROOT);
            for (E constante : enumClass.getEnumConstants()) {
                if (resultado == null && constante.name().equals(normalizado)) {
                    resultado = constante;
                }
            }
        }
        return resultado;
    }

    public List<ListadoAnimalesAdminDto> toListadoDtoList(List<FichaAnimal> fichas,
                                                          List<ImagenAnimal> imagenesPrincipales,
                                                          Map<Long, String> situacionesPorAnimal) {
        List<ListadoAnimalesAdminDto> listadoDto = new ArrayList<>();
        if (fichas != null && !fichas.isEmpty()) {
            Map<Long, ImagenAnimal> imagenesPorAnimal = new HashMap<>();
            if (imagenesPrincipales != null) {
                for (ImagenAnimal imagen : imagenesPrincipales) {
                    if (imagen != null && imagen.getAnimal() != null && imagen.getAnimal().getId() != null) {
                        imagenesPorAnimal.put(imagen.getAnimal().getId(), imagen);
                    }
                }
            }
            for (FichaAnimal ficha : fichas) {
                if (ficha != null && ficha.getAnimal() != null && ficha.getAnimal().getId() != null) {
                    Animal animal = ficha.getAnimal();
                    ImagenAnimal imagenPrincipal = imagenesPorAnimal.get(animal.getId());
                    String situacion = null;
                    if (situacionesPorAnimal != null) {
                        situacion = situacionesPorAnimal.get(animal.getId());
                    }
                    ListadoAnimalesAdminDto dto = toListadoDto(animal, ficha, imagenPrincipal, situacion);
                    if (dto != null) {
                        listadoDto.add(dto);
                    }
                }
            }
        }
        return listadoDto;
    }

    @Mapping(source = "animal.id", target = "id")
    @Mapping(source = "animal.ppp", target = "ppp")
    @Mapping(source = "ficha.numeroMicrochip", target = "numeroMicrochip")
    @Mapping(source = "situacionCalculada", target = "situacion")
    public abstract ListadoAnimalesAdminDto toListadoDto(Animal animal,
                                                         FichaAnimal ficha,
                                                         ImagenAnimal imagen,
                                                         String situacionCalculada);

    @AfterMapping
    protected void aplicarReglasPrevias(Animal animal,
                                        FichaAnimal ficha,
                                        ImagenAnimal imagen,
                                        String situacionCalculada,
                                        @MappingTarget ListadoAnimalesAdminDto dto) {
        if (ficha != null) {
            String estadoStr = "Activo";
            if (ficha.getFechaFallecimiento() != null) {
                estadoStr = "Fallecido";
            }
            dto.setEstado(estadoStr);
            dto.setUrgente(ficha.isUrgente());
        }
        if (animal != null) {
            LocalDate fechaNacimiento = animal.getFechaNacimiento();
            if (fechaNacimiento != null) {
                LocalDate fechaReferencia = LocalDate.now();
                if (ficha != null && ficha.getFechaFallecimiento() != null) {
                    fechaReferencia = ficha.getFechaFallecimiento();
                }
                if (!fechaReferencia.isBefore(fechaNacimiento)) {
                    long edad = ChronoUnit.YEARS.between(fechaNacimiento, fechaReferencia);
                    dto.setEdad((int) edad);
                }
            }
            if (animal.getRaza() != null && animal.getRaza().getEspecie() != null) {
                dto.setEspecie(animal.getRaza().getEspecie().getNombre());
            } else {
                dto.setEspecie("-");
            }
        }
        if (imagen != null) {
            dto.setArchivoUrl(imagen.getUrlArchivo());
            dto.setTextoAlt(imagen.getTextoAlternativo());
        }
    }

    public DetalleAnimalAdminDto toDetalleDto(FichaAnimal ficha,
                                              String situacionActual,
                                              List<ImagenAnimal> imagenes,
                                              List<EstanciaAnimal> estancias,
                                              List<CustodiaAnimal> custodias,
                                              List<DocumentoAdopcion> documentosAdopcion,
                                              List<DocumentoAcogida> documentosAcogida) {
        DetalleAnimalAdminDto dto = null;
        if (ficha != null) {
            dto = new DetalleAnimalAdminDto();
            if (ficha.getAnimal() != null) {
                Animal animal = ficha.getAnimal();
                dto.setId(animal.getId());
                dto.setNombre(animal.getNombre());
                dto.setSexo(animal.getSexo());
                dto.setTamano(animal.getTamano());
                dto.setEsterilizado(animal.getEsterilizado());
                dto.setPpp(animal.getPpp());
                dto.setFechaNacimiento(animal.getFechaNacimiento());
                dto.setFechaNacimientoEstimada(animal.getEsFechaNacimientoEstimada());
                dto.setEdadFormateada(calcularEdadFormateada(animal.getFechaNacimiento()));
                if (animal.getRaza() != null) {
                    dto.setRaza(animal.getRaza().getNombre());
                    if (animal.getRaza().getEspecie() != null) {
                        dto.setEspecie(animal.getRaza().getEspecie().getNombre());
                    }
                }
            }
            dto.setNumeroMicrochip(ficha.getNumeroMicrochip());
            dto.setFechaAlta(ficha.getFechaAlta());
            if (ficha.getFechaFallecimiento() != null) {
                dto.setFallecido(true);
                dto.setFechaFallecimiento(ficha.getFechaFallecimiento());
                dto.setFechaFallecimientoEstimada(ficha.getEsFechaFallecimientoEstimada());
            }
            dto.setDesparasitadoInterno(ficha.getDesparasitadoInterno());
            dto.setDesparasitadoExterno(ficha.getDesparasitadoExterno());
            dto.setVacunasAlDia(ficha.getVacunasAlDia());
            dto.setCompatibilidadPerros(ficha.getCompatibilidadPerros());
            dto.setCompatibilidadGatos(ficha.getCompatibilidadGatos());
            dto.setCompatibilidadNinos(ficha.getCompatibilidadNinos());
            dto.setUrgente(ficha.isUrgente());
            dto.setDetalleUrgencia(ficha.getDetalleUrgencia());
            if (ficha.getMotivoUrgencia() != null) {
                dto.setMotivoUrgencia(ficha.getMotivoUrgencia().getEtiqueta());
            }
            dto.setHistoria(ficha.getHistoria());
            dto.setSituacionActual(situacionActual);
            dto.setImagenes(imagenes);
            dto.setHistorialEstancias(toHistorialEstanciaDtoList(estancias));
            dto.setHistorialCustodias(toHistorialCustodiaDtoList(custodias));
            dto.setLocalizacionActual(obtenerLocalizacionActual(estancias));
            dto.setResponsableLegal(obtenerResponsableLegal(custodias));
            dto.setDocumentosAdopcion(toDocumentoAdopcionDtoList(documentosAdopcion));
            dto.setDocumentosAcogida(toDocumentoAcogidaDtoList(documentosAcogida));
        }
        return dto;
    }

    public DetalleAnimalUserDto toDetalleUserDto(FichaAnimal ficha, List<ImagenAnimal> imagenes) {
        DetalleAnimalUserDto dto = new DetalleAnimalUserDto();
        List<ImagenAnimal> listaImagenes = new ArrayList<>();
        if (imagenes != null) {
            for (ImagenAnimal imagen : imagenes) {
                if (imagen != null) {
                    listaImagenes.add(imagen);
                }
            }
        }
        dto.setImagenes(listaImagenes);
        if (ficha != null) {
            if (ficha.getAnimal() != null) {
                Animal animal = ficha.getAnimal();
                dto.setId(animal.getId());
                dto.setNombre(animal.getNombre());
                dto.setSexo(animal.getSexo());
                dto.setTamano(animal.getTamano());
                dto.setEsterilizado(animal.getEsterilizado());
                dto.setPpp(animal.getPpp());
                dto.setEdadFormateada(calcularEdadFormateada(animal.getFechaNacimiento()));
                if (animal.getRaza() != null) {
                    dto.setRaza(animal.getRaza().getNombre());
                    if (animal.getRaza().getEspecie() != null) {
                        dto.setEspecie(animal.getRaza().getEspecie().getNombre());
                    }
                }
            }
            dto.setDesparasitadoInterno(ficha.getDesparasitadoInterno());
            dto.setDesparasitadoExterno(ficha.getDesparasitadoExterno());
            dto.setVacunasAlDia(ficha.getVacunasAlDia());
            dto.setCompatibilidadPerros(ficha.getCompatibilidadPerros());
            dto.setCompatibilidadGatos(ficha.getCompatibilidadGatos());
            dto.setCompatibilidadNinos(ficha.getCompatibilidadNinos());
            dto.setUrgente(ficha.isUrgente());
            dto.setDetalleUrgencia(ficha.getDetalleUrgencia());
            if (ficha.getMotivoUrgencia() != null) {
                dto.setMotivoUrgencia(ficha.getMotivoUrgencia().getEtiqueta());
            }
            dto.setHistoria(ficha.getHistoria());
        }
        return dto;
    }

    protected List<DocumentoAdopcionDto> toDocumentoAdopcionDtoList(List<DocumentoAdopcion> documentos) {
        List<DocumentoAdopcionDto> resultado = new ArrayList<>();
        if (documentos != null) {
            for (DocumentoAdopcion documento : documentos) {
                if (documento != null) {
                    DocumentoAdopcionDto dto = new DocumentoAdopcionDto();
                    dto.setId(documento.getId());
                    if (documento.getFechaFirma() != null) {
                        dto.setFechaFirma(documento.getFechaFirma());
                    }
                    dto.setFechaLimiteEsterilizacion(documento.getFechaLimiteEsterilizacion());
                    dto.setFechaEsterilizacionAcreditada(documento.getFechaEsterilizacionAcreditada());
                    dto.setFechaAnulacion(documento.getFechaAnulacion());
                    dto.setFechaResolucion(documento.getFechaResolucion());
                    dto.setFechaExtincion(documento.getFechaExtincion());
                    dto.setObservaciones(documento.getObservaciones());
                    dto.setMotivoFinalizacion(resolverMotivoFinalizacion(documento));
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    private String resolverMotivoFinalizacion(DocumentoAdopcion documento) {
        String motivo = null;
        if (documento != null) {
            if (documento.getFechaAnulacion() != null && documento.getMotivoAnulacion() != null) {
                motivo = documento.getMotivoAnulacion().getEtiqueta();
            } else if (documento.getFechaResolucion() != null && documento.getMotivoResolucion() != null) {
                motivo = documento.getMotivoResolucion().getEtiqueta();
            } else if (documento.getFechaExtincion() != null && documento.getMotivoExtincion() != null) {
                motivo = documento.getMotivoExtincion().getEtiqueta();
            } else if (documento.getMotivoAnulacion() != null) {
                motivo = documento.getMotivoAnulacion().getEtiqueta();
            } else if (documento.getMotivoResolucion() != null) {
                motivo = documento.getMotivoResolucion().getEtiqueta();
            } else if (documento.getMotivoExtincion() != null) {
                motivo = documento.getMotivoExtincion().getEtiqueta();
            }
        }
        return motivo;
    }

    protected List<DocumentoAcogidaDto> toDocumentoAcogidaDtoList(List<DocumentoAcogida> documentos) {
        List<DocumentoAcogidaDto> resultado = new ArrayList<>();
        if (documentos != null) {
            for (DocumentoAcogida documento : documentos) {
                if (documento != null) {
                    DocumentoAcogidaDto dto = new DocumentoAcogidaDto();
                    dto.setId(documento.getId());
                    if (documento.getTipoDocumentoAcogida() != null) {
                        dto.setTipoDocumentoAcogida(documento.getTipoDocumentoAcogida().name());
                    }
                    if (documento.getFechaFirma() != null) {
                        dto.setFechaFirma(documento.getFechaFirma());
                    }
                    dto.setFechaFinPrevista(documento.getFechaFinPrevista());
                    dto.setFechaAnulacion(documento.getFechaAnulacion());
                    dto.setFechaResolucion(documento.getFechaResolucion());
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    protected List<HistorialEstanciaDto> toHistorialEstanciaDtoList(List<EstanciaAnimal> estancias) {
        List<HistorialEstanciaDto> resultado = new ArrayList<>();
        if (estancias != null) {
            for (EstanciaAnimal estancia : estancias) {
                if (estancia != null) {
                    HistorialEstanciaDto dto = new HistorialEstanciaDto();
                    dto.setTipoEstancia(estancia.getTipoEstancia());
                    if (estancia.getPersona() != null) {
                        dto.setPersonaId(estancia.getPersona().getId());
                    }
                    String nombreResponsable = obtenerNombreResponsable(estancia.getPersona());
                    if (nombreResponsable.isBlank() && estancia.getTipoEstancia() == TipoEstanciaEnum.OTRO) {
                        nombreResponsable = estancia.getTipoEstancia().getEtiqueta();
                    }
                    dto.setNombreResponsable(nombreResponsable);
                    dto.setFechaInicio(estancia.getFechaInicio());
                    dto.setFechaFin(estancia.getFechaFin());
                    dto.setMotivoFin(estancia.getMotivoFin());
                    dto.setObservaciones(estancia.getObservaciones());
                    if (estancia.getFechaFin() == null) {
                        dto.setActual(true);
                    } else {
                        dto.setActual(false);
                    }
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    protected List<HistorialCustodiaDto> toHistorialCustodiaDtoList(List<CustodiaAnimal> custodias) {
        List<HistorialCustodiaDto> resultado = new ArrayList<>();
        if (custodias != null) {
            for (CustodiaAnimal custodia : custodias) {
                if (custodia != null) {
                    HistorialCustodiaDto dto = new HistorialCustodiaDto();
                    if (custodia.getPersona() != null) {
                        dto.setPersonaId(custodia.getPersona().getId());
                    }
                    dto.setNombreResponsable(obtenerNombreResponsable(custodia.getPersona()));
                    dto.setFechaInicio(custodia.getFechaInicio());
                    dto.setFechaFin(custodia.getFechaFin());
                    dto.setMotivoFin(custodia.getMotivoFin());
                    dto.setObservaciones(custodia.getObservaciones());
                    if (custodia.getFechaFin() == null) {
                        dto.setActual(true);
                    } else {
                        dto.setActual(false);
                    }
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    private String obtenerLocalizacionActual(List<EstanciaAnimal> estancias) {
        String localizacion = "Sin ubicación registrada";
        if (estancias != null) {
            for (EstanciaAnimal estancia : estancias) {
                if (estancia != null && estancia.getFechaFin() == null && estancia.getTipoEstancia() != null) {
                    TipoEstanciaEnum tipo = estancia.getTipoEstancia();
                    if (tipo == TipoEstanciaEnum.PROTECTORA) {
                        localizacion = "Protectora Tinkuy";
                    } else if (tipo == TipoEstanciaEnum.ACOGIDA) {
                        localizacion = "Casa de acogida";
                    } else if (tipo == TipoEstanciaEnum.ADOPCION) {
                        localizacion = "Casa";
                    } else if (tipo == TipoEstanciaEnum.OTRO) {
                        localizacion = "Otra ubicación";
                    } else {
                        localizacion = "Sin ubicación registrada";
                    }
                }
            }
        }
        return localizacion;
    }

    private String obtenerResponsableLegal(List<CustodiaAnimal> custodias) {
        String responsableLegal = "Protectora";
        if (custodias != null) {
            for (CustodiaAnimal custodia : custodias) {
                if (custodia != null && custodia.getFechaFin() == null && custodia.getPersona() != null) {
                    responsableLegal = obtenerNombreResponsable(custodia.getPersona());
                }
            }
        }
        return responsableLegal;
    }

    private String obtenerNombreResponsable(Persona persona) {
        String nombreCompleto = "";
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
            String resultado = nombre;
            if (!apellido1.isBlank()) {
                if (!resultado.isBlank()) {
                    resultado = resultado + " " + apellido1;
                } else {
                    resultado = apellido1;
                }
            }
            if (!apellido2.isBlank()) {
                if (!resultado.isBlank()) {
                    resultado = resultado + " " + apellido2;
                } else {
                    resultado = apellido2;
                }
            }
            if (!resultado.isBlank()) {
                nombreCompleto = resultado;
            }
        }
        return nombreCompleto;
    }

    private String calcularEdadFormateada(LocalDate fechaNacimiento) {
        String edadFormateada = "-";
        if (fechaNacimiento != null) {
            long years = ChronoUnit.YEARS.between(fechaNacimiento, LocalDate.now());
            if (years < 1) {
                edadFormateada = "Cachorro";
            } else if (years == 1) {
                edadFormateada = "1 año";
            } else {
                edadFormateada = years + " años";
            }
        }
        return edadFormateada;
    }

    public AnimalCompletoDto toAnimalCompletoDto(FichaAnimal ficha, List<ImagenAnimal> imagenes) {
        AnimalCompletoDto dto = null;
        if (ficha != null && ficha.getAnimal() != null) {
            Animal animal = ficha.getAnimal();
            Raza raza = animal.getRaza();
            dto = new AnimalCompletoDto();
            dto.setNombre(animal.getNombre());
            dto.setEspecieId(raza.getEspecie().getId());
            dto.setRazaId(raza.getId());
            dto.setSexo(animal.getSexo());
            dto.setTamano(animal.getTamano());
            dto.setFechaNacimiento(animal.getFechaNacimiento());
            if (animal.getFechaNacimiento() != null) {
                if (Boolean.TRUE.equals(animal.getEsFechaNacimientoEstimada())) {
                    dto.setFechaNacimientoEstimada(true);
                } else {
                    dto.setFechaNacimientoEstimada(false);
                }
            }
            if (ficha.getFechaFallecimiento() != null) {
                dto.setFallecido(true);
            } else {
                dto.setFallecido(false);
            }
            dto.setFechaFallecimiento(ficha.getFechaFallecimiento());
            if (ficha.getFechaFallecimiento() != null) {
                if (Boolean.TRUE.equals(ficha.getEsFechaFallecimientoEstimada())) {
                    dto.setFechaFallecimientoEstimada(true);
                } else {
                    dto.setFechaFallecimientoEstimada(false);
                }
            }
            dto.setNumeroMicrochip(ficha.getNumeroMicrochip());
            dto.setPpp(animal.getPpp());
            dto.setEsterilizado(animal.getEsterilizado());
            dto.setDesparasitadoInterno(ficha.getDesparasitadoInterno());
            dto.setDesparasitadoExterno(ficha.getDesparasitadoExterno());
            dto.setVacunasAlDia(ficha.getVacunasAlDia());
            dto.setCompatibilidadPerros(ficha.getCompatibilidadPerros());
            dto.setCompatibilidadGatos(ficha.getCompatibilidadGatos());
            dto.setCompatibilidadNinos(ficha.getCompatibilidadNinos());
            dto.setHistoria(ficha.getHistoria());
            dto.setUrgente(ficha.isUrgente());
            dto.setMotivoUrgencia(ficha.getMotivoUrgencia());
            dto.setDetalleUrgencia(ficha.getDetalleUrgencia());
            dto.setDisponibleAdopcion(ficha.isDisponibleAdopcion());
            dto.setDisponibleAcogida(ficha.isDisponibleAcogida());
            List<ImagenAnimalDto> imagenesDto = new ArrayList<>();
            if (imagenes != null) {
                for (ImagenAnimal imagen : imagenes) {
                    if (imagen != null) {
                        boolean principal = false;
                        if (imagen.getOrden() == 0) {
                            principal = true;
                        }
                        ImagenAnimalDto imagenDto = new ImagenAnimalDto(
                                imagen.getId(),
                                imagen.getUrlArchivo(),
                                imagen.getTextoAlternativo(),
                                imagen.getOrden(),
                                principal
                        );
                        imagenesDto.add(imagenDto);
                    }
                }
            }
            dto.setImagenesExistentes(imagenesDto);
        }
        return dto;
    }

    public List<ListadoAnimalesUserDto> toListadoUserDtoList(List<FichaAnimal> fichas,
                                                             List<ImagenAnimal> imagenesPrincipales) {
        List<ListadoAnimalesUserDto> listadoDto = new ArrayList<>();
        if (fichas != null && !fichas.isEmpty()) {
            Map<Long, ImagenAnimal> imagenesPorAnimal = new HashMap<>();
            if (imagenesPrincipales != null) {
                for (ImagenAnimal imagen : imagenesPrincipales) {
                    if (imagen != null && imagen.getAnimal() != null && imagen.getAnimal().getId() != null) {
                        imagenesPorAnimal.put(imagen.getAnimal().getId(), imagen);
                    }
                }
            }
            for (FichaAnimal ficha : fichas) {
                if (ficha != null && ficha.getAnimal() != null && ficha.getAnimal().getId() != null) {
                    Animal animal = ficha.getAnimal();
                    ImagenAnimal imagenPrincipal = imagenesPorAnimal.get(animal.getId());
                    ListadoAnimalesUserDto dto = toListadoUserDto(animal, ficha, imagenPrincipal);
                    if (dto != null) {
                        listadoDto.add(dto);
                    }
                }
            }
        }
        return listadoDto;
    }

    @Mapping(source = "animal.id", target = "id")
    @Mapping(source = "animal.nombre", target = "nombre")
    @Mapping(source = "animal.sexo", target = "sexo")
    @Mapping(source = "animal.tamano", target = "tamano")
    @Mapping(source = "animal.raza.nombre", target = "raza")
    @Mapping(source = "animal.raza.especie.nombre", target = "especie")
    public abstract ListadoAnimalesUserDto toListadoUserDto(Animal animal,
                                                            FichaAnimal ficha,
                                                            ImagenAnimal imagen);

    @AfterMapping
    protected void aplicarReglasListadoUser(Animal animal,
                                            FichaAnimal ficha,
                                            ImagenAnimal imagen,
                                            @MappingTarget ListadoAnimalesUserDto dto) {
        if (animal != null) {
            dto.setEdadFormateada(calcularEdadFormateada(animal.getFechaNacimiento()));
        } else {
            dto.setEdadFormateada("-");
        }
        if (ficha != null) {
            dto.setUrgente(ficha.isUrgente());
            dto.setHistoria(ficha.getHistoria());
        }
        if (imagen != null) {
            dto.setArchivoUrl(imagen.getUrlArchivo());
            dto.setTextoAlt(imagen.getTextoAlternativo());
        }
    }
}