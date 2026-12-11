package com.library.l_backend.security.jwt;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LogoutRegistry {

    // login del usuario -> segundo (epoch) del último "Desconectar"
    private final Map<String, Long> ultimoLogout = new ConcurrentHashMap<>();

    /** Desde este instante, los tokens anteriores del usuario dejan de valer. */
    public void registrarLogout(String username) {
        ultimoLogout.put(username, Instant.now().getEpochSecond());
    }

    /** true si el token se emitió antes del último logout del usuario. */
    public boolean estaInvalidado(String username, Date emitidoEn) {
        Long logout = ultimoLogout.get(username);
        return logout != null && (emitidoEn.getTime() / 1000) < logout;
    }
}