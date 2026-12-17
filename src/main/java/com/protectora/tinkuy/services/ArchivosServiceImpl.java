package com.protectora.tinkuy.services;

import com.protectora.tinkuy.exceptions.AlmacenamientoArchivoException;
import com.protectora.tinkuy.exceptions.RecursoNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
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
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ArchivosServiceImpl implements ArchivosService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");
    private static final Pattern PATRON_IMAGEN_ANIMAL = Pattern.compile("^\\d{8}-\\d{9}(?:-\\d+)?\\.(jpg|jpeg|png|webp)$");
    private static final Map<String, String> TIPOS_IMAGEN_PERMITIDOS = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp"
    );

    private final Path rootImagenesLocation = Paths.get("uploadFiles", "animals").toAbsolutePath().normalize();
    private final Path rootDocumentosVinculantesLocation = Paths.get("uploadFiles", "documentos-vinculantes").toAbsolutePath().normalize();
    private final Path rootCuestionariosLocation = Paths.get("uploadFiles", "cuestionarios").toAbsolutePath().normalize();

    public ArchivosServiceImpl() {
        try {
            Files.createDirectories(rootImagenesLocation);
            Files.createDirectories(rootDocumentosVinculantesLocation);
            Files.createDirectories(rootCuestionariosLocation);
        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudieron inicializar las carpetas de almacenamiento", e);
        }
    }

    @Override
    public String almacenarImagen(MultipartFile file) {
        comprobarArchivoExiste(file);
        String nombreArchivo = comprobarNombreArchivoCorrecto(file);

        String extensionRaw = StringUtils.getFilenameExtension(nombreArchivo);
        if (extensionRaw == null || extensionRaw.isBlank()) {
            throw new ValidacionException("Formato no permitido. Utiliza JPG, JPEG, PNG o WebP");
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
                throw new ValidacionException("Formato no permitido. Utiliza JPG, JPEG, PNG o WebP");
        }

        comprobarTipoContenidoImagen(file, extensionSegura);
        comprobarContenidoImagen(file, extensionSegura);

        String nombreGuardado = "";

        try (InputStream inputStream = file.getInputStream()) {
            Path baseReal = rootImagenesLocation.toRealPath();
            String nombreBase = LocalDateTime.now().format(FORMATO_FECHA);

            Path destino;
            int contador = 0;

            do {
                String sufijo = "";

                if (contador != 0) {
                    sufijo = "-" + contador;
                }

                nombreGuardado = nombreBase + sufijo + "." + extensionSegura;

                Path nombreSeguro = Paths.get(nombreGuardado).getFileName();
                if (nombreSeguro == null) {
                    throw new ValidacionException("Nombre de imagen no válido");
                }

                destino = baseReal.resolve(nombreSeguro).normalize();

                if (!baseReal.equals(destino.getParent()) || !destino.startsWith(baseReal)) {
                    throw new ValidacionException("Ruta de imagen no válida");
                }

                contador = contador + 1;

            } while (Files.exists(destino));

            Files.copy(inputStream, destino);

        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("Error al guardar la imagen", e);
        }

        return nombreGuardado;
    }

    @Override
    public void eliminarImagen(String nombreImagen) {
        if (nombreImagen == null || nombreImagen.isBlank() || nombreImagen.contains("..") || nombreImagen.contains("/") || nombreImagen.contains("\\")) {
            throw new ValidacionException("Nombre de imagen no válido");
        }

        try {
            Path baseReal = rootImagenesLocation.toRealPath();
            Path archivo = baseReal.resolve(nombreImagen).normalize();

            if (!archivo.startsWith(baseReal) || !baseReal.equals(archivo.getParent())) {
                throw new ValidacionException("Ruta de imagen no válida");
            }

            if (Files.exists(archivo)) {
                Path archivoReal = archivo.toRealPath();

                if (!archivoReal.startsWith(baseReal) || !Files.isRegularFile(archivoReal)) {
                    throw new ValidacionException("El archivo no es una imagen válida");
                }

                Files.deleteIfExists(archivoReal);
            }

        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudo eliminar la imagen", e);
        }
    }

    @Override
    public void comprobarArchivoExiste(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidacionException("El archivo está vacío");
        }
    }

    @Override
    public String comprobarNombreArchivoCorrecto(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new ValidacionException("Nombre de archivo no válido");
        }

        String nombreArchivo = StringUtils.cleanPath(originalFilename);

        if (nombreArchivo.isBlank() || nombreArchivo.contains("..")) {
            throw new ValidacionException("Nombre de archivo no válido");
        }

        return nombreArchivo;
    }

    private void comprobarTipoContenidoImagen(MultipartFile file, String extension) {
        String tipoEsperado = TIPOS_IMAGEN_PERMITIDOS.get(extension);
        String tipoRecibido = file.getContentType();

        if (tipoRecibido == null || !tipoEsperado.equalsIgnoreCase(tipoRecibido)) {
            throw new ValidacionException("El tipo de imagen no coincide con su extensión");
        }
    }

    private void comprobarContenidoImagen(MultipartFile file, String extension) {
        try (InputStream inputStream = file.getInputStream()) {
            if (extension.equals("webp")) {
                byte[] cabecera = inputStream.readNBytes(12);

                boolean esWebp = false;
                if (cabecera.length == 12
                        && cabecera[0] == 'R'
                        && cabecera[1] == 'I'
                        && cabecera[2] == 'F'
                        && cabecera[3] == 'F'
                        && cabecera[8] == 'W'
                        && cabecera[9] == 'E'
                        && cabecera[10] == 'B'
                        && cabecera[11] == 'P') {
                    esWebp = true;
                }

                if (!esWebp) {
                    throw new ValidacionException("El contenido del archivo no es una imagen WebP válida");
                }

            } else {
                BufferedImage imagen = ImageIO.read(inputStream);

                if (imagen == null) {
                    throw new ValidacionException("El contenido del archivo no es una imagen válida");
                }
            }

        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudo comprobar el contenido de la imagen", e);
        }
    }

    @Override
    public Resource cargarImagen(String nombreImagen) {
        Resource resource = cargarRecurso(rootImagenesLocation, nombreImagen, "imagen");
        return resource;
    }

    @Override
    public Resource cargarDocumento(String nombreDocumento) {
        Resource resultado = null;
        if (nombreDocumento != null && nombreDocumento.startsWith("contrato-")) {
            resultado = cargarRecurso(rootDocumentosVinculantesLocation, nombreDocumento, "documentoVinculante");
        } else if (nombreDocumento != null && nombreDocumento.startsWith("cuestionario-")) {
            resultado = cargarRecurso(rootCuestionariosLocation, nombreDocumento, "cuestionario");
        } else {
            resultado = cargarRecurso(rootCuestionariosLocation, nombreDocumento, "documento");
        }
        return resultado;
    }

    public Resource cargarDocumentoVinculante(String nombreDocumentoVinculante) {
        Resource resultado = cargarRecurso(rootDocumentosVinculantesLocation, nombreDocumentoVinculante, "DocumentoVinculante");
        return resultado;
    }

    public Resource cargarCuestionario(String nombreCuestionario) {
        Resource resultado = cargarRecurso(rootCuestionariosLocation, nombreCuestionario, "cuestionario");
        return resultado;
    }

    private Resource cargarRecurso(Path carpeta, String nombreArchivo, String tipo) {
        if (nombreArchivo == null || nombreArchivo.isBlank() || nombreArchivo.contains("..") || nombreArchivo.contains("/") || nombreArchivo.contains("\\")) {
            throw new RecursoNoEncontradoException("El archivo solicitado no existe");
        }

        Path baseReal;

        try {
            baseReal = carpeta.toRealPath();
        } catch (IOException e) {
            throw new RecursoNoEncontradoException("El " + tipo + " solicitado no existe o no se puede leer.", e);
        }

        Path archivo = baseReal.resolve(nombreArchivo).normalize();

        if (!archivo.startsWith(baseReal) || !Files.isRegularFile(archivo)) {
            throw new RecursoNoEncontradoException("El archivo solicitado no existe.");
        }

        Resource recursoEncontrado = null;

        try {
            Path archivoReal = archivo.toRealPath();

            if (!archivoReal.startsWith(baseReal)) {
                throw new RecursoNoEncontradoException("El archivo solicitado no existe.");
            }

            Resource recurso = new UrlResource(archivoReal.toUri());

            if (recurso.exists() && recurso.isReadable()) {
                recursoEncontrado = recurso;
            }
        } catch (MalformedURLException e) {
            throw new RecursoNoEncontradoException("No se pudo localizar el archivo solicitado.", e);
        } catch (IOException e) {
            throw new RecursoNoEncontradoException("El " + tipo + " solicitado no existe o no se puede leer.", e);
        }

        if (recursoEncontrado == null) {
            throw new RecursoNoEncontradoException("El " + tipo + " solicitado no existe o no se puede leer.");
        }

        return recursoEncontrado;
    }

    @Override
    public List<String> obtenerImagenesAntiguas(Instant fechaLimite) {
        List<String> imagenesAntiguas = new ArrayList<>();

        try {
            Path baseReal = rootImagenesLocation.toRealPath();

            if (Files.isDirectory(baseReal)) {
                try (var stream = Files.newDirectoryStream(baseReal)) {
                    for (Path archivo : stream) {
                        String nombreArchivo = archivo.getFileName().toString();

                        if (PATRON_IMAGEN_ANIMAL.matcher(nombreArchivo).matches() && Files.isRegularFile(archivo, LinkOption.NOFOLLOW_LINKS)) {
                            FileTime fechaModificacion = Files.getLastModifiedTime(archivo, LinkOption.NOFOLLOW_LINKS);

                            if (fechaModificacion.toInstant().isBefore(fechaLimite)) {
                                imagenesAntiguas.add(nombreArchivo);
                            }
                        }
                    }
                }
            }

        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudieron consultar las imágenes almacenadas", e);
        }

        return imagenesAntiguas;
    }

    @Override
    public Path guardarPdfDocumentoVinculante(MultipartFile archivo) {
        Path rutaGuardada = guardarPdfEnCarpeta(archivo, rootDocumentosVinculantesLocation, "contrato-", "archivoDocumentoVinculante", "El contrato debe ser un archivo PDF");
        return rutaGuardada;
    }

    public Path guardarPdfCuestionario(MultipartFile archivo) {
        Path rutaGuardada = guardarPdfEnCarpeta(archivo, rootCuestionariosLocation, "cuestionario-", "archivoCuestionario", "El cuestionario debe ser un archivo PDF");
        return rutaGuardada;
    }

    private Path guardarPdfEnCarpeta(MultipartFile archivo, Path carpetaDestino, String prefijo, String campoError, String mensajeFormato) {
        comprobarArchivoExiste(archivo);
        String nombreOriginal = comprobarNombreArchivoCorrecto(archivo);

        String extensionRaw = StringUtils.getFilenameExtension(nombreOriginal);
        if (extensionRaw == null || !"pdf".equalsIgnoreCase(extensionRaw.trim())) {
            throw new ValidacionException(campoError, mensajeFormato);
        }

        validarCabeceraPdf(archivo, campoError);

        Path rutaGuardada = null;

        try {
            Path baseReal = carpetaDestino.toRealPath();
            String nombreBase = LocalDateTime.now().format(FORMATO_FECHA);

            Path destino;
            String nombreGuardado;
            int contador = 0;

            do {
                String sufijo = "";
                if (contador > 0) {
                    sufijo = "-" + contador;
                }
                nombreGuardado = prefijo + nombreBase + sufijo + ".pdf";

                Path nombreSeguro = Paths.get(nombreGuardado).getFileName();
                if (nombreSeguro == null) {
                    throw new ValidacionException(campoError, "Nombre de archivo no válido");
                }

                destino = baseReal.resolve(nombreSeguro).normalize();
                if (!baseReal.equals(destino.getParent()) || !destino.startsWith(baseReal)) {
                    throw new ValidacionException(campoError, "Ruta de archivo no válida");
                }

                contador = contador + 1;
            } while (Files.exists(destino));

            try (InputStream inputStream = archivo.getInputStream()) {
                Files.copy(inputStream, destino);
            }

            rutaGuardada = destino.toRealPath();
        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudo guardar el archivo en PDF", e);
        }

        return rutaGuardada;
    }

    @Override
    public String obtenerUrlRelativa(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta del archivo es obligatoria");
        }
        Path nombreArchivo = rutaArchivo.getFileName();
        if (nombreArchivo == null) {
            throw new IllegalArgumentException("No se pudo obtener el nombre del archivo");
        }
        String urlRelativa = nombreArchivo.toString();
        return urlRelativa;
    }

    @Override
    public String calcularSha256(Path rutaArchivo) {
        if (rutaArchivo == null || !Files.isRegularFile(rutaArchivo)) {
            throw new AlmacenamientoArchivoException("No existe el archivo para calcular el hash SHA-256");
        }

        String resultado = "";

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream inputStream = Files.newInputStream(rutaArchivo)) {
                byte[] buffer = new byte[8192];
                int leidos = inputStream.read(buffer);
                while (leidos != -1) {
                    if (leidos > 0) {
                        digest.update(buffer, 0, leidos);
                    }
                    leidos = inputStream.read(buffer);
                }
            }
            byte[] hashBytes = digest.digest();
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                String byteHex = String.format(Locale.ROOT, "%02x", b);
                hex.append(byteHex);
            }
            resultado = hex.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new AlmacenamientoArchivoException("No se pudo calcular el hash SHA-256 del contrato", e);
        }

        return resultado;
    }

    @Override
    public void eliminarSilenciosamente(Path rutaArchivo) {
        if (rutaArchivo != null) {
            try {
                Path normalizada = rutaArchivo.toAbsolutePath().normalize();
                Path documentosVinculantesReal = rootDocumentosVinculantesLocation.toRealPath();
                Path cuestionariosReal = rootCuestionariosLocation.toRealPath();
                Path basePermitida = null;

                if (normalizada.startsWith(documentosVinculantesReal)) {
                    basePermitida = documentosVinculantesReal;
                } else if (normalizada.startsWith(cuestionariosReal)) {
                    basePermitida = cuestionariosReal;
                }

                if (basePermitida != null && Files.exists(normalizada)) {
                    Path real = normalizada.toRealPath();
                    if (real.startsWith(basePermitida) && Files.isRegularFile(real)) {
                        Files.deleteIfExists(real);
                    }
                }
            } catch (IOException | RuntimeException ignored) {
            }
        }
    }

    private void validarCabeceraPdf(MultipartFile archivo, String campoError) {
        try (InputStream inputStream = archivo.getInputStream()) {
            byte[] cabecera = inputStream.readNBytes(5);
            boolean firmaValida = false;
            if (cabecera.length == 5
                    && cabecera[0] == '%'
                    && cabecera[1] == 'P'
                    && cabecera[2] == 'D'
                    && cabecera[3] == 'F'
                    && cabecera[4] == '-') {
                firmaValida = true;
            }
            if (!firmaValida) {
                throw new ValidacionException(campoError, "El contenido del archivo no es un PDF válido");
            }
        } catch (IOException e) {
            throw new AlmacenamientoArchivoException("No se pudo comprobar el contenido del PDF", e);
        }
    }
}