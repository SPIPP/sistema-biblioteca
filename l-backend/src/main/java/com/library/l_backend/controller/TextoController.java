package com.library.l_backend.controller;

import com.library.l_backend.dto.request.TextoRequestDTO;
import com.library.l_backend.dto.response.AutorOpcionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoDetalleDTO;
import com.library.l_backend.dto.response.TextoListaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import com.library.l_backend.service.ITextoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/textos")
@RequiredArgsConstructor
public class TextoController {

    private final ITextoService textoService;

    @GetMapping
    public ResponseEntity<PaginaDTO<TextoListaDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(textoService.listar(filtro, estado, code, coda, codtipo, pagina));
    }

    // Las listas desplegables del filtro y del formulario
    @GetMapping("/opciones")
    public ResponseEntity<TextoOpcionesDTO> opciones() {
        return ResponseEntity.ok(textoService.opciones());
    }

    // Buscador de autores para el formulario (máximo 10 resultados)
    @GetMapping("/autores")
    public ResponseEntity<List<AutorOpcionDTO>> buscarAutores(@RequestParam(defaultValue = "") String filtro) {
        return ResponseEntity.ok(textoService.buscarAutores(filtro));
    }

    @GetMapping("/{codt}")
    public ResponseEntity<TextoDetalleDTO> obtener(@PathVariable Integer codt) {
        return ResponseEntity.ok(textoService.obtener(codt));
    }

    // Los datos (JSON) y el documento digital opcional viajan juntos en una petición multipart
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoDetalleDTO> crear(
            @Valid @RequestPart("datos") TextoRequestDTO datos,
            @RequestPart(value = "documento", required = false) MultipartFile documento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(textoService.crear(datos, documento));
    }

    @PutMapping(value = "/{codt}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoDetalleDTO> modificar(
            @PathVariable Integer codt,
            @Valid @RequestPart("datos") TextoRequestDTO datos,
            @RequestPart(value = "documento", required = false) MultipartFile documento) {
        return ResponseEntity.ok(textoService.modificar(codt, datos, documento));
    }

    @PatchMapping("/{codt}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codt) {
        textoService.darDeBaja(codt);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codt}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codt) {
        textoService.habilitar(codt);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{codt}/documento")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Integer codt) {
        ITextoService.DocumentoDescarga documento = textoService.descargarDocumento(codt);

        ContentDisposition disposicion = ContentDisposition.attachment()
                .filename(documento.nombreArchivo(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .body(documento.recurso());
    }
}