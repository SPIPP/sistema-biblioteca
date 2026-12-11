package com.library.l_backend.security.services;

import com.library.l_backend.repository.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PermisoService {

    private final UsuarioRepo usuarioRepo;

    /** true si algún rol activo del usuario incluye el proceso con ese enlace. */
    public boolean tieneAcceso(String username, String enlace) {
        return usuarioRepo.contarAccesoAProceso(username, enlace) > 0;
    }
}