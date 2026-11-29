package com.library.l_backend.controller;

import com.library.l_backend.dto.request.AreaRequestDTO;
import com.library.l_backend.dto.response.AreaDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.service.IAreaService;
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
@RequestMapping("/api/areas")
@RequiredArgsConstructor
public class AreaController {

    private final IAreaService areaService;

    @GetMapping
    public ResponseEntity<PaginaDTO<AreaDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(areaService.listar(filtro, estado, pagina));
    }

    @PostMapping
    public ResponseEntity<AreaDTO> crear(@Valid @RequestBody AreaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(areaService.crear(request));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AreaDTO> modificar(@PathVariable Integer coda,
                                             @Valid @RequestBody AreaRequestDTO request) {
        return ResponseEntity.ok(areaService.modificar(coda, request));
    }

    @PatchMapping("/{coda}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer coda) {
        areaService.darDeBaja(coda);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer coda) {
        areaService.habilitar(coda);
        return ResponseEntity.noContent().build();
    }
}