package com.library.l_backend.controller;

import com.library.l_backend.dto.response.EjemplarDigitalDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import com.library.l_backend.service.IBibliotecaDigitalService;
import com.library.l_backend.service.ITextoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

// Sin permiso de proceso: cualquier usuario autenticado puede buscar y ver los ejemplares
@RestController
@RequestMapping("/api/public/biblioteca-digital")
@RequiredArgsConstructor
public class BibliotecaDigitalController {

    private final IBibliotecaDigitalService bibliotecaService;
    @GetMapping("/opciones")
    public ResponseEntity<TextoOpcionesDTO> opciones() {
        return ResponseEntity.ok(bibliotecaService.opciones());
    }

    @GetMapping
    public ResponseEntity<PaginaDTO<EjemplarDigitalDTO>> buscar(
            @RequestParam(defaultValue = "") String titulo,
            @RequestParam(defaultValue = "") String autor,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(bibliotecaService.buscar(titulo, autor, code, coda, codtipo, pagina));
    }

    // Se envía "inline" para que el navegador lo muestre en vez de descargarlo
    @GetMapping("/{codt}/documento")
    public ResponseEntity<Resource> documento(@PathVariable Integer codt) {
        ITextoService.DocumentoDescarga documento = bibliotecaService.documento(codt);

        ContentDisposition disposicion = ContentDisposition.inline()
                .filename(documento.nombreArchivo(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .body(documento.recurso());
    }
}