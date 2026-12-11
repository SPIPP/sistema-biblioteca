package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.AsignarAccesoDTO;
import com.library.l_backend.dto.request.CambiarPasswordDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Persona;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.PersonaRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.security.jwt.LogoutRegistry;
import com.library.l_backend.service.IAccesoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AccesoServiceImpl implements IAccesoService {

    private final PersonaRepo personaRepo;
    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final LogoutRegistry logoutRegistry;

    @Override
    @Transactional
    public void asignar(Integer codper, AsignarAccesoDTO request) {
        Persona persona = buscarPersona(codper);

        if (persona.getEstado() == 0) {
            throw new ConflictException("No se puede asignar acceso a una persona dada de baja");
        }
        if (usuarioRepo.findByPersona_Codper(codper).isPresent()) {
            throw new ConflictException("La persona ya tiene datos de acceso");
        }
        if (usuarioRepo.existsByLoginIgnoreCase(request.login())) {
            throw new ConflictException("Ya existe un usuario con ese nombre");
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(request.login());
        usuario.setPasswd(passwordEncoder.encode(request.password()));
        usuario.setEstado(1);
        usuario.setPersona(persona);
        usuarioRepo.save(usuario);
    }
    @Override
    @Transactional
    public void cambiarPassword(Integer codper, CambiarPasswordDTO request, String actor) {
        buscarPersona(codper); // 404 si la persona no existe

        Usuario usuario = usuarioRepo.findByPersona_Codper(codper)
                .orElseThrow(() -> new ConflictException("La persona no tiene datos de acceso"));

        exigirJerarquia(actor, usuario.getLogin());

        usuario.setPasswd(passwordEncoder.encode(request.password()));

        // Las sesiones abiertas con la contraseña anterior dejan de valer
        logoutRegistry.registrarLogout(usuario.getLogin());
    }
    // Solo puede cambiar la contraseña de otro quien tenga, como mínimo, todos sus permisos
    private void exigirJerarquia(String actor, String objetivo) {
        if (actor.equals(objetivo)) {
            return;
        }
        Set<String> permisosActor = usuarioRepo.listarEnlaces(actor, true);
        Set<String> permisosObjetivo = usuarioRepo.listarEnlaces(objetivo, false);
        if (!permisosActor.containsAll(permisosObjetivo)) {
            throw new AccessDeniedException(
                    "No puede cambiar la contraseña de un usuario con más permisos que usted");
        }
    }
    private Persona buscarPersona(Integer codper) {
        return personaRepo.findById(codper)
                .orElseThrow(() -> new ResourceNotFoundException("La persona no existe"));
    }
}