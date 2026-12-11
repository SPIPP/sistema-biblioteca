package com.library.l_backend.service.impl;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolAsignacionDTO;
import com.library.l_backend.dto.response.UsuarioAsignacionDTO;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Persona;
import com.library.l_backend.model.Rol;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.RolRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.service.IAsignacionRolService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AsignacionRolServiceImpl implements IAsignacionRolService {

    private static final int TAMANO_PAGINA = 10;

    private final UsuarioRepo usuarioRepo;
    private final RolRepo rolRepo;

    // Solo usuarios activos
    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<UsuarioAsignacionDTO> listarUsuarios(String filtro, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA);

        Page<Usuario> resultado = usuarioRepo.buscarParaAsignacion(patron, pageable);

        List<UsuarioAsignacionDTO> contenido = resultado.getContent().stream()
                .map(u -> new UsuarioAsignacionDTO(u.getLogin(), nombreCompleto(u.getPersona())))
                .toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    // Solo roles activos
    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<RolAsignacionDTO> listarRoles(String login, String filtro, String asignacion, int pagina) {
        Usuario usuario = buscarUsuario(login);

        int modo = switch (asignacion) {
            case "si" -> 1;
            case "no" -> 2;
            default -> 0;
        };
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Rol> resultado = rolRepo.buscarParaAsignacion(patron, login, modo, pageable);

        Set<Integer> asignados = usuario.getRoles().stream()
                .map(Rol::getCodr)
                .collect(Collectors.toSet());
        List<RolAsignacionDTO> contenido = resultado.getContent().stream()
                .map(r -> new RolAsignacionDTO(r.getCodr(), r.getNombre(), asignados.contains(r.getCodr())))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void asignar(String login, Integer codr) {
        Usuario usuario = buscarUsuario(login);
        // Es un Set: si ya estaba asignado no se duplica la fila de rolusu
        usuario.getRoles().add(buscarRol(codr));
    }

    @Override
    @Transactional
    public void desasignar(String login, Integer codr) {
        Usuario usuario = buscarUsuario(login);
        usuario.getRoles().remove(buscarRol(codr));
    }

    private Usuario buscarUsuario(String login) {
        return usuarioRepo.findById(login)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe"));
    }

    private Rol buscarRol(Integer codr) {
        return rolRepo.findById(codr)
                .orElseThrow(() -> new ResourceNotFoundException("El rol no existe"));
    }

    private String nombreCompleto(Persona persona) {
        return Stream.of(persona.getNombre(), persona.getAp(), persona.getAm())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }
}