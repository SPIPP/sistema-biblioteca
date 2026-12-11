package com.library.l_backend.controller;

import com.library.l_backend.dto.request.EjemplarModificarRequestDTO;
import com.library.l_backend.dto.request.EjemplarRequestDTO;
import com.library.l_backend.dto.response.EjemplarDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoListaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import com.library.l_backend.service.IEjemplarService;
import com.library.l_backend.service.ITextoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ejemplares")
@RequiredArgsConstructor
public class EjemplarController {

    private final IEjemplarService ejemplarService;
    private final ITextoService textoService;

    // Textos y listas del filtro bajo el permiso de Ejemplares ("/eje"), sin exigir el de Textos
    @GetMapping("/textos")
    public ResponseEntity<PaginaDTO<TextoListaDTO>> listarTextos(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(textoService.listar(filtro, estado, code, coda, codtipo, pagina));
    }

    @GetMapping("/opciones")
    public ResponseEntity<TextoOpcionesDTO> opciones() {
        return ResponseEntity.ok(textoService.opciones());
    }

    @GetMapping
    public ResponseEntity<PaginaDTO<EjemplarDTO>> listar(
            @RequestParam Integer codt,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(ejemplarService.listar(codt, estado, pagina));
    }

    @PatchMapping("/{codinv}/baja")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer codinv, Authentication authentication) {
        ejemplarService.darDeBaja(codinv, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codinv}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codinv) {
        ejemplarService.habilitar(codinv);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<EjemplarDTO> crear(@Valid @RequestBody EjemplarRequestDTO request,
                                             Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ejemplarService.crear(request, authentication.getName()));
    }
    @PutMapping("/{codinv}")
    public ResponseEntity<EjemplarDTO> modificar(@PathVariable Integer codinv,
                                                 @Valid @RequestBody EjemplarModificarRequestDTO request) {
        return ResponseEntity.ok(ejemplarService.modificar(codinv, request));
    }
}