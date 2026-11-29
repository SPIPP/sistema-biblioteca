package com.library.l_backend.controller;

import com.library.l_backend.dto.response.DetalleDevolucionDTO;
import com.library.l_backend.dto.response.DevolucionListaDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.service.IDevolucionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/anulaciones")
@RequiredArgsConstructor
public class AnulacionController {

    private final IDevolucionService devolucionService;

    @GetMapping
    public ResponseEntity<PaginaDTO<DevolucionListaDTO>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "") String estudiante,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(devolucionService.listar(desde, hasta, estudiante, estado, pagina));
    }

    @GetMapping("/{codd}/detalle")
    public ResponseEntity<List<DetalleDevolucionDTO>> detalle(@PathVariable Integer codd) {
        return ResponseEntity.ok(devolucionService.detalle(codd));
    }

    @PatchMapping("/{codd}/anular")
    public ResponseEntity<Void> anular(@PathVariable Integer codd) {
        devolucionService.anular(codd);
        return ResponseEntity.noContent().build();
    }
}