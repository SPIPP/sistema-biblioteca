package com.library.l_backend.controller;

import com.library.l_backend.dto.request.LoginRequestDTO;
import com.library.l_backend.dto.response.AuthResponseDTO;
import com.library.l_backend.service.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

   /* // TEMPORAL: solo para probar el filtro JWT; se elimina después
    @GetMapping("/ping")
    public ResponseEntity<String> ping(Authentication authentication) {
        return ResponseEntity.ok("Autenticado como: " + authentication.getName());
    }*/

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication) {
        authService.logout(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
