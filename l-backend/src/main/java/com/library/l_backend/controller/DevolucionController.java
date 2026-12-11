package com.library.l_backend.controller;

import com.library.l_backend.dto.request.DevolucionRequestDTO;
import com.library.l_backend.dto.response.DetallePrestamoDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.PrestamoListaDTO;
import com.library.l_backend.service.IDevolucionService;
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
@RequestMapping("/api/devoluciones")
@RequiredArgsConstructor
public class DevolucionController {

    private final IPrestamoService prestamoService;
    private final IDevolucionService devolucionService;

    @GetMapping("/prestamos")
    public ResponseEntity<PaginaDTO<PrestamoListaDTO>> listarPrestamos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "") String estudiante,
            @RequestParam(required = false) Integer codp,
            @RequestParam(defaultValue = "true") boolean pendientes,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(
                prestamoService.listarParaDevolucion(desde, hasta, estudiante, codp, pendientes, pagina));
    }

    @GetMapping("/prestamos/{codp}/detalle")
    public ResponseEntity<List<DetallePrestamoDTO>> detalle(@PathVariable Integer codp) {
        return ResponseEntity.ok(prestamoService.detalle(codp));
    }

    @PostMapping
    public ResponseEntity<Void> registrar(@Valid @RequestBody DevolucionRequestDTO request,
                                          Authentication authentication) {
        devolucionService.registrar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}