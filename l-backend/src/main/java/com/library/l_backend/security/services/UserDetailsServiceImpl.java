package com.library.l_backend.security.services;

import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepo usuarioRepo;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepo.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // La cuenta sirve solo si el usuario está activo Y su persona no fue dada de baja
        boolean activo = usuario.getEstado() == 1 && usuario.getPersona().getEstado() == 1;

        return new User(
                usuario.getLogin(),
                usuario.getPasswd(),
                activo,     // enabled
                true,       // accountNonExpired
                true,       // credentialsNonExpired
                true,       // accountNonLocked
                List.of()   // authorities: sin roles por ahora
        );
    }
}