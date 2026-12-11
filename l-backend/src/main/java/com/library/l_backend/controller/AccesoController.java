package com.library.l_backend.controller;

import com.library.l_backend.dto.request.AsignarAccesoDTO;
import com.library.l_backend.dto.request.CambiarPasswordDTO;
import com.library.l_backend.service.IAccesoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

@RestController
@RequestMapping("/api/personal/{codper}/acceso")
@RequiredArgsConstructor
public class AccesoController {

    private final IAccesoService accesoService;

    @PostMapping
    public ResponseEntity<Void> asignar(@PathVariable Integer codper,
                                        @Valid @RequestBody AsignarAccesoDTO request) {
        accesoService.asignar(codper, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @PutMapping
    public ResponseEntity<Void> cambiarPassword(@PathVariable Integer codper,
                                                @Valid @RequestBody CambiarPasswordDTO request,
                                                Principal principal) {
        accesoService.cambiarPassword(codper, request, principal.getName());
        return ResponseEntity.noContent().build();
    }
}