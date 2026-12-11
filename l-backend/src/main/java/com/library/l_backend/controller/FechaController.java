package com.library.l_backend.controller;

import com.library.l_backend.dto.response.FechaResponseDTO;
import com.library.l_backend.util.FechaUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/public")
public class FechaController {

    @GetMapping("/fecha")
    public ResponseEntity<FechaResponseDTO> fechaActual() {
        return ResponseEntity.ok(new FechaResponseDTO(FechaUtil.fechaLiteral(LocalDate.now())));
    }
}
