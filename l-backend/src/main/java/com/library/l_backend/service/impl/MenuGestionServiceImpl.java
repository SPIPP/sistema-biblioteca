package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.MenuRequestDTO;
import com.library.l_backend.dto.response.MenuGestionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Menu;
import com.library.l_backend.repository.MenuRepo;
import com.library.l_backend.service.IMenuGestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuGestionServiceImpl implements IMenuGestionService {

    private static final int TAMANO_PAGINA = 10;

    private final MenuRepo menuRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<MenuGestionDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Menu> resultado = menuRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<MenuGestionDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codm) {
        Menu menu = buscar(codm);
        if (menu.getEstado() == 0) {
            throw new ConflictException("El menú ya está dado de baja");
        }
        menu.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codm) {
        Menu menu = buscar(codm);
        if (menu.getEstado() == 1) {
            throw new ConflictException("El menú ya está habilitado");
        }
        menu.setEstado(1);
    }

    private Menu buscar(Integer codm) {
        return menuRepo.findById(codm)
                .orElseThrow(() -> new ResourceNotFoundException("El menú no existe"));
    }

    private MenuGestionDTO aDto(Menu menu) {
        return new MenuGestionDTO(menu.getCodm(), menu.getNombre(), menu.getEstado());
    }
    @Override
    @Transactional
    public MenuGestionDTO crear(MenuRequestDTO request) {
        String nombre = request.nombre().trim();
        if (menuRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un menú con ese nombre");
        }

        Menu menu = new Menu();
        menu.setNombre(nombre);
        menu.setEstado(1);
        return aDto(menuRepo.save(menu));
    }

    @Override
    @Transactional
    public MenuGestionDTO modificar(Integer codm, MenuRequestDTO request) {
        Menu menu = buscar(codm);

        String nombre = request.nombre().trim();
        if (menuRepo.existsByNombreIgnoreCaseAndCodmNot(nombre, codm)) {
            throw new ConflictException("Ya existe un menú con ese nombre");
        }

        menu.setNombre(nombre);
        return aDto(menu);
    }
}