package com.library.l_backend.controller;

import com.library.l_backend.dto.response.FotoResponseDTO;
import com.library.l_backend.service.IFotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.time.Duration;
import org.springframework.security.core.Authentication;

@RestController
@RequiredArgsConstructor
public class FotoController {

    private final IFotoService fotoService;

    // Protegido: requiere el proceso /per (lo cubre la regla /api/personal/** de SecurityConfig)
    @PostMapping("/api/personal/{codper}/foto")
    public ResponseEntity<FotoResponseDTO> subir(@PathVariable Integer codper,
                                                 @RequestParam("foto") MultipartFile foto) {
        return ResponseEntity.ok(new FotoResponseDTO(fotoService.guardarDePersona(codper, foto)));
    }

    // Público: una etiqueta <img> no puede enviar el token
    @GetMapping("/api/public/fotos/{nombre}")
    public ResponseEntity<Resource> ver(@PathVariable String nombre) {
        Resource recurso = fotoService.cargar(nombre);
        MediaType tipo = nombre.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(recurso);
    }

    // Solo exige estar conectado: cada usuario cambia su propia foto
    @GetMapping("/api/seguridad/mi-foto")
    public ResponseEntity<FotoResponseDTO> miFoto(Authentication authentication) {
        return ResponseEntity.ok(new FotoResponseDTO(fotoService.obtenerFotoDeUsuario(authentication.getName())));
    }

    @PostMapping("/api/seguridad/mi-foto")
    public ResponseEntity<FotoResponseDTO> cambiarMiFoto(Authentication authentication,
                                                         @RequestParam("foto") MultipartFile foto) {
        return ResponseEntity.ok(new FotoResponseDTO(fotoService.guardarDeUsuario(authentication.getName(), foto)));
    }
}