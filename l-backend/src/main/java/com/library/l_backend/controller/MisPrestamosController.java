package com.library.l_backend.controller;

import com.library.l_backend.dto.response.PrestamoComprobanteDTO;
import com.library.l_backend.service.IPrestamoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/mis-prestamos")
@RequiredArgsConstructor
public class MisPrestamosController {

    private final IPrestamoService prestamoService;

    @GetMapping
    public ResponseEntity<List<PrestamoComprobanteDTO>> listar(Authentication authentication) {
        return ResponseEntity.ok(prestamoService.listarDeUsuario(authentication.getName()));
    }
}