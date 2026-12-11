package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.AreaRequestDTO;
import com.library.l_backend.dto.response.AreaDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Area;
import com.library.l_backend.repository.AreaRepo;
import com.library.l_backend.service.IAreaService;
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
public class AreaServiceImpl implements IAreaService {

    private static final int TAMANO_PAGINA = 10;

    private final AreaRepo areaRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<AreaDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Area> resultado = areaRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<AreaDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public AreaDTO crear(AreaRequestDTO request) {
        String nombre = request.nombre().trim();
        if (areaRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un área con ese nombre");
        }

        Area area = new Area();
        area.setNombre(nombre);
        area.setEstado(1);
        return aDto(areaRepo.save(area));
    }

    @Override
    @Transactional
    public AreaDTO modificar(Integer coda, AreaRequestDTO request) {
        Area area = buscar(coda);

        String nombre = request.nombre().trim();
        if (areaRepo.existsByNombreIgnoreCaseAndCodaNot(nombre, coda)) {
            throw new ConflictException("Ya existe un área con ese nombre");
        }

        area.setNombre(nombre);
        return aDto(area);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer coda) {
        Area area = buscar(coda);
        if (area.getEstado() == 0) {
            throw new ConflictException("El área ya está dada de baja");
        }
        area.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer coda) {
        Area area = buscar(coda);
        if (area.getEstado() == 1) {
            throw new ConflictException("El área ya está habilitada");
        }
        area.setEstado(1);
    }

    private Area buscar(Integer coda) {
        return areaRepo.findById(coda)
                .orElseThrow(() -> new ResourceNotFoundException("El área no existe"));
    }

    private AreaDTO aDto(Area area) {
        return new AreaDTO(area.getCoda(), area.getNombre(), area.getEstado());
    }
}