package com.protectora.tinkuy.services;

import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

@Service
public class ArchivosServiceImpl implements ArchivosService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");

    private static final Map<String, String> TIPOS_IMAGEN_PERMITIDOS = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp"
    );

    private final Path rootImagenesLocation =
            Paths.get("uploadFiles", "animals").toAbsolutePath().normalize();

    private final Path rootDocumentsLocation =
            rootImagenesLocation.resolve("documents").normalize();

    public ArchivosServiceImpl() {
        try {
            Files.createDirectories(rootImagenesLocation);
            Files.createDirectories(rootDocumentsLocation);
        } catch (IOException e) {
            throw new RuntimeException(
                    "No se pudieron inicializar las carpetas de almacenamiento", e);
        }
    }

    // ALMACENAMIENTO DE IMÁGENES

    @Override
    public String almacenarImagen(MultipartFile file, Long id) {

        comprobarArchivoExiste(file);
        String nombreArchivo = comprobarNombreArchivoCorrecto(file);

        String extensionRaw = StringUtils.getFilenameExtension(nombreArchivo);
        if (extensionRaw == null || extensionRaw.isBlank()) {
            throw new RuntimeException(
                    "Formato no permitido. Utiliza JPG, JPEG, PNG o WebP");
        }

        String extension = extensionRaw.toLowerCase(Locale.ROOT);

        String extensionSegura;
        switch (extension) {
            case "jpg":
                extensionSegura = "jpg";
                break;
            case "jpeg":
                extensionSegura = "jpeg";
                break;
            case "png":
                extensionSegura = "png";
                break;
            case "webp":
                extensionSegura = "webp";
                break;
            default:
                throw new RuntimeException(
                        "Formato no permitido. Utiliza JPG, JPEG, PNG o WebP");
        }

        comprobarTipoContenidoImagen(file, extensionSegura);
        comprobarContenidoImagen(file, extensionSegura);

        try (InputStream inputStream = file.getInputStream()) {

            Path baseReal = rootImagenesLocation.toRealPath();
            String nombreBase = "animal-" + id + "-"
                    + LocalDateTime.now().format(FORMATO_FECHA);

            Path destino;
            String nombreGuardado;
            int contador = 0;

            do {
                String sufijo = contador == 0 ? "" : "-" + contador;
                nombreGuardado = nombreBase + sufijo + "." + extensionSegura;

                Path nombreSeguro = Paths.get(nombreGuardado).getFileName();
                if (nombreSeguro == null) {
                    throw new RuntimeException("Nombre de imagen no válido");
                }

                destino = baseReal.resolve(nombreSeguro).normalize();
                if (!baseReal.equals(destino.getParent()) || !destino.startsWith(baseReal)) {
                    throw new RuntimeException("Ruta de imagen no válida");
                }

                contador++;
            } while (Files.exists(destino));

            //noinspection JvmTaintAnalysis
            Files.copy(inputStream, destino);

            return nombreGuardado;

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la imagen", e);
        }
    }

    // VALIDACIONES COMUNES

    @Override
    public void comprobarArchivoExiste(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("El archivo está vacío");
        }
    }

    @Override
    public String comprobarNombreArchivoCorrecto(MultipartFile file) {

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new RuntimeException("Nombre de archivo no válido");
        }

        String nombreArchivo = StringUtils.cleanPath(originalFilename);

        if (nombreArchivo.isBlank() || nombreArchivo.contains("..")) {
            throw new RuntimeException("Nombre de archivo no válido");
        }

        return nombreArchivo;
    }

    // VALIDACIONES ESPECÍFICAS DE IMÁGENES

    private void comprobarExtensionImagen(String extension) {

        if (!TIPOS_IMAGEN_PERMITIDOS.containsKey(extension)) {
            throw new RuntimeException(
                    "Formato no permitido. Utiliza JPG, JPEG, PNG o WebP");
        }
    }

    private void comprobarTipoContenidoImagen(
            MultipartFile file, String extension) {

        String tipoEsperado = TIPOS_IMAGEN_PERMITIDOS.get(extension);
        String tipoRecibido = file.getContentType();

        if (tipoRecibido == null
                || !tipoEsperado.equalsIgnoreCase(tipoRecibido)) {
            throw new RuntimeException(
                    "El tipo de imagen no coincide con su extensión");
        }
    }

    private void comprobarContenidoImagen(
            MultipartFile file, String extension) {

        try (InputStream inputStream = file.getInputStream()) {

            if (extension.equals("webp")) {

                byte[] cabecera = inputStream.readNBytes(12);

                boolean esWebp = cabecera.length == 12
                        && cabecera[0] == 'R'
                        && cabecera[1] == 'I'
                        && cabecera[2] == 'F'
                        && cabecera[3] == 'F'
                        && cabecera[8] == 'W'
                        && cabecera[9] == 'E'
                        && cabecera[10] == 'B'
                        && cabecera[11] == 'P';

                if (!esWebp) {
                    throw new RuntimeException(
                            "El contenido del archivo no es una imagen WebP válida");
                }

            } else {

                BufferedImage imagen = ImageIO.read(inputStream);

                if (imagen == null) {
                    throw new RuntimeException(
                            "El contenido del archivo no es una imagen válida");
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "No se pudo comprobar el contenido de la imagen", e);
        }
    }

    // CARGA DE IMÁGENES Y DOCUMENTOS

    @Override
    public Resource cargarImagen(String nombreImagen) {
        return cargarRecurso(rootImagenesLocation, nombreImagen, "imagen");
    }

    @Override
    public Resource cargarDocumento(String nombreDocumento) {
        return cargarRecurso(rootDocumentsLocation, nombreDocumento, "documento");
    }

    private Resource cargarRecurso(
            Path carpeta, String nombreArchivo, String tipo) {

        if (nombreArchivo == null || nombreArchivo.isBlank()
                || nombreArchivo.contains("..")
                || nombreArchivo.contains("/")
                || nombreArchivo.contains("\\")) {

            throw new RecursoNoEncontradoException(
                    "El archivo solicitado no existe");
        }

        Path baseReal;
        try {
            baseReal = carpeta.toRealPath();
        } catch (IOException e) {
            throw new RecursoNoEncontradoException(
                    "El " + tipo + " solicitado no existe o no se puede leer.");
        }

        Path archivo = baseReal.resolve(nombreArchivo).normalize();

        if (!archivo.startsWith(baseReal) || !Files.isRegularFile(archivo)) {
            throw new RecursoNoEncontradoException(
                    "El archivo solicitado no existe.");
        }

        try {
            Path archivoReal = archivo.toRealPath();
            if (!archivoReal.startsWith(baseReal)) {
                throw new RecursoNoEncontradoException(
                        "El archivo solicitado no existe.");
            }

            Resource recurso = new UrlResource(archivoReal.toUri());
            if (recurso.exists() && recurso.isReadable()) {
                return recurso;
            }
        } catch (MalformedURLException e) {
            throw new RecursoNoEncontradoException(
                    "No se pudo localizar el archivo solicitado.");
        } catch (IOException e) {
            throw new RecursoNoEncontradoException(
                    "El " + tipo + " solicitado no existe o no se puede leer.");
        }

        throw new RecursoNoEncontradoException(
                "El " + tipo + " solicitado no existe o no se puede leer.");
    }

}