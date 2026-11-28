package com.protectora.tinkuy.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@ControllerAdvice
public class GlobalControllerAdvice {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String manejarRecursoNoEncontrado(RecursoNoEncontradoException ex, Model model) {

        log.warn("Recurso no encontrado: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler({ValidacionException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String manejarErrorValidacion(RuntimeException ex, Model model) {

        log.warn("Error de validación de negocio: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/500";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String manejarArchivoDemasiadoGrande(MaxUploadSizeExceededException ex, Model model) {

        log.warn("Archivo excede el tamaño máximo permitido", ex);
        model.addAttribute("error", "El archivo supera el tamaño máximo permitido de 10 MB. Selecciona un archivo más pequeño.");
        return "error/500";
    }

    @ExceptionHandler(AlmacenamientoArchivoException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String manejarErrorAlmacenamiento(AlmacenamientoArchivoException ex, Model model) {

        log.error("Error de almacenamiento de archivos: {}", ex.getMessage(), ex);
        model.addAttribute("error", "Ha ocurrido un problema al gestionar los archivos.");
        return "error/500";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String manejarErrorGeneral(Exception ex, Model model) {
        log.error("Error interno no controlado", ex);
        model.addAttribute("error", "Ha ocurrido un error interno en el servidor.");
        return "error/500";
    }
}