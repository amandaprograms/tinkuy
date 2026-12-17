package com.protectora.tinkuy.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Service
public class LimpiezaImagenesHuerfanasServiceImpl implements LimpiezaImagenesHuerfanasService {

    private static final long HORAS_ANTIGUEDAD_MINIMA = 24L;

    private final ArchivosService archivosService;
    private final ImagenAnimalService imagenAnimalService;

    @Override
    @Scheduled(cron = "0 0 3 * * *", zone = "Europe/Madrid")
    public void limpiarImagenesHuerfanas() {

        Instant fechaLimite = Instant.now().minus(HORAS_ANTIGUEDAD_MINIMA, ChronoUnit.HOURS);

        List<String> imagenesRegistradas = imagenAnimalService.obtenerNombresArchivos();

        Set<String> nombresRegistrados = new HashSet<>();

        for (String nombre : imagenesRegistradas) {

            nombresRegistrados.add(nombre);
        }

        List<String> imagenesAntiguas = archivosService.obtenerImagenesAntiguas(fechaLimite);

        int eliminadas = 0;

        for (String nombreArchivo : imagenesAntiguas) {

            boolean registrada = false;

            if (nombresRegistrados.contains(nombreArchivo)) {
                registrada = true;
            }

            if (!registrada) {

                try {

                    archivosService.eliminarImagen(nombreArchivo);
                    eliminadas = eliminadas + 1;

                } catch (RuntimeException e) {

                    log.error("No se pudo eliminar la imagen huérfana {}", nombreArchivo, e);
                }
            }
        }

        log.info("Limpieza de imágenes finalizada. Imágenes huérfanas eliminadas: {}", eliminadas);
    }

}