package com.library.l_backend.controller;

import com.library.l_backend.dto.request.AutorRequestDTO;
import com.library.l_backend.dto.response.AutorDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.service.IAutorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autores")
@RequiredArgsConstructor
public class AutorController {

    private final IAutorService autorService;

    @GetMapping
    public ResponseEntity<PaginaDTO<AutorDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(autorService.listar(filtro, estado, pagina));
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AutorDTO> obtener(@PathVariable Integer coda) {
        return ResponseEntity.ok(autorService.obtener(coda));
    }

    @PostMapping
    public ResponseEntity<AutorDTO> crear(@Valid @RequestBody AutorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autorService.crear(request));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AutorDTO> modificar(@PathVariable Integer coda,
                                              @Valid @RequestBody AutorRequestDTO request) {
        return ResponseEntity.ok(autorService.modificar(coda, request));
    }

    @PatchMapping("/{coda}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer coda) {
        autorService.darDeBaja(coda);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer coda) {
        autorService.habilitar(coda);
        return ResponseEntity.noContent().build();
    }
}