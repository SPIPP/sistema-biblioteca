package com.library.l_backend.service.impl;

import com.library.l_backend.dto.response.MenuAsignacionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Menu;
import com.library.l_backend.model.Rol;
import com.library.l_backend.repository.MenuRepo;
import com.library.l_backend.repository.RolRepo;
import com.library.l_backend.service.IAsignacionMenuService;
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

@Service
@RequiredArgsConstructor
public class AsignacionMenuServiceImpl implements IAsignacionMenuService {

    private static final int TAMANO_PAGINA = 10;

    private final RolRepo rolRepo;
    private final MenuRepo menuRepo;

    // Solo roles activos
    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<RolGestionDTO> listarRoles(String filtro, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Rol> resultado = rolRepo.buscar(patron, 1, pageable);

        List<RolGestionDTO> contenido = resultado.getContent().stream()
                .map(r -> new RolGestionDTO(r.getCodr(), r.getNombre(), r.getEstado()))
                .toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<MenuAsignacionDTO> listarMenus(Integer codr, String filtro, String asignacion, int pagina) {
        Rol rol = buscarRol(codr);

        int modo = switch (asignacion) {
            case "si" -> 1;
            case "no" -> 2;
            default -> 0;
        };
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Menu> resultado = menuRepo.buscarParaAsignacion(patron, codr, modo, pageable);

        Set<Integer> asignados = rol.getMenus().stream()
                .map(Menu::getCodm)
                .collect(Collectors.toSet());
        List<MenuAsignacionDTO> contenido = resultado.getContent().stream()
                .map(m -> new MenuAsignacionDTO(m.getCodm(), m.getNombre(), asignados.contains(m.getCodm())))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void asignar(Integer codr, Integer codm) {
        Rol rol = buscarRol(codr);
        // Es un Set: si ya estaba asignado no se duplica la fila de rolme
        rol.getMenus().add(buscarMenu(codm));
    }

    @Override
    @Transactional
    public void desasignar(Integer codr, Integer codm) {
        Rol rol = buscarRol(codr);
        rol.getMenus().remove(buscarMenu(codm));
    }

    private Rol buscarRol(Integer codr) {
        return rolRepo.findById(codr)
                .orElseThrow(() -> new ResourceNotFoundException("El rol no existe"));
    }

    private Menu buscarMenu(Integer codm) {
        return menuRepo.findById(codm)
                .orElseThrow(() -> new ResourceNotFoundException("El menú no existe"));
    }
}