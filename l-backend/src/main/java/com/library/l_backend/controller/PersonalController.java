package com.library.l_backend.controller;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.PersonalDetalleDTO;
import com.library.l_backend.dto.response.PersonalListaDTO;
import com.library.l_backend.service.IPersonalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import com.library.l_backend.dto.request.PersonalRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/personal")
@RequiredArgsConstructor
public class PersonalController {

    private final IPersonalService personalService;

    @GetMapping
    public ResponseEntity<PaginaDTO<PersonalListaDTO>> listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) String tipo,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(personalService.listar(filtro, estado, tipo, pagina));
    }

    @GetMapping("/{codper}")
    public ResponseEntity<PersonalDetalleDTO> obtener(@PathVariable Integer codper) {
        return ResponseEntity.ok(personalService.obtener(codper));
    }

    @PostMapping
    public ResponseEntity<PersonalDetalleDTO> crear(@Valid @RequestBody PersonalRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personalService.crear(request));
    }

    @PutMapping("/{codper}")
    public ResponseEntity<PersonalDetalleDTO> modificar(@PathVariable Integer codper,
                                                        @Valid @RequestBody PersonalRequestDTO request) {
        return ResponseEntity.ok(personalService.modificar(codper, request));
    }

    @PatchMapping("/{codper}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codper, Authentication authentication) {
        personalService.darDeBaja(codper, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codper}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codper) {
        personalService.habilitar(codper);
        return ResponseEntity.noContent().build();
    }
}