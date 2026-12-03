package com.library.l_backend.service.impl;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.ProcesoAsignacionDTO;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Menu;
import com.library.l_backend.model.Proceso;
import com.library.l_backend.repository.MenuRepo;
import com.library.l_backend.repository.ProcesoRepo;
import com.library.l_backend.service.IAsignacionProcesoService;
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
public class AsignacionProcesoServiceImpl implements IAsignacionProcesoService {

    private static final int TAMANO_PAGINA = 10;

    private final MenuRepo menuRepo;
    private final ProcesoRepo procesoRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<ProcesoAsignacionDTO> listarProcesos(Integer codm, String filtro, String asignacion, int pagina) {
        Menu menu = buscarMenu(codm);

        int modo = switch (asignacion) {
            case "si" -> 1;
            case "no" -> 2;
            default -> 0;
        };
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Proceso> resultado = procesoRepo.buscarParaAsignacion(patron, codm, modo, pageable);

        Set<Integer> asignados = menu.getProcesos().stream()
                .map(Proceso::getCodp)
                .collect(Collectors.toSet());
        List<ProcesoAsignacionDTO> contenido = resultado.getContent().stream()
                .map(p -> new ProcesoAsignacionDTO(p.getCodp(), p.getNombre(), asignados.contains(p.getCodp())))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void asignar(Integer codm, Integer codp) {
        Menu menu = buscarMenu(codm);
        // Es un Set: si ya estaba asignado no se duplica la fila de mepro
        menu.getProcesos().add(buscarProceso(codp));
    }

    @Override
    @Transactional
    public void desasignar(Integer codm, Integer codp) {
        Menu menu = buscarMenu(codm);
        menu.getProcesos().remove(buscarProceso(codp));
    }

    private Menu buscarMenu(Integer codm) {
        return menuRepo.findById(codm)
                .orElseThrow(() -> new ResourceNotFoundException("El menú no existe"));
    }

    private Proceso buscarProceso(Integer codp) {
        return procesoRepo.findById(codp)
                .orElseThrow(() -> new ResourceNotFoundException("El proceso no existe"));
    }
}