package com.library.l_backend.controller;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolAsignacionDTO;
import com.library.l_backend.dto.response.UsuarioAsignacionDTO;
import com.library.l_backend.service.IAsignacionRolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignacion-roles")
@RequiredArgsConstructor
public class AsignacionRolController {

    private final IAsignacionRolService asignacionService;

    @GetMapping("/usuarios")
    public ResponseEntity<PaginaDTO<UsuarioAsignacionDTO>> listarUsuarios(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(asignacionService.listarUsuarios(filtro, pagina));
    }

    @GetMapping("/usuarios/{login}/roles")
    public ResponseEntity<PaginaDTO<RolAsignacionDTO>> listarRoles(
            @PathVariable String login,
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "todos") String asignacion,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(asignacionService.listarRoles(login, filtro, asignacion, pagina));
    }

    @PutMapping("/usuarios/{login}/roles/{codr}")
    public ResponseEntity<Void> asignar(@PathVariable String login, @PathVariable Integer codr) {
        asignacionService.asignar(login, codr);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{login}/roles/{codr}")
    public ResponseEntity<Void> desasignar(@PathVariable String login, @PathVariable Integer codr) {
        asignacionService.desasignar(login, codr);
        return ResponseEntity.noContent().build();
    }
}