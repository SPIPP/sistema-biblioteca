package com.library.l_backend.controller;

import com.library.l_backend.dto.response.MenuConProcesosDTO;
import com.library.l_backend.dto.response.RolDTO;
import com.library.l_backend.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seguridad")
@RequiredArgsConstructor
public class MenuController {
    private final IMenuService menuService;
    @GetMapping("/mis-roles")
    public ResponseEntity<List<RolDTO>> misRoles(Authentication authentication) {
        return ResponseEntity.ok(menuService.obtenerRolesDeUsuario(authentication.getName()));
    }
    @GetMapping("/menus/{codr}")
    public ResponseEntity<List<MenuConProcesosDTO>> menusDeRol(@PathVariable Integer codr, Authentication authentication) {
        return ResponseEntity.ok(menuService.obtenerMenusDeRol(authentication.getName(), codr));
    }
    @GetMapping("/mis-prestamos/total")
    public ResponseEntity<Long> misPrestamos(Authentication authentication) {
        return ResponseEntity.ok(menuService.contarMisPrestamos(authentication.getName()));
    }
}