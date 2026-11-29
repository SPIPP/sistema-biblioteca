package com.library.l_backend.service.impl;

import com.library.l_backend.exception.BadRequestException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.service.IDocumentoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
public class DocumentoServiceImpl implements IDocumentoService {

    private static final long TAMANO_MAXIMO = 20L * 1024 * 1024; // 20 MB
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-z0-9_]+\\.pdf$");
    private static final byte[] FIRMA_PDF = {'%', 'P', 'D', 'F', '-'};

    private final Path carpeta;

    public DocumentoServiceImpl(@Value("${app.uploads.docs-dir}") String directorio) throws IOException {
        this.carpeta = Path.of(directorio).toAbsolutePath().normalize();
        Files.createDirectories(this.carpeta);
    }

    @Override
    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BadRequestException("Debe seleccionar el documento digital");
        }
        try {
            byte[] contenido = archivo.getBytes();

            if (contenido.length > TAMANO_MAXIMO) {
                throw new BadRequestException("El documento no puede superar los 20 MB");
            }
            boolean esPdf = contenido.length >= FIRMA_PDF.length
                    && Arrays.equals(Arrays.copyOf(contenido, FIRMA_PDF.length), FIRMA_PDF);
            if (!esPdf) {
                throw new BadRequestException("El documento debe ser un archivo PDF");
            }

            String nombre = "doc_" + System.currentTimeMillis() + "_"
                    + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
            Files.write(carpeta.resolve(nombre), contenido);
            return nombre;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el documento", e);
        }
    }

    @Override
    public Resource cargar(String nombre) {
        if (nombre == null || !NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new ResourceNotFoundException("El documento no existe");
        }
        Path archivo = carpeta.resolve(nombre).normalize();
        if (!archivo.startsWith(carpeta) || !Files.isRegularFile(archivo)) {
            throw new ResourceNotFoundException("El documento no existe");
        }
        return new FileSystemResource(archivo);
    }

    @Override
    public void borrar(String nombre) {
        try {
            if (nombre != null && NOMBRE_VALIDO.matcher(nombre).matches()) {
                Files.deleteIfExists(carpeta.resolve(nombre).normalize());
            }
        } catch (IOException e) {
            log.warn("No se pudo borrar el documento {}", nombre, e);
        }
    }
}