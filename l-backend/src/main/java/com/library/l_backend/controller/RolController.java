package com.library.l_backend.controller;

import com.library.l_backend.dto.request.RolRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;
import com.library.l_backend.service.IRolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final IRolService rolService;

    @GetMapping
    public ResponseEntity<PaginaDTO<RolGestionDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(rolService.listar(filtro, estado, pagina));
    }

    @PatchMapping("/{codr}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codr) {
        rolService.darDeBaja(codr);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codr}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codr) {
        rolService.habilitar(codr);
        return ResponseEntity.noContent().build();
    }
    @PostMapping
    public ResponseEntity<RolGestionDTO> crear(@Valid @RequestBody RolRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolService.crear(request));
    }
    @PutMapping("/{codr}")
    public ResponseEntity<RolGestionDTO> modificar(@PathVariable Integer codr,
                                                   @Valid @RequestBody RolRequestDTO request) {
        return ResponseEntity.ok(rolService.modificar(codr, request));
    }
}