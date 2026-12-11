package com.library.l_backend.controller;

import com.library.l_backend.dto.response.MenuAsignacionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;
import com.library.l_backend.service.IAsignacionMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignacion-menus")
@RequiredArgsConstructor
public class AsignacionMenuController {

    private final IAsignacionMenuService asignacionService;

    @GetMapping("/roles")
    public ResponseEntity<PaginaDTO<RolGestionDTO>> listarRoles(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(asignacionService.listarRoles(filtro, pagina));
    }

    @GetMapping("/roles/{codr}/menus")
    public ResponseEntity<PaginaDTO<MenuAsignacionDTO>> listarMenus(
            @PathVariable Integer codr,
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "todos") String asignacion,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(asignacionService.listarMenus(codr, filtro, asignacion, pagina));
    }

    @PutMapping("/roles/{codr}/menus/{codm}")
    public ResponseEntity<Void> asignar(@PathVariable Integer codr, @PathVariable Integer codm) {
        asignacionService.asignar(codr, codm);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/roles/{codr}/menus/{codm}")
    public ResponseEntity<Void> desasignar(@PathVariable Integer codr, @PathVariable Integer codm) {
        asignacionService.desasignar(codr, codm);
        return ResponseEntity.noContent().build();
    }
}