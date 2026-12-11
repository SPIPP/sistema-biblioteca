package com.library.l_backend.controller;

import com.library.l_backend.dto.response.MenuGestionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.ProcesoAsignacionDTO;
import com.library.l_backend.service.IAsignacionProcesoService;
import com.library.l_backend.service.IMenuGestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignacion-procesos")
@RequiredArgsConstructor
public class AsignacionProcesoController {

    private final IAsignacionProcesoService asignacionService;
    private final IMenuGestionService menuGestionService;

    // Solo menús activos
    @GetMapping("/menus")
    public ResponseEntity<PaginaDTO<MenuGestionDTO>> listarMenus(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(menuGestionService.listar(filtro, 1, pagina));
    }

    @GetMapping("/menus/{codm}/procesos")
    public ResponseEntity<PaginaDTO<ProcesoAsignacionDTO>> listarProcesos(
            @PathVariable Integer codm,
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "todos") String asignacion,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(asignacionService.listarProcesos(codm, filtro, asignacion, pagina));
    }

    @PutMapping("/menus/{codm}/procesos/{codp}")
    public ResponseEntity<Void> asignar(@PathVariable Integer codm, @PathVariable Integer codp) {
        asignacionService.asignar(codm, codp);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/menus/{codm}/procesos/{codp}")
    public ResponseEntity<Void> desasignar(@PathVariable Integer codm, @PathVariable Integer codp) {
        asignacionService.desasignar(codm, codp);
        return ResponseEntity.noContent().build();
    }
}