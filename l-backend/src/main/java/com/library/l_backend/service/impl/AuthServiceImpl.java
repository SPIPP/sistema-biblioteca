package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.LoginRequestDTO;
import com.library.l_backend.dto.response.AuthResponseDTO;
import com.library.l_backend.model.Datos;
import com.library.l_backend.model.Persona;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.DatosRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.security.jwt.JwtUtils;
import com.library.l_backend.service.IAuthService;
import com.library.l_backend.util.FechaUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.library.l_backend.security.jwt.LogoutRegistry;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepo usuarioRepo;
    private final DatosRepo datosRepo;
    private final JwtUtils jwtUtils;
    private final LogoutRegistry logoutRegistry;

    @Override
    public void logout(String username) {
        logoutRegistry.registrarLogout(username);
    }
    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO request) {

        // 1. Spring valida usuario y contraseña; si son incorrectos lanza una excepción
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        String username = authentication.getName();

        // 2. Persona asociada al usuario
        Usuario usuario = usuarioRepo.findByLogin(username)
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado: " + username));
        Persona persona = usuario.getPersona();

        // 3. Cédula: puede no existir fila en la tabla datos
        String cedula = datosRepo.findByPersona_Codper(persona.getCodper())
                .map(Datos::getCi)
                .orElse(null);

        // 4. Nombre completo, ignorando apellidos vacíos
        String nombreCompleto = Stream.of(persona.getNombre(), persona.getAp(), persona.getAm())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));

        // 5. Token y fecha
        String token = jwtUtils.generateToken(username);
        String fecha = FechaUtil.fechaLiteral(LocalDate.now());

        return new AuthResponseDTO(fecha, cedula, nombreCompleto, token, username);
    }
}