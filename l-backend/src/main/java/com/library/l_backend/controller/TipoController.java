package com.library.l_backend.controller;

import com.library.l_backend.dto.request.TipoRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TipoDTO;
import com.library.l_backend.service.ITipoService;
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
@RequestMapping("/api/tipos")
@RequiredArgsConstructor
public class TipoController {

    private final ITipoService tipoService;

    @GetMapping
    public ResponseEntity<PaginaDTO<TipoDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(tipoService.listar(filtro, estado, pagina));
    }

    @PostMapping
    public ResponseEntity<TipoDTO> crear(@Valid @RequestBody TipoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoService.crear(request));
    }

    @PutMapping("/{codtipo}")
    public ResponseEntity<TipoDTO> modificar(@PathVariable Integer codtipo,
                                             @Valid @RequestBody TipoRequestDTO request) {
        return ResponseEntity.ok(tipoService.modificar(codtipo, request));
    }

    @PatchMapping("/{codtipo}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codtipo) {
        tipoService.darDeBaja(codtipo);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codtipo}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codtipo) {
        tipoService.habilitar(codtipo);
        return ResponseEntity.noContent().build();
    }
}