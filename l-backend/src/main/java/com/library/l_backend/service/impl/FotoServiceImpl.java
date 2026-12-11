package com.library.l_backend.service.impl;

import com.library.l_backend.exception.BadRequestException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Persona;
import com.library.l_backend.repository.PersonaRepo;
import com.library.l_backend.service.IFotoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.UsuarioRepo;

@Slf4j
@Service
public class FotoServiceImpl implements IFotoService {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-z0-9_]+\\.(png|jpg)$");

    private final Path carpeta;
    private final PersonaRepo personaRepo;

    //private final Path carpeta;
    //  private final PersonaRepo personaRepo;
    private final UsuarioRepo usuarioRepo;
    private static final long TAMANO_MAXIMO_FOTO = 2L * 1024 * 1024; // 2 MB

    public FotoServiceImpl(@Value("${app.uploads.dir}") String directorio,
                           PersonaRepo personaRepo,
                           UsuarioRepo usuarioRepo) throws IOException {
        this.carpeta = Path.of(directorio).toAbsolutePath().normalize();
        this.personaRepo = personaRepo;
        this.usuarioRepo = usuarioRepo;
        Files.createDirectories(this.carpeta);
    }

    @Override
    @Transactional
    public String guardarDePersona(Integer codper, MultipartFile archivo) {
        Persona persona = personaRepo.findById(codper)
                .orElseThrow(() -> new ResourceNotFoundException("La persona no existe"));

        String nuevo = almacenar(archivo, "p" + codper);
        String anterior = persona.getFoto();
        persona.setFoto(nuevo);

        if (anterior != null) {
            borrarSilencioso(anterior);
        }
        return nuevo;
    }
    @Override
    @Transactional
    public String guardarDeUsuario(String login, MultipartFile archivo) {
        Usuario usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe"));
        return guardarDePersona(usuario.getPersona().getCodper(), archivo);
    }

    @Override
    @Transactional(readOnly = true)
    public String obtenerFotoDeUsuario(String login) {
        return usuarioRepo.findByLogin(login)
                .map(usuario -> usuario.getPersona().getFoto())
                .orElse(null);
    }
    @Override
    public Resource cargar(String nombre) {
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new ResourceNotFoundException("La foto no existe");
        }
        Path archivo = carpeta.resolve(nombre).normalize();
        if (!archivo.startsWith(carpeta) || !Files.isRegularFile(archivo)) {
            throw new ResourceNotFoundException("La foto no existe");
        }
        return new FileSystemResource(archivo);
    }

    private String almacenar(MultipartFile archivo, String prefijo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BadRequestException("Debe seleccionar una foto");
        }
        try {
            byte[] contenido = archivo.getBytes();
            if (contenido.length > TAMANO_MAXIMO_FOTO) {
                throw new BadRequestException("La foto no puede superar los 2 MB");
            }

            String extension = detectarExtension(contenido);
            if (extension == null) {
                throw new BadRequestException("La foto debe ser una imagen .png o .jpg");
            }

            String nombre = prefijo + "_" + System.currentTimeMillis() + "." + extension;
            Files.write(carpeta.resolve(nombre), contenido);
            return nombre;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la foto", e);
        }
    }

    /** Revisa la "firma" de los primeros bytes; devuelve "png", "jpg" o null si no es ninguno. */
    private String detectarExtension(byte[] b) {
        boolean png = b.length >= 8
                && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A;
        if (png) {
            return "png";
        }

        boolean jpg = b.length >= 3
                && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        return jpg ? "jpg" : null;
    }

    private void borrarSilencioso(String nombre) {
        try {
            Path archivo = carpeta.resolve(nombre).normalize();
            if (archivo.startsWith(carpeta)) {
                Files.deleteIfExists(archivo);
            }
        } catch (IOException e) {
            log.warn("No se pudo borrar la foto anterior {}", nombre, e);
        }
    }
}