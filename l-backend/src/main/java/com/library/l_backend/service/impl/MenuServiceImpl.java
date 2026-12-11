package com.library.l_backend.service.impl;

import com.library.l_backend.dto.response.MenuConProcesosDTO;
import com.library.l_backend.dto.response.ProcesoDTO;
import com.library.l_backend.dto.response.RolDTO;
import com.library.l_backend.model.Rol;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.PrestamoRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final UsuarioRepo usuarioRepo;
    private final PrestamoRepo prestamoRepo;
    @Override
    @Transactional(readOnly = true)
    public java.util.List<RolDTO> obtenerRolesDeUsuario(String username) {
        Usuario usuario = buscarUsuario(username);

        return usuario.getRoles().stream()
                .filter(rol -> rol.getEstado() == 1)
                .map(rol -> new RolDTO(rol.getCodr(), rol.getNombre()))
                .sorted(Comparator.comparing(RolDTO::nombre))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<MenuConProcesosDTO> obtenerMenusDeRol(String username, Integer codr) {
        Usuario usuario = buscarUsuario(username);

        Rol rol = usuario.getRoles().stream()
                .filter(r -> r.getCodr().equals(codr))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("No tiene asignado ese rol"));

        return rol.getMenus().stream()
                .filter(menu -> menu.getEstado() == 1)
                .map(menu -> new MenuConProcesosDTO(
                        menu.getCodm(),
                        menu.getNombre(),
                        menu.getProcesos().stream()
                                .filter(p -> p.getEstado() == 1)
                                .map(p -> new ProcesoDTO(p.getCodp(), p.getNombre(), p.getEnlace()))
                                .sorted(Comparator.comparing(ProcesoDTO::nombre))
                                .toList()))
                .sorted(Comparator.comparing(MenuConProcesosDTO::nombre))
                .toList();
    }
    private Usuario buscarUsuario(String username) {
        return usuarioRepo.findByLogin(username)
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado: " + username));
    }
    @Override
    @Transactional(readOnly = true)
    public long contarMisPrestamos(String username) {
        return prestamoRepo.contarVigentesDeUsuario(username);
    }
}