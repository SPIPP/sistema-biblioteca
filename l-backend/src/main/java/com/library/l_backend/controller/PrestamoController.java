package com.library.l_backend.controller;

import com.library.l_backend.dto.request.PrestamoRequestDTO;
import com.library.l_backend.dto.response.*;
import com.library.l_backend.service.IPrestamoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
public class PrestamoController {

    private final IPrestamoService prestamoService;

    @GetMapping
    public ResponseEntity<PaginaDTO<PrestamoListaDTO>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "") String estudiante,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(prestamoService.listar(desde, hasta, estudiante, estado, pagina));
    }

    @GetMapping("/{codp}/detalle")
    public ResponseEntity<List<DetallePrestamoDTO>> detalle(@PathVariable Integer codp) {
        return ResponseEntity.ok(prestamoService.detalle(codp));
    }

    @PatchMapping("/{codp}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codp) {
        prestamoService.darDeBaja(codp);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{codp}/comprobante")
    public ResponseEntity<PrestamoComprobanteDTO> comprobante(@PathVariable Integer codp) {
        return ResponseEntity.ok(prestamoService.comprobante(codp));
    }
    @GetMapping("/opciones")
    public ResponseEntity<PrestamoOpcionesDTO> opciones() {
        return ResponseEntity.ok(prestamoService.opciones());
    }

    @PostMapping
    public ResponseEntity<PrestamoListaDTO> crear(@Valid @RequestBody PrestamoRequestDTO request,
                                                  Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prestamoService.crear(request, authentication.getName()));
    }
}