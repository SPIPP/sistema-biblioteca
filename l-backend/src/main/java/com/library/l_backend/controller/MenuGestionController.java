package com.library.l_backend.controller;

import com.library.l_backend.dto.request.MenuRequestDTO;
import com.library.l_backend.dto.response.MenuGestionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.service.IMenuGestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuGestionController {

    private final IMenuGestionService menuGestionService;

    @GetMapping
    public ResponseEntity<PaginaDTO<MenuGestionDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(menuGestionService.listar(filtro, estado, pagina));
    }

    @PatchMapping("/{codm}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codm) {
        menuGestionService.darDeBaja(codm);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codm}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codm) {
        menuGestionService.habilitar(codm);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<MenuGestionDTO> crear(@Valid @RequestBody MenuRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuGestionService.crear(request));
    }
    @PutMapping("/{codm}")
    public ResponseEntity<MenuGestionDTO> modificar(@PathVariable Integer codm,
                                                    @Valid @RequestBody MenuRequestDTO request) {
        return ResponseEntity.ok(menuGestionService.modificar(codm, request));
    }
}