package com.library.l_backend.controller;

import com.library.l_backend.dto.request.EditorialRequestDTO;
import com.library.l_backend.dto.response.EditorialDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.service.IEditorialService;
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
@RequestMapping("/api/editoriales")
@RequiredArgsConstructor
public class EditorialController {

    private final IEditorialService editorialService;

    @GetMapping
    public ResponseEntity<PaginaDTO<EditorialDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(editorialService.listar(filtro, estado, pagina));
    }

    @PostMapping
    public ResponseEntity<EditorialDTO> crear(@Valid @RequestBody EditorialRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(editorialService.crear(request));
    }

    @PutMapping("/{code}")
    public ResponseEntity<EditorialDTO> modificar(@PathVariable Integer code,
                                                  @Valid @RequestBody EditorialRequestDTO request) {
        return ResponseEntity.ok(editorialService.modificar(code, request));
    }

    @PatchMapping("/{code}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer code) {
        editorialService.darDeBaja(code);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{code}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer code) {
        editorialService.habilitar(code);
        return ResponseEntity.noContent().build();
    }
}